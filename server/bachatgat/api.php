<?php
/**
 * संचय समृद्धी — Self-Hosted REST API for HostKarle (DirectAdmin / PHP 8+ / MySQL)
 * Target URL: https://bachatgat.savezpschools.in/api.php
 *
 * Security features:
 * - Zero interference with savezpschools.in, mahasangh.in, or omr.savezpschools.in
 * - PDO prepared statements everywhere (SQL-injection safe)
 * - Compatible with Android PBKDF2WithHmacSHA256 (120,000 iterations, saltB64:hashB64) & PHP password_hash
 * - SHA-256 hashed Bearer session tokens stored in MySQL (`bg_sessions`)
 * - Role-based access control: MEMBER (read-only), OFFICER (write own group), SUPER_ADMIN (manage all groups)
 * - Per-IP rate limiting on authentication endpoints
 * - Never exposes password hashes in public search responses
 */

declare(strict_types=1);

if (
    !headers_sent() &&
    extension_loaded('zlib') &&
    !ini_get('zlib.output_compression') &&
    str_contains((string)($_SERVER['HTTP_ACCEPT_ENCODING'] ?? ''), 'gzip')
) {
    ob_start('ob_gzhandler');
}

header('Content-Type: application/json; charset=utf-8');
header('X-Content-Type-Options: nosniff');
header('X-Frame-Options: DENY');
header('Cache-Control: no-store, no-cache, must-revalidate');

$configPath = __DIR__ . '/config.php';
if (!is_file($configPath)) {
    respondError(500, 'config.php missing. Copy config.sample.php to config.php and fill MySQL details.');
}
$config = require $configPath;
$prefix = (string)($config['table_prefix'] ?? 'bg_');
if (!preg_match('/^[a-zA-Z0-9_]+$/', $prefix)) {
    respondError(500, 'Invalid table_prefix in config.php');
}

// ---------- Helpers ----------

function t(string $name): string
{
    global $prefix;
    return '`' . $prefix . $name . '`';
}

function nowMillis(): int
{
    return (int)round(microtime(true) * 1000);
}

function respondJson(int $status, array $payload): never
{
    http_response_code($status);
    echo json_encode($payload, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    exit;
}

function respondError(int $status, string $message, string $code = 'ERROR'): never
{
    respondJson($status, [
        'ok' => false,
        'error' => $code,
        'message' => $message,
    ]);
}

function readJsonBody(): array
{
    $raw = file_get_contents('php://input');
    if ($raw === false || trim($raw) === '') {
        return [];
    }
    $decoded = json_decode($raw, true);
    if (!is_array($decoded)) {
        respondError(400, 'Invalid JSON body.', 'INVALID_JSON');
    }
    return $decoded;
}

function normalizeGroupCode(?string $raw): ?string
{
    if ($raw === null) {
        return null;
    }
    $code = strtoupper(trim($raw));
    if (!preg_match('/^[A-Z0-9_-]{3,40}$/', $code)) {
        return null;
    }
    return $code;
}

function sanitizeId(?string $raw, int $maxLen = 128): ?string
{
    if ($raw === null) {
        return null;
    }
    $id = trim($raw);
    if ($id === '' || strlen($id) > $maxLen || preg_match('#[/\\\\]#', $id)) {
        return null;
    }
    return $id;
}

function sanitizeStr($raw, int $maxLen = 200): string
{
    $s = trim((string)($raw ?? ''));
    return mb_substr($s, 0, $maxLen, 'UTF-8');
}

function sanitizeNum($raw, float $min, float $max, float $fallback): float
{
    if (!is_numeric($raw)) {
        return $fallback;
    }
    $v = (float)$raw;
    if (!is_finite($v)) {
        return $fallback;
    }
    return max($min, min($max, $v));
}

function sanitizeInt($raw, int $min, int $max, int $fallback): int
{
    if (!is_numeric($raw)) {
        return $fallback;
    }
    $v = (int)$raw;
    return max($min, min($max, $v));
}

function sanitizeEpoch($raw, int $fallback = 0): int
{
    if (!is_numeric($raw)) {
        return $fallback;
    }
    $v = (int)$raw;
    return $v >= 0 ? $v : $fallback;
}

function sanitizeHashOrNull($raw): ?string
{
    if (!is_string($raw)) {
        return null;
    }
    $h = trim($raw);
    if ($h === '') {
        return null;
    }
    if (str_starts_with($h, '$2y$') || str_starts_with($h, '$argon2')) {
        return strlen($h) <= 255 ? $h : null;
    }
    if (preg_match('/^[A-Za-z0-9+\/=]+:[A-Za-z0-9+\/=]+$/', $h) && strlen($h) >= 16 && strlen($h) <= 255) {
        return $h;
    }
    return null;
}

/**
 * Verifies a plain password against either:
 * 1) Android PBKDF2WithHmacSHA256 format (`base64(salt):base64(hash)`, 120000 iterations, 32 bytes)
 * 2) PHP password_hash() format (`$2y$...` / `$argon2...`)
 */
function verifyAppPassword(string $plainPassword, ?string $storedHash): bool
{
    if ($storedHash === null || $storedHash === '' || $plainPassword === '') {
        return false;
    }
    if (str_starts_with($storedHash, '$2y$') || str_starts_with($storedHash, '$argon2')) {
        return password_verify($plainPassword, $storedHash);
    }
    $parts = explode(':', $storedHash);
    if (count($parts) !== 2) {
        return false;
    }
    $salt = base64_decode($parts[0], true);
    $expected = base64_decode($parts[1], true);
    if ($salt === false || $expected === false || $salt === '' || $expected === '') {
        return false;
    }
    $actual = hash_pbkdf2('sha256', $plainPassword, $salt, 120000, strlen($expected), true);
    return hash_equals($expected, $actual);
}

function hashPasswordServer(string $plainPassword): string
{
    $salt = random_bytes(16);
    $derived = hash_pbkdf2('sha256', $plainPassword, $salt, 120000, 32, true);
    return base64_encode($salt) . ':' . base64_encode($derived);
}

function db(array $config): PDO
{
    static $pdo = null;
    if ($pdo instanceof PDO) {
        return $pdo;
    }
    $dsn = sprintf(
        'mysql:host=%s;port=%d;dbname=%s;charset=%s',
        $config['db_host'],
        (int)($config['db_port'] ?? 3306),
        $config['db_name'],
        $config['db_charset'] ?? 'utf8mb4'
    );
    try {
        $pdo = new PDO($dsn, $config['db_user'], $config['db_pass'], [
            PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
            PDO::ATTR_EMULATE_PREPARES => false,
        ]);
        return $pdo;
    } catch (Throwable $e) {
        error_log('SmartBachat DB error: ' . $e->getMessage());
        respondError(500, 'Database connection failed. Check config.php credentials.', 'DB_ERROR');
    }
}

function getBearerToken(): ?string
{
    $header = $_SERVER['HTTP_AUTHORIZATION']
        ?? $_SERVER['REDIRECT_HTTP_AUTHORIZATION']
        ?? '';
    if ($header === '' && function_exists('apache_request_headers')) {
        $headers = apache_request_headers();
        foreach ($headers as $k => $v) {
            if (strtolower((string)$k) === 'authorization') {
                $header = (string)$v;
                break;
            }
        }
    }
    if (preg_match('/^Bearer\s+([A-Za-z0-9\-_]{32,128})$/i', trim($header), $m)) {
        return $m[1];
    }
    return null;
}

function createSession(PDO $pdo, array $config, string $role, ?string $groupId = null, ?string $memberId = null, ?string $officerRole = null): array
{
    $rawToken = rtrim(strtr(base64_encode(random_bytes(32)), '+/', '-_'), '=');
    $tokenHash = hash('sha256', $rawToken);
    $now = nowMillis();
    $ttl = max(3600, (int)($config['session_ttl_seconds'] ?? 60 * 60 * 24 * 365));
    $expiresAt = $now + ($ttl * 1000);

    // Opportunistic expired session cleanup
    $pdo->prepare('DELETE FROM ' . t('sessions') . ' WHERE expires_at_millis < ?')->execute([$now]);

    $stmt = $pdo->prepare(
        'INSERT INTO ' . t('sessions') . ' (token_hash, role, group_id, member_id, officer_role, expires_at_millis, created_at_millis)
         VALUES (?, ?, ?, ?, ?, ?, ?)'
    );
    $stmt->execute([$tokenHash, $role, $groupId, $memberId, $officerRole, $expiresAt, $now]);

    return [
        'token' => $rawToken,
        'role' => $role,
        'groupId' => $groupId,
        'memberId' => $memberId,
        'officerRole' => $officerRole,
        'expiresAtMillis' => $expiresAt,
    ];
}

function requireSession(PDO $pdo): array
{
    $raw = getBearerToken();
    if ($raw === null) {
        respondError(401, 'Authentication required.', 'UNAUTHORIZED');
    }
    $hash = hash('sha256', $raw);
    $stmt = $pdo->prepare('SELECT * FROM ' . t('sessions') . ' WHERE token_hash = ? LIMIT 1');
    $stmt->execute([$hash]);
    $session = $stmt->fetch();
    if (!$session || (int)$session['expires_at_millis'] < nowMillis()) {
        if ($session) {
            $pdo->prepare('DELETE FROM ' . t('sessions') . ' WHERE token_hash = ?')->execute([$hash]);
        }
        respondError(401, 'Session expired. Please log in again.', 'SESSION_EXPIRED');
    }
    return $session;
}

function requireGroupRead(array $session, string $groupCode): void
{
    if ($session['role'] === 'SUPER_ADMIN') {
        return;
    }
    if (strtoupper((string)$session['group_id']) !== $groupCode) {
        respondError(403, 'Access denied for this group.', 'FORBIDDEN');
    }
}

function requireOfficerWrite(array $session, string $groupCode): void
{
    if ($session['role'] === 'SUPER_ADMIN') {
        return;
    }
    if ($session['role'] !== 'OFFICER' || strtoupper((string)$session['group_id']) !== $groupCode) {
        respondError(403, 'Officer login required to update records.', 'OFFICER_REQUIRED');
    }
}

function requireSuperAdmin(array $session): void
{
    if ($session['role'] !== 'SUPER_ADMIN') {
        respondError(403, 'Super Admin access required.', 'SUPER_ADMIN_REQUIRED');
    }
}

function checkRateLimit(PDO $pdo, array $config): void
{
    $ip = (string)($_SERVER['REMOTE_ADDR'] ?? 'unknown');
    $ipHash = hash('sha256', $ip . '|smartbachat');
    $windowMs = max(60, (int)($config['rate_limit_window_seconds'] ?? 300)) * 1000;
    $maxAttempts = max(5, (int)($config['rate_limit_max_attempts'] ?? 20));
    $now = nowMillis();

    $stmt = $pdo->prepare('SELECT window_start_millis, attempts FROM ' . t('rate_limits') . ' WHERE ip_hash = ?');
    $stmt->execute([$ipHash]);
    $row = $stmt->fetch();

    if (!$row || ($now - (int)$row['window_start_millis']) > $windowMs) {
        $pdo->prepare(
            'REPLACE INTO ' . t('rate_limits') . ' (ip_hash, window_start_millis, attempts) VALUES (?, ?, 1)'
        )->execute([$ipHash, $now]);
        return;
    }
    if ((int)$row['attempts'] >= $maxAttempts) {
        respondError(429, 'Too many attempts. Please wait a few minutes.', 'RATE_LIMITED');
    }
    $pdo->prepare('UPDATE ' . t('rate_limits') . ' SET attempts = attempts + 1 WHERE ip_hash = ?')->execute([$ipHash]);
}

function clearRateLimit(PDO $pdo): void
{
    $ip = (string)($_SERVER['REMOTE_ADDR'] ?? 'unknown');
    $ipHash = hash('sha256', $ip . '|smartbachat');
    $pdo->prepare('DELETE FROM ' . t('rate_limits') . ' WHERE ip_hash = ?')->execute([$ipHash]);
}

// ---------- Serializers ----------

function mapGroupRow(array $r, bool $includeOfficerHashes = false): array
{
    $out = [
        'id' => (string)$r['id'],
        'name' => (string)$r['name'],
        'monthlySavingAmount' => (float)$r['monthly_saving_amount'],
        'interestRatePercent' => (float)$r['interest_rate_percent'],
        'secondaryInterestRatePercent' => (float)$r['secondary_interest_rate_percent'],
        'lateFeeAmount' => (float)$r['late_fee_amount'],
        'dueDayOfMonth' => (int)$r['due_day_of_month'],
        'dailyFineAmount' => (float)$r['daily_fine_amount'],
        'bankName' => (string)$r['bank_name'],
        'establishmentDateMillis' => $r['establishment_date_millis'] !== null ? (int)$r['establishment_date_millis'] : null,
        'presidentName' => (string)$r['president_name'],
        'presidentPhone' => (string)$r['president_phone'],
        'secretaryName' => (string)$r['secretary_name'],
        'secretaryPhone' => (string)$r['secretary_phone'],
        'startMonth' => (int)$r['start_month'],
        'startYear' => (int)$r['start_year'],
        'syncVersion' => (int)$r['sync_version'],
        'maxLoanLimit' => (float)($r['max_loan_limit'] ?? 0),
        'openingFinalized' => ((int)($r['opening_finalized'] ?? 0)) === 1,
        'openingFinalizedAtMillis' => (int)($r['opening_finalized_at_millis'] ?? 0),
        'hasPresidentPassword' => !empty($r['president_password_hash']),
        'hasSecretaryPassword' => !empty($r['secretary_password_hash']),
        'createdAt' => (int)$r['created_at_millis'],
        'updatedAt' => (int)$r['updated_at_millis'],
    ];
    if ($includeOfficerHashes) {
        $out['presidentPasswordHash'] = $r['president_password_hash'];
        $out['secretaryPasswordHash'] = $r['secretary_password_hash'];
        $out['elevatedPasswordHash'] = $r['elevated_password_hash'];
    }
    return $out;
}

function mapMemberRow(array $r, bool $includeHash = false): array
{
    $role = strtoupper((string)$r['role']);
    if ($role === 'TREASURER') {
        $role = 'MEMBER';
    }
    $out = [
        'id' => (string)$r['id'],
        'groupId' => (string)$r['group_id'],
        'name' => (string)$r['name'],
        'phone' => (string)$r['phone'],
        'email' => (string)$r['email'],
        'role' => $role,
        'joinedAt' => (int)$r['joined_at_millis'],
    ];
    if ($includeHash) {
        $out['passwordHash'] = (string)$r['password_hash'];
    }
    return $out;
}

function mapTransactionRow(array $r): array
{
    return [
        'id' => (string)$r['id'],
        'groupId' => (string)$r['group_id'],
        'memberId' => $r['member_id'] !== null ? (string)$r['member_id'] : null,
        'type' => (string)$r['type'],
        'amount' => (float)$r['amount'],
        'dateMillis' => (int)$r['date_millis'],
        'note' => (string)$r['note'],
        'loanId' => $r['loan_id'] !== null ? (string)$r['loan_id'] : null,
        'interestRatePercent' => $r['interest_rate_percent'] !== null ? (float)$r['interest_rate_percent'] : null,
        'billingYearMonth' => $r['billing_year_month'] !== null ? (string)$r['billing_year_month'] : null,
        'createdAt' => (int)$r['created_at_millis'],
    ];
}

function mapLoanRow(array $r): array
{
    return [
        'id' => (string)$r['id'],
        'groupId' => (string)$r['group_id'],
        'memberId' => (string)$r['member_id'],
        'principalAmount' => (float)$r['principal_amount'],
        'remainingPrincipal' => (float)$r['remaining_principal'],
        'interestRatePercent' => (float)$r['interest_rate_percent'],
        'disbursedAtMillis' => (int)$r['disbursed_at_millis'],
        'status' => (string)$r['status'],
        'note' => (string)$r['note'],
    ];
}

function mapLoanRequestRow(array $r): array
{
    return [
        'id' => (string)$r['id'],
        'groupId' => (string)$r['group_id'],
        'memberId' => (string)$r['member_id'],
        'requestedAmount' => (float)$r['requested_amount'],
        'interestRatePercent' => (float)$r['interest_rate_percent'],
        'requestedAtMillis' => (int)$r['requested_at_millis'],
        'status' => (string)$r['status'],
        'note' => (string)$r['note'],
    ];
}

function mapNoticeRow(array $r): array
{
    return [
        'id' => (string)$r['id'],
        'groupId' => (string)$r['group_id'],
        'title' => (string)$r['title'],
        'content' => (string)$r['content'],
        'createdAtMillis' => (int)$r['created_at_millis'],
        'createdByRole' => (string)$r['created_by_role'],
    ];
}

function mapExternalBorrowingRow(array $r): array
{
    return [
        'id' => (string)$r['id'],
        'groupId' => (string)$r['group_id'],
        'sourceType' => (string)$r['source_type'],
        'lenderName' => (string)$r['lender_name'],
        'principalAmount' => (float)$r['principal_amount'],
        'remainingPrincipal' => (float)$r['remaining_principal'],
        'interestRatePercent' => (float)$r['interest_rate_percent'],
        'interestRateBasis' => (string)$r['interest_rate_basis'],
        'interestInterval' => (string)$r['interest_interval'],
        'customIntervalDays' => (int)$r['custom_interval_days'],
        'startDateMillis' => (int)$r['start_date_millis'],
        'status' => (string)$r['status'],
        'note' => (string)$r['note'],
    ];
}

function mapExternalInvestmentRow(array $r): array
{
    return [
        'id' => (string)$r['id'],
        'groupId' => (string)$r['group_id'],
        'investmentType' => (string)$r['investment_type'],
        'institutionName' => (string)$r['institution_name'],
        'principalAmount' => (float)$r['principal_amount'],
        'remainingPrincipal' => (float)$r['remaining_principal'],
        'interestRatePercent' => (float)$r['interest_rate_percent'],
        'interestRateBasis' => (string)$r['interest_rate_basis'],
        'startDateMillis' => (int)$r['start_date_millis'],
        'maturityDateMillis' => (int)$r['maturity_date_millis'],
        'status' => (string)$r['status'],
        'note' => (string)$r['note'],
    ];
}

function bumpGroupVersion(PDO $pdo, string $groupCode): int
{
    $now = nowMillis();
    $pdo->prepare('UPDATE ' . t('groups') . ' SET sync_version = sync_version + 1, updated_at_millis = ? WHERE id = ?')
        ->execute([$now, $groupCode]);
    $stmt = $pdo->prepare('SELECT sync_version FROM ' . t('groups') . ' WHERE id = ?');
    $stmt->execute([$groupCode]);
    return (int)($stmt->fetchColumn() ?: 1);
}

// ---------- Entity Upsert Helpers ----------

function ensureGroupExtraSchema(PDO $pdo): void
{
    static $done = false;
    if ($done) {
        return;
    }
    $done = true;

    $groupsTable = t('groups');
    $colsToAdd = [
        'max_loan_limit' => 'DOUBLE NOT NULL DEFAULT 0',
        'opening_finalized' => 'TINYINT(1) NOT NULL DEFAULT 0',
        'opening_finalized_at_millis' => 'BIGINT NOT NULL DEFAULT 0',
    ];
    foreach ($colsToAdd as $col => $def) {
        $stmt = $pdo->query("SHOW COLUMNS FROM {$groupsTable} LIKE " . $pdo->quote($col));
        if (!$stmt || !$stmt->fetch()) {
            $pdo->exec("ALTER TABLE {$groupsTable} ADD COLUMN `{$col}` {$def}");
        }
    }

    $pdo->exec(
        'CREATE TABLE IF NOT EXISTS ' . t('deleted_members') . ' (
            id VARCHAR(128) NOT NULL,
            group_id VARCHAR(40) NOT NULL,
            member_id VARCHAR(128) NOT NULL,
            member_name VARCHAR(120) NOT NULL DEFAULT \'\',
            reason VARCHAR(500) NOT NULL DEFAULT \'\',
            deleted_by_role VARCHAR(40) NOT NULL DEFAULT \'\',
            deleted_at_millis BIGINT NOT NULL,
            PRIMARY KEY (id),
            INDEX idx_deleted_group_time (group_id, deleted_at_millis)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci'
    );

    // Safe one-time normalization of legacy TREASURER role rows to MEMBER
    $pdo->exec('UPDATE ' . t('members') . " SET role = 'MEMBER' WHERE role = 'TREASURER'");
}

function upsertGroup(PDO $pdo, string $code, array $g, ?int $forceVersion = null): void
{
    ensureGroupExtraSchema($pdo);
    $now = nowMillis();
    $stmt = $pdo->prepare('SELECT id, created_at_millis, sync_version, opening_finalized, opening_finalized_at_millis FROM ' . t('groups') . ' WHERE id = ?');
    $stmt->execute([$code]);
    $existing = $stmt->fetch();

    $name = sanitizeStr($g['name'] ?? $code, 120);
    $monthly = sanitizeNum($g['monthlySavingAmount'] ?? 1000, 0, 1000000, 1000);
    $rate1 = sanitizeNum($g['interestRatePercent'] ?? 1, 0, 25, 1);
    $rate2 = sanitizeNum($g['secondaryInterestRatePercent'] ?? 2, 0, 25, 2);
    $lateFee = sanitizeNum($g['lateFeeAmount'] ?? 50, 0, 100000, 50);
    $dueDay = sanitizeInt($g['dueDayOfMonth'] ?? 3, 1, 28, 3);
    $dailyFine = sanitizeNum($g['dailyFineAmount'] ?? 5, 0, 10000, 5);
    $bank = sanitizeStr($g['bankName'] ?? '', 120);
    $maxLoanLimit = sanitizeNum($g['maxLoanLimit'] ?? 0, 0, 100000000, 0);
    $est = isset($g['establishmentDateMillis']) && is_numeric($g['establishmentDateMillis']) && (int)$g['establishmentDateMillis'] > 0
        ? (int)$g['establishmentDateMillis'] : null;
    $pName = sanitizeStr($g['presidentName'] ?? '', 100);
    $pPhone = sanitizeStr($g['presidentPhone'] ?? '', 25);
    $sName = sanitizeStr($g['secretaryName'] ?? '', 100);
    $sPhone = sanitizeStr($g['secretaryPhone'] ?? '', 25);
    $sMonth = sanitizeInt($g['startMonth'] ?? 1, 1, 12, 1);
    $sYear = sanitizeInt($g['startYear'] ?? 2026, 2000, 2100, 2026);
    $pHash = sanitizeHashOrNull($g['presidentPasswordHash'] ?? null);
    $sHash = sanitizeHashOrNull($g['secretaryPasswordHash'] ?? null);
    $eHash = sanitizeHashOrNull($g['elevatedPasswordHash'] ?? null);

    if (!$existing) {
        $version = $forceVersion ?? 1;
        $created = sanitizeEpoch($g['createdAt'] ?? $now, $now);
        $openingFinalized = !empty($g['openingFinalized']) ? 1 : 0;
        $openingFinalizedAt = $openingFinalized === 1 ? sanitizeEpoch($g['openingFinalizedAtMillis'] ?? $now, $now) : 0;
        $pdo->prepare(
            'INSERT INTO ' . t('groups') . '
             (id, name, monthly_saving_amount, interest_rate_percent, secondary_interest_rate_percent, late_fee_amount,
              due_day_of_month, daily_fine_amount, bank_name, max_loan_limit, establishment_date_millis,
              president_name, president_phone, secretary_name, secretary_phone, start_month, start_year,
              opening_finalized, opening_finalized_at_millis,
              president_password_hash, secretary_password_hash, elevated_password_hash, sync_version, created_at_millis, updated_at_millis)
             VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)'
        )->execute([
            $code, $name, $monthly, $rate1, $rate2, $lateFee,
            $dueDay, $dailyFine, $bank, $maxLoanLimit, $est,
            $pName, $pPhone, $sName, $sPhone, $sMonth, $sYear,
            $openingFinalized, $openingFinalizedAt,
            $pHash, $sHash, $eHash, $version, $created, $now,
        ]);
    } else {
        $version = $forceVersion ?? ((int)$existing['sync_version'] + 1);
        $pdo->prepare(
            'UPDATE ' . t('groups') . ' SET
                name = ?, monthly_saving_amount = ?, interest_rate_percent = ?, secondary_interest_rate_percent = ?,
                late_fee_amount = ?, due_day_of_month = ?, daily_fine_amount = ?, bank_name = ?, max_loan_limit = ?,
                establishment_date_millis = ?, president_name = ?, president_phone = ?, secretary_name = ?, secretary_phone = ?,
                start_month = ?, start_year = ?,
                president_password_hash = COALESCE(?, president_password_hash),
                secretary_password_hash = COALESCE(?, secretary_password_hash),
                elevated_password_hash = COALESCE(?, elevated_password_hash),
                sync_version = ?, updated_at_millis = ?
             WHERE id = ?'
        )->execute([
            $name, $monthly, $rate1, $rate2, $lateFee, $dueDay, $dailyFine, $bank, $maxLoanLimit,
            $est, $pName, $pPhone, $sName, $sPhone, $sMonth, $sYear,
            $pHash, $sHash, $eHash, $version, $now, $code,
        ]);
    }
}

function upsertMember(PDO $pdo, string $groupCode, array $m): void
{
    $id = sanitizeId($m['id'] ?? null) ?? respondError(400, 'Invalid member id');
    $role = strtoupper(sanitizeStr($m['role'] ?? 'MEMBER', 20));
    if (!in_array($role, ['PRESIDENT', 'SECRETARY', 'MEMBER'], true)) {
        $role = 'MEMBER';
    }
    $hash = sanitizeHashOrNull($m['passwordHash'] ?? null);
    $now = nowMillis();
    $pdo->prepare(
        'INSERT INTO ' . t('members') . ' (id, group_id, name, phone, email, role, joined_at_millis, password_hash, updated_at_millis)
         VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
         ON DUPLICATE KEY UPDATE
            name = VALUES(name), phone = VALUES(phone), email = VALUES(email), role = VALUES(role),
            joined_at_millis = VALUES(joined_at_millis),
            password_hash = IF(VALUES(password_hash) <> "", VALUES(password_hash), password_hash),
            updated_at_millis = VALUES(updated_at_millis)'
    )->execute([
        $id, $groupCode,
        sanitizeStr($m['name'] ?? '', 100),
        sanitizeStr($m['phone'] ?? '', 25),
        sanitizeStr($m['email'] ?? '', 160),
        $role,
        sanitizeEpoch($m['joinedAt'] ?? $now, $now),
        $hash ?? '',
        $now,
    ]);
}

function upsertTransaction(PDO $pdo, string $groupCode, array $tx): void
{
    $allowedTypes = [
        'MONTHLY_SAVING', 'EXTRA_SAVING', 'SAVING_REFUND',
        'LOAN_DISBURSED', 'LOAN_REPAYMENT', 'LOAN_INTEREST', 'LATE_FEE',
        'BANK_DEPOSIT', 'BANK_WITHDRAWAL', 'BANK_LOAN_REPAYMENT',
        'BANK_INTEREST_RECEIVED', 'BANK_INTEREST_PAID',
        'OTHER_EXPENSE', 'OTHER_INCOME', 'EXTERNAL_BORROWING',
        'EXTERNAL_INVESTMENT_DISBURSED', 'EXTERNAL_INVESTMENT_PRINCIPAL_RETURN', 'EXTERNAL_INVESTMENT_INTEREST',
    ];
    $id = sanitizeId($tx['id'] ?? null) ?? respondError(400, 'Invalid transaction id');
    $type = strtoupper(sanitizeStr($tx['type'] ?? '', 50));
    if (!in_array($type, $allowedTypes, true)) {
        respondError(400, 'Invalid transaction type: ' . $type);
    }
    $memberId = isset($tx['memberId']) && $tx['memberId'] !== '' ? sanitizeId((string)$tx['memberId']) : null;
    $loanId = isset($tx['loanId']) && $tx['loanId'] !== '' ? sanitizeId((string)$tx['loanId']) : null;
    $rate = isset($tx['interestRatePercent']) && is_numeric($tx['interestRatePercent'])
        ? sanitizeNum($tx['interestRatePercent'], 0, 25, 0) : null;
    $ym = isset($tx['billingYearMonth']) && $tx['billingYearMonth'] !== ''
        ? sanitizeStr($tx['billingYearMonth'], 12) : null;
    $now = nowMillis();
    $amount = sanitizeNum($tx['amount'] ?? 0, 0.01, 100000000, 0.01);

    $pdo->prepare(
        'INSERT INTO ' . t('transactions') . '
         (id, group_id, member_id, type, amount, date_millis, note, loan_id, interest_rate_percent, billing_year_month, created_at_millis, updated_at_millis)
         VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
         ON DUPLICATE KEY UPDATE
            member_id = VALUES(member_id), type = VALUES(type), amount = VALUES(amount), date_millis = VALUES(date_millis),
            note = VALUES(note), loan_id = VALUES(loan_id), interest_rate_percent = VALUES(interest_rate_percent),
            billing_year_month = VALUES(billing_year_month), updated_at_millis = VALUES(updated_at_millis)'
    )->execute([
        $id, $groupCode, $memberId, $type, $amount,
        sanitizeEpoch($tx['dateMillis'] ?? $now, $now),
        sanitizeStr($tx['note'] ?? '', 200),
        $loanId, $rate, $ym,
        sanitizeEpoch($tx['createdAt'] ?? $now, $now),
        $now,
    ]);
}

function upsertLoanAccount(PDO $pdo, string $groupCode, array $l): void
{
    $id = sanitizeId($l['id'] ?? null) ?? respondError(400, 'Invalid loan id');
    $memberId = sanitizeId($l['memberId'] ?? null) ?? respondError(400, 'Invalid memberId');
    $status = strtoupper(sanitizeStr($l['status'] ?? 'ACTIVE', 10)) === 'CLOSED' ? 'CLOSED' : 'ACTIVE';
    $now = nowMillis();
    $pdo->prepare(
        'INSERT INTO ' . t('loan_accounts') . '
         (id, group_id, member_id, principal_amount, remaining_principal, interest_rate_percent, disbursed_at_millis, status, note, updated_at_millis)
         VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
         ON DUPLICATE KEY UPDATE
            member_id = VALUES(member_id), principal_amount = VALUES(principal_amount), remaining_principal = VALUES(remaining_principal),
            interest_rate_percent = VALUES(interest_rate_percent), disbursed_at_millis = VALUES(disbursed_at_millis),
            status = VALUES(status), note = VALUES(note), updated_at_millis = VALUES(updated_at_millis)'
    )->execute([
        $id, $groupCode, $memberId,
        sanitizeNum($l['principalAmount'] ?? 0, 0.01, 100000000, 0.01),
        sanitizeNum($l['remainingPrincipal'] ?? 0, 0, 100000000, 0),
        sanitizeNum($l['interestRatePercent'] ?? 1, 0, 25, 1),
        sanitizeEpoch($l['disbursedAtMillis'] ?? $now, $now),
        $status,
        sanitizeStr($l['note'] ?? '', 200),
        $now,
    ]);
}

function upsertLoanRequest(PDO $pdo, string $groupCode, array $r): void
{
    $id = sanitizeId($r['id'] ?? null) ?? respondError(400, 'Invalid request id');
    $memberId = sanitizeId($r['memberId'] ?? null) ?? respondError(400, 'Invalid memberId');
    $status = strtoupper(sanitizeStr($r['status'] ?? 'PENDING', 15));
    if (!in_array($status, ['PENDING', 'APPROVED', 'REJECTED'], true)) {
        $status = 'PENDING';
    }
    $now = nowMillis();
    $pdo->prepare(
        'INSERT INTO ' . t('loan_requests') . '
         (id, group_id, member_id, requested_amount, interest_rate_percent, requested_at_millis, status, note, updated_at_millis)
         VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
         ON DUPLICATE KEY UPDATE
            member_id = VALUES(member_id), requested_amount = VALUES(requested_amount),
            interest_rate_percent = VALUES(interest_rate_percent), requested_at_millis = VALUES(requested_at_millis),
            status = VALUES(status), note = VALUES(note), updated_at_millis = VALUES(updated_at_millis)'
    )->execute([
        $id, $groupCode, $memberId,
        sanitizeNum($r['requestedAmount'] ?? 0, 0.01, 100000000, 0.01),
        sanitizeNum($r['interestRatePercent'] ?? 1, 0, 25, 1),
        sanitizeEpoch($r['requestedAtMillis'] ?? $now, $now),
        $status,
        sanitizeStr($r['note'] ?? '', 200),
        $now,
    ]);
}

function upsertNotice(PDO $pdo, string $groupCode, array $n): void
{
    $id = sanitizeId($n['id'] ?? null) ?? respondError(400, 'Invalid notice id');
    $now = nowMillis();
    $pdo->prepare(
        'INSERT INTO ' . t('notices') . ' (id, group_id, title, content, created_at_millis, created_by_role, updated_at_millis)
         VALUES (?, ?, ?, ?, ?, ?, ?)
         ON DUPLICATE KEY UPDATE
            title = VALUES(title), content = VALUES(content), created_by_role = VALUES(created_by_role),
            updated_at_millis = VALUES(updated_at_millis)'
    )->execute([
        $id, $groupCode,
        sanitizeStr($n['title'] ?? '', 160),
        sanitizeStr($n['content'] ?? '', 2000),
        sanitizeEpoch($n['createdAtMillis'] ?? $now, $now),
        sanitizeStr($n['createdByRole'] ?? '', 40),
        $now,
    ]);
}

function upsertExternalBorrowing(PDO $pdo, string $groupCode, array $b): void
{
    $id = sanitizeId($b['id'] ?? null) ?? respondError(400, 'Invalid borrowing id');
    $status = strtoupper(sanitizeStr($b['status'] ?? 'ACTIVE', 10)) === 'CLOSED' ? 'CLOSED' : 'ACTIVE';
    $now = nowMillis();
    $pdo->prepare(
        'INSERT INTO ' . t('external_borrowings') . '
         (id, group_id, source_type, lender_name, principal_amount, remaining_principal, interest_rate_percent,
          interest_rate_basis, interest_interval, custom_interval_days, start_date_millis, status, note, updated_at_millis)
         VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
         ON DUPLICATE KEY UPDATE
            source_type = VALUES(source_type), lender_name = VALUES(lender_name), principal_amount = VALUES(principal_amount),
            remaining_principal = VALUES(remaining_principal), interest_rate_percent = VALUES(interest_rate_percent),
            interest_rate_basis = VALUES(interest_rate_basis), interest_interval = VALUES(interest_interval),
            custom_interval_days = VALUES(custom_interval_days), start_date_millis = VALUES(start_date_millis),
            status = VALUES(status), note = VALUES(note), updated_at_millis = VALUES(updated_at_millis)'
    )->execute([
        $id, $groupCode,
        sanitizeStr($b['sourceType'] ?? 'BANK', 30),
        sanitizeStr($b['lenderName'] ?? '', 120),
        sanitizeNum($b['principalAmount'] ?? 0, 0.01, 100000000, 0.01),
        sanitizeNum($b['remainingPrincipal'] ?? 0, 0, 100000000, 0),
        sanitizeNum($b['interestRatePercent'] ?? 1, 0, 50, 1),
        sanitizeStr($b['interestRateBasis'] ?? 'MONTHLY', 20),
        sanitizeStr($b['interestInterval'] ?? 'MONTHLY', 20),
        sanitizeInt($b['customIntervalDays'] ?? 30, 1, 3650, 30),
        sanitizeEpoch($b['startDateMillis'] ?? $now, $now),
        $status,
        sanitizeStr($b['note'] ?? '', 200),
        $now,
    ]);
}

function upsertExternalInvestment(PDO $pdo, string $groupCode, array $inv): void
{
    $id = sanitizeId($inv['id'] ?? null) ?? respondError(400, 'Invalid investment id');
    $status = strtoupper(sanitizeStr($inv['status'] ?? 'ACTIVE', 10)) === 'CLOSED' ? 'CLOSED' : 'ACTIVE';
    $now = nowMillis();
    $pdo->prepare(
        'INSERT INTO ' . t('external_investments') . '
         (id, group_id, investment_type, institution_name, principal_amount, remaining_principal, interest_rate_percent,
          interest_rate_basis, start_date_millis, maturity_date_millis, status, note, updated_at_millis)
         VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
         ON DUPLICATE KEY UPDATE
            investment_type = VALUES(investment_type), institution_name = VALUES(institution_name),
            principal_amount = VALUES(principal_amount), remaining_principal = VALUES(remaining_principal),
            interest_rate_percent = VALUES(interest_rate_percent), interest_rate_basis = VALUES(interest_rate_basis),
            start_date_millis = VALUES(start_date_millis), maturity_date_millis = VALUES(maturity_date_millis),
            status = VALUES(status), note = VALUES(note), updated_at_millis = VALUES(updated_at_millis)'
    )->execute([
        $id, $groupCode,
        sanitizeStr($inv['investmentType'] ?? 'BANK_FD', 30),
        sanitizeStr($inv['institutionName'] ?? '', 120),
        sanitizeNum($inv['principalAmount'] ?? 0, 0.01, 100000000, 0.01),
        sanitizeNum($inv['remainingPrincipal'] ?? 0, 0, 100000000, 0),
        sanitizeNum($inv['interestRatePercent'] ?? 7, 0, 50, 7),
        sanitizeStr($inv['interestRateBasis'] ?? 'ANNUAL', 20),
        sanitizeEpoch($inv['startDateMillis'] ?? $now, $now),
        sanitizeEpoch($inv['maturityDateMillis'] ?? 0, 0),
        $status,
        sanitizeStr($inv['note'] ?? '', 200),
        $now,
    ]);
}

function fetchFullSnapshot(PDO $pdo, string $groupCode, bool $includeHashes): array
{
    $gStmt = $pdo->prepare('SELECT * FROM ' . t('groups') . ' WHERE id = ? LIMIT 1');
    $gStmt->execute([$groupCode]);
    $gRow = $gStmt->fetch();
    if (!$gRow) {
        respondError(404, 'Group not found.', 'GROUP_NOT_FOUND');
    }

    $members = $pdo->prepare(
        'SELECT * FROM ' . t('members') . ' WHERE group_id = ?
         ORDER BY CASE role
             WHEN \'PRESIDENT\' THEN 0
             WHEN \'SECRETARY\' THEN 1
             ELSE 2
         END ASC, joined_at_millis ASC, id ASC'
    );
    $members->execute([$groupCode]);
    $txs = $pdo->prepare('SELECT * FROM ' . t('transactions') . ' WHERE group_id = ? ORDER BY date_millis DESC LIMIT 2000');
    $txs->execute([$groupCode]);
    $loans = $pdo->prepare('SELECT * FROM ' . t('loan_accounts') . ' WHERE group_id = ? ORDER BY disbursed_at_millis DESC LIMIT 500');
    $loans->execute([$groupCode]);
    $reqs = $pdo->prepare('SELECT * FROM ' . t('loan_requests') . ' WHERE group_id = ? ORDER BY requested_at_millis DESC LIMIT 500');
    $reqs->execute([$groupCode]);
    $notices = $pdo->prepare('SELECT * FROM ' . t('notices') . ' WHERE group_id = ? ORDER BY created_at_millis DESC LIMIT 200');
    $notices->execute([$groupCode]);
    $extB = $pdo->prepare('SELECT * FROM ' . t('external_borrowings') . ' WHERE group_id = ? ORDER BY start_date_millis DESC LIMIT 200');
    $extB->execute([$groupCode]);
    $extI = $pdo->prepare('SELECT * FROM ' . t('external_investments') . ' WHERE group_id = ? ORDER BY start_date_millis DESC LIMIT 200');
    $extI->execute([$groupCode]);

    return [
        'version' => (int)$gRow['sync_version'],
        'group' => mapGroupRow($gRow, $includeHashes),
        'members' => array_map(fn($r) => mapMemberRow($r, $includeHashes), $members->fetchAll()),
        'transactions' => array_map('mapTransactionRow', $txs->fetchAll()),
        'loanAccounts' => array_map('mapLoanRow', $loans->fetchAll()),
        'loanRequests' => array_map('mapLoanRequestRow', $reqs->fetchAll()),
        'notices' => array_map('mapNoticeRow', $notices->fetchAll()),
        'externalBorrowings' => array_map('mapExternalBorrowingRow', $extB->fetchAll()),
        'externalInvestments' => array_map('mapExternalInvestmentRow', $extI->fetchAll()),
    ];
}

function ensureAppConfigTable(PDO $pdo): void
{
    $pdo->exec(
        'CREATE TABLE IF NOT EXISTS ' . t('app_config') . ' (
            id INT NOT NULL,
            announcement_enabled TINYINT(1) NOT NULL DEFAULT 0,
            announcement_title VARCHAR(160) NOT NULL DEFAULT \'\',
            announcement_message VARCHAR(600) NOT NULL DEFAULT \'\',
            latest_version_code INT NOT NULL DEFAULT 26,
            min_supported_version_code INT NOT NULL DEFAULT 1,
            update_message VARCHAR(240) NOT NULL DEFAULT \'\',
            default_monthly_saving DOUBLE NOT NULL DEFAULT 1000,
            default_regular_rate DOUBLE NOT NULL DEFAULT 1,
            default_extra_rate DOUBLE NOT NULL DEFAULT 2,
            default_late_fee DOUBLE NOT NULL DEFAULT 50,
            default_due_day INT NOT NULL DEFAULT 3,
            default_daily_fine DOUBLE NOT NULL DEFAULT 5,
            support_email VARCHAR(160) NOT NULL DEFAULT \'padmakarshinde043@gmail.com\',
            updated_at_millis BIGINT NOT NULL,
            PRIMARY KEY (id)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci'
    );
}

function defaultAppConfig(): array
{
    return [
        'announcementEnabled' => false,
        'announcementTitle' => '',
        'announcementMessage' => '',
        'latestVersionCode' => 26,
        'minSupportedVersionCode' => 1,
        'updateMessage' => '',
        'defaultMonthlySaving' => 1000.0,
        'defaultRegularRate' => 1.0,
        'defaultExtraRate' => 2.0,
        'defaultLateFee' => 50.0,
        'defaultDueDay' => 3,
        'defaultDailyFine' => 5.0,
        'supportEmail' => 'padmakarshinde043@gmail.com',
        'updatedAtMillis' => 0,
    ];
}

function fetchAppConfig(PDO $pdo): array
{
    $stmt = $pdo->query('SELECT * FROM ' . t('app_config') . ' WHERE id = 1 LIMIT 1');
    $r = $stmt ? $stmt->fetch() : false;
    if (!$r) {
        return defaultAppConfig();
    }
    return [
        'announcementEnabled' => (int)$r['announcement_enabled'] === 1,
        'announcementTitle' => (string)$r['announcement_title'],
        'announcementMessage' => (string)$r['announcement_message'],
        'latestVersionCode' => (int)$r['latest_version_code'],
        'minSupportedVersionCode' => (int)$r['min_supported_version_code'],
        'updateMessage' => (string)$r['update_message'],
        'defaultMonthlySaving' => (float)$r['default_monthly_saving'],
        'defaultRegularRate' => (float)$r['default_regular_rate'],
        'defaultExtraRate' => (float)$r['default_extra_rate'],
        'defaultLateFee' => (float)$r['default_late_fee'],
        'defaultDueDay' => (int)$r['default_due_day'],
        'defaultDailyFine' => (float)$r['default_daily_fine'],
        'supportEmail' => (string)$r['support_email'],
        'updatedAtMillis' => (int)$r['updated_at_millis'],
    ];
}

function saveAppConfig(PDO $pdo, array $body): array
{
    $enabled = !empty($body['announcementEnabled']) ? 1 : 0;
    $title = sanitizeStr($body['announcementTitle'] ?? '', 160);
    $message = sanitizeStr($body['announcementMessage'] ?? '', 600);
    $latestVer = sanitizeInt($body['latestVersionCode'] ?? 26, 1, 99999, 26);
    $minVer = sanitizeInt($body['minSupportedVersionCode'] ?? 1, 1, 99999, 1);
    if ($minVer > $latestVer) {
        $minVer = $latestVer;
    }
    $updateMsg = sanitizeStr($body['updateMessage'] ?? '', 240);
    $monthly = sanitizeNum($body['defaultMonthlySaving'] ?? 1000, 0, 1000000, 1000);
    $regRate = sanitizeNum($body['defaultRegularRate'] ?? 1, 0, 25, 1);
    $extRate = sanitizeNum($body['defaultExtraRate'] ?? 2, 0, 25, 2);
    $lateFee = sanitizeNum($body['defaultLateFee'] ?? 50, 0, 100000, 50);
    $dueDay = sanitizeInt($body['defaultDueDay'] ?? 3, 1, 28, 3);
    $dailyFine = sanitizeNum($body['defaultDailyFine'] ?? 5, 0, 10000, 5);
    $email = sanitizeStr($body['supportEmail'] ?? 'padmakarshinde043@gmail.com', 160);
    $now = nowMillis();

    $pdo->prepare(
        'INSERT INTO ' . t('app_config') . '
         (id, announcement_enabled, announcement_title, announcement_message,
          latest_version_code, min_supported_version_code, update_message,
          default_monthly_saving, default_regular_rate, default_extra_rate,
          default_late_fee, default_due_day, default_daily_fine,
          support_email, updated_at_millis)
         VALUES (1, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
         ON DUPLICATE KEY UPDATE
            announcement_enabled = VALUES(announcement_enabled),
            announcement_title = VALUES(announcement_title),
            announcement_message = VALUES(announcement_message),
            latest_version_code = VALUES(latest_version_code),
            min_supported_version_code = VALUES(min_supported_version_code),
            update_message = VALUES(update_message),
            default_monthly_saving = VALUES(default_monthly_saving),
            default_regular_rate = VALUES(default_regular_rate),
            default_extra_rate = VALUES(default_extra_rate),
            default_late_fee = VALUES(default_late_fee),
            default_due_day = VALUES(default_due_day),
            default_daily_fine = VALUES(default_daily_fine),
            support_email = VALUES(support_email),
            updated_at_millis = VALUES(updated_at_millis)'
    )->execute([
        $enabled, $title, $message, $latestVer, $minVer, $updateMsg,
        $monthly, $regRate, $extRate, $lateFee, $dueDay, $dailyFine,
        $email, $now,
    ]);

    return fetchAppConfig($pdo);
}

// ---------- Router ----------

$action = strtolower(trim((string)($_GET['action'] ?? 'health')));
$method = strtoupper((string)($_SERVER['REQUEST_METHOD'] ?? 'GET'));

try {
    $pdo = db($config);

    switch ($action) {
        case 'health':
            $groupCount = (int)($pdo->query('SELECT COUNT(*) FROM ' . t('groups'))->fetchColumn() ?: 0);
            respondJson(200, [
                'ok' => true,
                'service' => 'संचय समृद्धी HostKarle API',
                'baseUrl' => $config['base_url'] ?? 'https://bachatgat.savezpschools.in',
                'groupsCount' => $groupCount,
                'serverTimeMillis' => nowMillis(),
            ]);

        case 'app_config':
            ensureAppConfigTable($pdo);
            respondJson(200, array_merge(['ok' => true], fetchAppConfig($pdo)));

        case 'admin_update_app_config':
            if ($method !== 'POST') respondError(405, 'Use POST.');
            $session = requireSession($pdo);
            requireSuperAdmin($session);
            ensureAppConfigTable($pdo);
            $body = readJsonBody();
            $saved = saveAppConfig($pdo, $body);
            respondJson(200, array_merge(['ok' => true], $saved));

        case 'search_group':
            $code = normalizeGroupCode($_GET['group_code'] ?? '');
            if ($code === null) {
                respondError(400, 'Invalid group code format.', 'INVALID_GROUP_CODE');
            }
            $gStmt = $pdo->prepare('SELECT * FROM ' . t('groups') . ' WHERE id = ? LIMIT 1');
            $gStmt->execute([$code]);
            $gRow = $gStmt->fetch();
            if (!$gRow) {
                respondJson(200, ['ok' => true, 'found' => false]);
            }
            $mStmt = $pdo->prepare(
                'SELECT * FROM ' . t('members') . ' WHERE group_id = ?
                 ORDER BY CASE role
                     WHEN \'PRESIDENT\' THEN 0
                     WHEN \'SECRETARY\' THEN 1
                     ELSE 2
                 END ASC, joined_at_millis ASC, id ASC LIMIT 100'
            );
            $mStmt->execute([$code]);
            respondJson(200, [
                'ok' => true,
                'found' => true,
                'group' => mapGroupRow($gRow, false),
                'members' => array_map(fn($r) => mapMemberRow($r, false), $mStmt->fetchAll()),
            ]);

        case 'member_login':
            if ($method !== 'POST') {
                respondError(405, 'Use POST.');
            }
            checkRateLimit($pdo, $config);
            $body = readJsonBody();
            $code = normalizeGroupCode($body['groupCode'] ?? null);
            $memberId = sanitizeId($body['memberId'] ?? null);
            $password = (string)($body['password'] ?? '');
            if ($code === null || $memberId === null || $password === '') {
                respondError(400, 'groupCode, memberId, and password are required.');
            }
            $gStmt = $pdo->prepare('SELECT * FROM ' . t('groups') . ' WHERE id = ? LIMIT 1');
            $gStmt->execute([$code]);
            $gRow = $gStmt->fetch();
            $mStmt = $pdo->prepare('SELECT * FROM ' . t('members') . ' WHERE id = ? AND group_id = ? LIMIT 1');
            $mStmt->execute([$memberId, $code]);
            $mRow = $mStmt->fetch();
            if (!$gRow || !$mRow) {
                respondError(401, 'Invalid group or member.', 'INVALID_CREDENTIALS');
            }
            $roleName = strtoupper((string)$mRow['role']);
            $ok = verifyAppPassword($password, (string)$mRow['password_hash']);
            if (!$ok && $roleName === 'PRESIDENT') {
                $ok = verifyAppPassword($password, $gRow['president_password_hash']);
            }
            if (!$ok && $roleName === 'SECRETARY') {
                $ok = verifyAppPassword($password, $gRow['secretary_password_hash']);
            }
            if (!$ok) {
                respondError(401, 'Invalid password.', 'INVALID_CREDENTIALS');
            }
            clearRateLimit($pdo);
            $isOfficer = in_array($roleName, ['PRESIDENT', 'SECRETARY'], true);
            $session = createSession(
                $pdo,
                $config,
                $isOfficer ? 'OFFICER' : 'MEMBER',
                $code,
                $memberId,
                $isOfficer ? $roleName : null
            );
            respondJson(200, [
                'ok' => true,
                'session' => $session,
                'member' => mapMemberRow($mRow, false),
                'group' => mapGroupRow($gRow, false),
            ]);

        case 'officer_login':
            if ($method !== 'POST') {
                respondError(405, 'Use POST.');
            }
            checkRateLimit($pdo, $config);
            $body = readJsonBody();
            $code = normalizeGroupCode($body['groupCode'] ?? null);
            $officerRole = strtoupper(sanitizeStr($body['officerRole'] ?? '', 20));
            $password = (string)($body['password'] ?? '');
            if ($code === null || !in_array($officerRole, ['PRESIDENT', 'SECRETARY'], true) || $password === '') {
                respondError(400, 'groupCode, officerRole, and password are required.');
            }
            $gStmt = $pdo->prepare('SELECT * FROM ' . t('groups') . ' WHERE id = ? LIMIT 1');
            $gStmt->execute([$code]);
            $gRow = $gStmt->fetch();
            if (!$gRow) {
                respondError(401, 'Group not found.', 'INVALID_CREDENTIALS');
            }
            $targetHash = $officerRole === 'PRESIDENT' ? $gRow['president_password_hash'] : $gRow['secretary_password_hash'];
            $ok = verifyAppPassword($password, $targetHash);
            $elevated = false;
            if (!$ok && $officerRole === 'PRESIDENT') {
                $defaultElevatedHash = 'aIOikM5u+SMcgn+Adxk+3A==:9+XjmeCm4bZ/9YQ9HXk6TnduI6JzvTha0pt5/mxrq7Y=';
                $elevHashToCheck = !empty($gRow['elevated_password_hash']) ? (string)$gRow['elevated_password_hash'] : $defaultElevatedHash;
                if (verifyAppPassword($password, $elevHashToCheck)) {
                    $ok = true;
                    $elevated = true;
                }
            }
            if (!$ok) {
                // Fallback to member record for that officer role if group-level hash wasn't set separately
                $mStmt = $pdo->prepare('SELECT id, password_hash FROM ' . t('members') . ' WHERE group_id = ? AND role = ? LIMIT 1');
                $mStmt->execute([$code, $officerRole]);
                $mRow = $mStmt->fetch();
                if ($mRow && verifyAppPassword($password, (string)$mRow['password_hash'])) {
                    $ok = true;
                }
            }
            if (!$ok) {
                respondError(401, 'Invalid officer password.', 'INVALID_CREDENTIALS');
            }
            clearRateLimit($pdo);
            $session = createSession($pdo, $config, 'OFFICER', $code, null, $officerRole);
            $session['elevated'] = $elevated;
            respondJson(200, ['ok' => true, 'session' => $session]);

        case 'setup_officer_password':
            if ($method !== 'POST') {
                respondError(405, 'Use POST.');
            }
            $session = requireSession($pdo);
            $body = readJsonBody();
            $code = normalizeGroupCode($body['groupCode'] ?? null);
            $officerRole = strtoupper(sanitizeStr($body['officerRole'] ?? '', 20));
            $pwdHash = sanitizeHashOrNull($body['passwordHash'] ?? null);
            if ($code === null || !in_array($officerRole, ['PRESIDENT', 'SECRETARY'], true) || $pwdHash === null) {
                respondError(400, 'groupCode, officerRole, and valid passwordHash are required.');
            }
            requireGroupRead($session, $code);
            $gStmt = $pdo->prepare('SELECT * FROM ' . t('groups') . ' WHERE id = ? LIMIT 1');
            $gStmt->execute([$code]);
            $gRow = $gStmt->fetch();
            if (!$gRow) {
                respondError(404, 'Group not found.', 'GROUP_NOT_FOUND');
            }
            $col = $officerRole === 'PRESIDENT' ? 'president_password_hash' : 'secretary_password_hash';
            if (!empty($gRow[$col]) && $session['role'] !== 'OFFICER' && $session['role'] !== 'SUPER_ADMIN') {
                respondError(403, 'Officer password is already configured.', 'ALREADY_CONFIGURED');
            }
            $pdo->prepare("UPDATE " . t('groups') . " SET {$col} = ?, sync_version = sync_version + 1, updated_at_millis = ? WHERE id = ?")
                ->execute([$pwdHash, nowMillis(), $code]);
            $newSession = createSession($pdo, $config, 'OFFICER', $code, $session['member_id'] ?? null, $officerRole);
            respondJson(200, ['ok' => true, 'session' => $newSession]);

        case 'admin_status':
            $hasPin = (int)($pdo->query('SELECT COUNT(*) FROM ' . t('admin_config') . ' WHERE id = 1')->fetchColumn() ?: 0) > 0;
            respondJson(200, ['ok' => true, 'configured' => $hasPin]);

        case 'admin_login':
            if ($method !== 'POST') {
                respondError(405, 'Use POST.');
            }
            checkRateLimit($pdo, $config);
            $body = readJsonBody();
            $pin = (string)($body['pin'] ?? '');
            if (strlen($pin) < 4) {
                respondError(400, 'PIN must be at least 4 characters.');
            }
            $stmt = $pdo->query('SELECT pin_hash FROM ' . t('admin_config') . ' WHERE id = 1 LIMIT 1');
            $existingPinHash = $stmt->fetchColumn();
            if ($existingPinHash === false) {
                $setupKey = (string)($body['setupKey'] ?? '');
                $expectedKey = (string)($config['super_admin_setup_key'] ?? '');
                if ($expectedKey === '' || $expectedKey === 'CHANGE_ME_TO_A_STRONG_SECRET_KEY' || !hash_equals($expectedKey, $setupKey)) {
                    respondError(403, 'Valid setupKey matching config.php is required for first-time Super Admin setup.', 'SETUP_KEY_REQUIRED');
                }
                $newHash = hashPasswordServer($pin);
                $pdo->prepare('INSERT INTO ' . t('admin_config') . ' (id, pin_hash, updated_at_millis) VALUES (1, ?, ?)')
                    ->execute([$newHash, nowMillis()]);
            } elseif (!verifyAppPassword($pin, (string)$existingPinHash)) {
                respondError(401, 'Invalid Super Admin PIN.', 'INVALID_CREDENTIALS');
            }
            clearRateLimit($pdo);
            $session = createSession($pdo, $config, 'SUPER_ADMIN');
            respondJson(200, ['ok' => true, 'session' => $session]);

        case 'admin_list_groups':
            $session = requireSession($pdo);
            requireSuperAdmin($session);
            $rows = $pdo->query('SELECT * FROM ' . t('groups') . ' ORDER BY created_at_millis DESC')->fetchAll();
            respondJson(200, [
                'ok' => true,
                'groups' => array_map(fn($r) => mapGroupRow($r, false), $rows),
            ]);

        case 'admin_register_group':
            if ($method !== 'POST') {
                respondError(405, 'Use POST.');
            }
            $session = requireSession($pdo);
            requireSuperAdmin($session);
            $body = readJsonBody();
            $g = is_array($body['group'] ?? null) ? $body['group'] : [];
            $code = normalizeGroupCode($g['id'] ?? null);
            if ($code === null) {
                respondError(400, 'Invalid group code.');
            }
            $initialMembers = is_array($body['members'] ?? null) ? $body['members'] : [];
            if (empty($initialMembers)) {
                if (is_array($body['president'] ?? null)) $initialMembers[] = $body['president'];
                if (is_array($body['secretary'] ?? null)) $initialMembers[] = $body['secretary'];
            }
            if (empty($initialMembers)) {
                respondError(400, 'Initial officer members are required.');
            }
            $pdo->beginTransaction();
            upsertGroup($pdo, $code, $g, 1);
            foreach ($initialMembers as $m) {
                if (is_array($m)) {
                    upsertMember($pdo, $code, $m);
                }
            }
            $pdo->commit();
            respondJson(200, ['ok' => true, 'groupCode' => $code, 'version' => 1]);

        case 'admin_delete_group':
            if ($method !== 'POST') {
                respondError(405, 'Use POST.');
            }
            $session = requireSession($pdo);
            requireSuperAdmin($session);
            $body = readJsonBody();
            $code = normalizeGroupCode($body['groupCode'] ?? null);
            if ($code === null) {
                respondError(400, 'Invalid group code.');
            }
            $pdo->prepare('DELETE FROM ' . t('groups') . ' WHERE id = ?')->execute([$code]);
            $pdo->prepare('DELETE FROM ' . t('sessions') . ' WHERE group_id = ?')->execute([$code]);
            respondJson(200, ['ok' => true]);

        case 'admin_reset_opening':
            if ($method !== 'POST') {
                respondError(405, 'Use POST.');
            }
            $session = requireSession($pdo);
            requireSuperAdmin($session);
            ensureGroupExtraSchema($pdo);
            $body = readJsonBody();
            $code = normalizeGroupCode($body['groupCode'] ?? null);
            if ($code === null) {
                respondError(400, 'Invalid group code.');
            }
            $clearEntries = !empty($body['clearOpeningEntries']);
            $pdo->beginTransaction();
            $pdo->prepare('UPDATE ' . t('groups') . ' SET opening_finalized = 0, opening_finalized_at_millis = 0, updated_at_millis = ? WHERE id = ?')
                ->execute([nowMillis(), $code]);
            if ($clearEntries) {
                $pdo->prepare("DELETE FROM " . t('transactions') . " WHERE group_id = ? AND id LIKE 'opening_%'")->execute([$code]);
                $pdo->prepare("DELETE FROM " . t('loan_accounts') . " WHERE group_id = ? AND id LIKE 'opening_%'")->execute([$code]);
            }
            $version = bumpGroupVersion($pdo, $code);
            $pdo->commit();
            respondJson(200, ['ok' => true, 'groupCode' => $code, 'version' => $version, 'cleared' => $clearEntries]);

        case 'group_version':
            $session = requireSession($pdo);
            $rawCode = $_GET['group_code'] ?? $_GET['groupCode'] ?? null;
            if ($rawCode === null && $method === 'POST') {
                $body = readJsonBody();
                $rawCode = $body['groupCode'] ?? $body['group_code'] ?? null;
            }
            $code = normalizeGroupCode(is_string($rawCode) ? $rawCode : null);
            if ($code === null) {
                respondError(400, 'Invalid group code.');
            }
            requireGroupRead($session, $code);
            $stmt = $pdo->prepare('SELECT sync_version FROM ' . t('groups') . ' WHERE id = ? LIMIT 1');
            $stmt->execute([$code]);
            $remoteVersion = $stmt->fetchColumn();
            if ($remoteVersion === false) {
                respondJson(200, ['ok' => true, 'groupCode' => $code, 'version' => 0, 'serverTimeMillis' => nowMillis()]);
            }
            respondJson(200, ['ok' => true, 'groupCode' => $code, 'version' => (int)$remoteVersion, 'serverTimeMillis' => nowMillis()]);

        case 'pull_if_newer':
            if ($method !== 'POST') {
                respondError(405, 'Use POST.');
            }
            $session = requireSession($pdo);
            $body = readJsonBody();
            $code = normalizeGroupCode($body['groupCode'] ?? null);
            if ($code === null) {
                respondError(400, 'Invalid group code.');
            }
            requireGroupRead($session, $code);
            $localVersion = (int)($body['localVersion'] ?? 0);
            $stmt = $pdo->prepare('SELECT sync_version FROM ' . t('groups') . ' WHERE id = ? LIMIT 1');
            $stmt->execute([$code]);
            $remoteVersion = $stmt->fetchColumn();
            if ($remoteVersion === false) {
                respondJson(200, ['ok' => true, 'status' => 'NEEDS_INITIAL_UPLOAD']);
            }
            if ((int)$remoteVersion <= $localVersion && $localVersion > 0) {
                respondJson(200, ['ok' => true, 'status' => 'UP_TO_DATE', 'version' => (int)$remoteVersion]);
            }
            $includeHashes = in_array($session['role'], ['OFFICER', 'SUPER_ADMIN'], true);
            $snapshot = fetchFullSnapshot($pdo, $code, $includeHashes);
            respondJson(200, array_merge(['ok' => true, 'status' => 'UPDATED_DATA'], $snapshot));

        case 'upload_snapshot':
            if ($method !== 'POST') {
                respondError(405, 'Use POST.');
            }
            $session = requireSession($pdo);
            $body = readJsonBody();
            $g = is_array($body['group'] ?? null) ? $body['group'] : [];
            $code = normalizeGroupCode($g['id'] ?? null);
            if ($code === null) {
                respondError(400, 'Invalid group code.');
            }
            requireOfficerWrite($session, $code);
            $prune = !empty($body['pruneMissing']);
            $pdo->beginTransaction();
            upsertGroup($pdo, $code, $g);
            $lists = [
                'members' => ['key' => 'members', 'fn' => 'upsertMember'],
                'transactions' => ['key' => 'transactions', 'fn' => 'upsertTransaction'],
                'loan_accounts' => ['key' => 'loanAccounts', 'fn' => 'upsertLoanAccount'],
                'loan_requests' => ['key' => 'loanRequests', 'fn' => 'upsertLoanRequest'],
                'notices' => ['key' => 'notices', 'fn' => 'upsertNotice'],
                'external_borrowings' => ['key' => 'externalBorrowings', 'fn' => 'upsertExternalBorrowing'],
                'external_investments' => ['key' => 'externalInvestments', 'fn' => 'upsertExternalInvestment'],
            ];
            foreach ($lists as $table => $cfgItem) {
                $items = is_array($body[$cfgItem['key']] ?? null) ? $body[$cfgItem['key']] : [];
                $keepIds = [];
                foreach ($items as $item) {
                    if (is_array($item)) {
                        $cfgItem['fn']($pdo, $code, $item);
                        $sid = sanitizeId($item['id'] ?? null);
                        if ($sid !== null) {
                            $keepIds[] = $sid;
                        }
                    }
                }
                if ($prune) {
                    if (empty($keepIds)) {
                        $pdo->prepare('DELETE FROM ' . t($table) . ' WHERE group_id = ?')->execute([$code]);
                    } else {
                        $placeholders = implode(',', array_fill(0, count($keepIds), '?'));
                        $pdo->prepare('DELETE FROM ' . t($table) . ' WHERE group_id = ? AND id NOT IN (' . $placeholders . ')')
                            ->execute(array_merge([$code], $keepIds));
                    }
                }
            }
            $version = bumpGroupVersion($pdo, $code);
            $pdo->commit();
            respondJson(200, ['ok' => true, 'version' => $version]);

        case 'sync_consolidated_opening':
            if ($method !== 'POST') {
                respondError(405, 'Use POST.');
            }
            $session = requireSession($pdo);
            ensureGroupExtraSchema($pdo);
            $body = readJsonBody();
            $code = normalizeGroupCode($body['groupCode'] ?? null);
            if ($code === null) {
                respondError(400, 'Invalid group code.');
            }
            requireOfficerWrite($session, $code);
            $finStmt = $pdo->prepare('SELECT opening_finalized FROM ' . t('groups') . ' WHERE id = ? LIMIT 1');
            $finStmt->execute([$code]);
            $isFinalized = ((int)($finStmt->fetchColumn() ?: 0)) === 1;
            if ($isFinalized && $session['role'] !== 'SUPER_ADMIN') {
                respondError(403, 'One-time opening setup is finalized and locked.', 'OPENING_FINALIZED');
            }
            $pdo->beginTransaction();
            if (isset($body['establishmentDateMillis']) && is_numeric($body['establishmentDateMillis']) && (int)$body['establishmentDateMillis'] > 0) {
                $pdo->prepare('UPDATE ' . t('groups') . ' SET establishment_date_millis = ?, updated_at_millis = ? WHERE id = ?')
                    ->execute([(int)$body['establishmentDateMillis'], nowMillis(), $code]);
            }
            foreach (($body['deletedTransactionIds'] ?? []) as $delId) {
                $sid = sanitizeId(is_string($delId) ? $delId : null);
                if ($sid !== null) {
                    $pdo->prepare('DELETE FROM ' . t('transactions') . ' WHERE id = ? AND group_id = ?')->execute([$sid, $code]);
                }
            }
            foreach (($body['deletedLoanIds'] ?? []) as $delId) {
                $sid = sanitizeId(is_string($delId) ? $delId : null);
                if ($sid !== null) {
                    $pdo->prepare('DELETE FROM ' . t('loan_accounts') . ' WHERE id = ? AND group_id = ?')->execute([$sid, $code]);
                }
            }
            foreach (($body['loans'] ?? []) as $l) {
                if (is_array($l)) upsertLoanAccount($pdo, $code, $l);
            }
            foreach (($body['transactions'] ?? []) as $tx) {
                if (is_array($tx)) upsertTransaction($pdo, $code, $tx);
            }
            $version = bumpGroupVersion($pdo, $code);
            $pdo->commit();
            respondJson(200, ['ok' => true, 'version' => $version]);

        case 'finalize_opening':
            if ($method !== 'POST') {
                respondError(405, 'Use POST.');
            }
            $session = requireSession($pdo);
            ensureGroupExtraSchema($pdo);
            $body = readJsonBody();
            $code = normalizeGroupCode($body['groupCode'] ?? null);
            if ($code === null) {
                respondError(400, 'Invalid group code.');
            }
            requireOfficerWrite($session, $code);
            $now = nowMillis();
            $pdo->prepare('UPDATE ' . t('groups') . ' SET opening_finalized = 1, opening_finalized_at_millis = ?, updated_at_millis = ? WHERE id = ?')
                ->execute([$now, $now, $code]);
            respondJson(200, ['ok' => true, 'version' => bumpGroupVersion($pdo, $code), 'openingFinalizedAtMillis' => $now]);

        case 'save_transactions_bulk':
            if ($method !== 'POST') {
                respondError(405, 'Use POST.');
            }
            $session = requireSession($pdo);
            $body = readJsonBody();
            $code = normalizeGroupCode($body['groupCode'] ?? null);
            if ($code === null) {
                respondError(400, 'Invalid group code.');
            }
            requireOfficerWrite($session, $code);
            $pdo->beginTransaction();
            foreach (($body['deletedTransactionIds'] ?? []) as $delId) {
                $sid = sanitizeId(is_string($delId) ? $delId : null);
                if ($sid !== null) {
                    $pdo->prepare('DELETE FROM ' . t('transactions') . ' WHERE id = ? AND group_id = ?')->execute([$sid, $code]);
                }
            }
            foreach (($body['transactions'] ?? []) as $tx) {
                if (is_array($tx)) {
                    upsertTransaction($pdo, $code, $tx);
                }
            }
            foreach (($body['loans'] ?? []) as $l) {
                if (is_array($l)) {
                    upsertLoanAccount($pdo, $code, $l);
                }
            }
            $version = bumpGroupVersion($pdo, $code);
            $pdo->commit();
            respondJson(200, ['ok' => true, 'version' => $version]);

        case 'save_group':
            if ($method !== 'POST') respondError(405, 'Use POST.');
            $session = requireSession($pdo);
            $body = readJsonBody();
            $g = is_array($body['group'] ?? null) ? $body['group'] : [];
            $code = normalizeGroupCode($g['id'] ?? null);
            if ($code === null) respondError(400, 'Invalid group code.');
            requireOfficerWrite($session, $code);
            upsertGroup($pdo, $code, $g);
            $version = bumpGroupVersion($pdo, $code);
            respondJson(200, ['ok' => true, 'version' => $version]);

        case 'save_officer_passwords':
            if ($method !== 'POST') respondError(405, 'Use POST.');
            $session = requireSession($pdo);
            $body = readJsonBody();
            $code = normalizeGroupCode($body['groupCode'] ?? null);
            if ($code === null) respondError(400, 'Invalid group code.');
            requireOfficerWrite($session, $code);
            $pHash = sanitizeHashOrNull($body['presidentPasswordHash'] ?? null);
            $sHash = sanitizeHashOrNull($body['secretaryPasswordHash'] ?? null);
            $eHash = sanitizeHashOrNull($body['elevatedPasswordHash'] ?? null);
            $pdo->prepare(
                'UPDATE ' . t('groups') . ' SET
                    president_password_hash = COALESCE(?, president_password_hash),
                    secretary_password_hash = COALESCE(?, secretary_password_hash),
                    elevated_password_hash = COALESCE(?, elevated_password_hash),
                    sync_version = sync_version + 1,
                    updated_at_millis = ?
                 WHERE id = ?'
            )->execute([$pHash, $sHash, $eHash, nowMillis(), $code]);
            $v = (int)($pdo->query('SELECT sync_version FROM ' . t('groups') . ' WHERE id = ' . $pdo->quote($code))->fetchColumn() ?: 1);
            respondJson(200, ['ok' => true, 'version' => $v]);

        case 'bump_sync_version':
            if ($method !== 'POST') respondError(405, 'Use POST.');
            $session = requireSession($pdo);
            $body = readJsonBody();
            $code = normalizeGroupCode($body['groupCode'] ?? null);
            if ($code === null) respondError(400, 'Invalid group code.');
            requireOfficerWrite($session, $code);
            respondJson(200, ['ok' => true, 'version' => bumpGroupVersion($pdo, $code)]);

        case 'upsert_member':
        case 'upsert_transaction':
        case 'upsert_loan_account':
        case 'upsert_loan_request':
        case 'upsert_notice':
        case 'upsert_external_borrowing':
        case 'upsert_external_investment':
            if ($method !== 'POST') respondError(405, 'Use POST.');
            $session = requireSession($pdo);
            $body = readJsonBody();
            $code = normalizeGroupCode($body['groupCode'] ?? null);
            $item = is_array($body['item'] ?? null) ? $body['item'] : null;
            if ($code === null || !$item) respondError(400, 'groupCode and item are required.');
            if ($action === 'upsert_loan_request' && $session['role'] === 'MEMBER') {
                requireGroupRead($session, $code);
                $reqStatus = strtoupper(sanitizeStr($item['status'] ?? 'PENDING', 15));
                $reqMemberId = sanitizeId($item['memberId'] ?? null);
                if ($reqStatus !== 'PENDING' || $reqMemberId === null || $reqMemberId !== $session['member_id']) {
                    respondError(403, 'Members can only submit pending loan requests for themselves.', 'FORBIDDEN');
                }
            } else {
                requireOfficerWrite($session, $code);
            }
            match ($action) {
                'upsert_member' => upsertMember($pdo, $code, $item),
                'upsert_transaction' => upsertTransaction($pdo, $code, $item),
                'upsert_loan_account' => upsertLoanAccount($pdo, $code, $item),
                'upsert_loan_request' => upsertLoanRequest($pdo, $code, $item),
                'upsert_notice' => upsertNotice($pdo, $code, $item),
                'upsert_external_borrowing' => upsertExternalBorrowing($pdo, $code, $item),
                'upsert_external_investment' => upsertExternalInvestment($pdo, $code, $item),
            };
            respondJson(200, ['ok' => true, 'version' => bumpGroupVersion($pdo, $code)]);

        case 'delete_member':
        case 'delete_transaction':
        case 'delete_loan_account':
        case 'delete_loan_request':
        case 'delete_notice':
        case 'delete_external_borrowing':
        case 'delete_external_investment':
            if ($method !== 'POST') respondError(405, 'Use POST.');
            $session = requireSession($pdo);
            $body = readJsonBody();
            $code = normalizeGroupCode($body['groupCode'] ?? null);
            $id = sanitizeId($body['id'] ?? null);
            if ($code === null || $id === null) respondError(400, 'groupCode and id are required.');
            requireOfficerWrite($session, $code);
            $tableMap = [
                'delete_member' => 'members',
                'delete_transaction' => 'transactions',
                'delete_loan_account' => 'loan_accounts',
                'delete_loan_request' => 'loan_requests',
                'delete_notice' => 'notices',
                'delete_external_borrowing' => 'external_borrowings',
                'delete_external_investment' => 'external_investments',
            ];
            if ($action === 'delete_member') {
                ensureGroupExtraSchema($pdo);
                $memberName = sanitizeStr($body['memberName'] ?? '', 120);
                $reason = sanitizeStr($body['reason'] ?? '', 500);
                if ($memberName === '') {
                    $nmStmt = $pdo->prepare('SELECT name FROM ' . t('members') . ' WHERE id = ? AND group_id = ? LIMIT 1');
                    $nmStmt->execute([$id, $code]);
                    $memberName = sanitizeStr($nmStmt->fetchColumn() ?: '', 120);
                }
                $deletedBy = sanitizeStr(($session['officer_role'] ?? '') ?: ($session['role'] ?? ''), 40);
                $logId = 'del_' . bin2hex(random_bytes(8));
                $pdo->prepare(
                    'INSERT INTO ' . t('deleted_members') . '
                     (id, group_id, member_id, member_name, reason, deleted_by_role, deleted_at_millis)
                     VALUES (?, ?, ?, ?, ?, ?, ?)'
                )->execute([$logId, $code, $id, $memberName, $reason, $deletedBy, nowMillis()]);
            }
            $pdo->prepare('DELETE FROM ' . t($tableMap[$action]) . ' WHERE id = ? AND group_id = ?')->execute([$id, $code]);
            respondJson(200, ['ok' => true, 'version' => bumpGroupVersion($pdo, $code)]);

        case 'logout':
            $raw = getBearerToken();
            if ($raw !== null) {
                $pdo->prepare('DELETE FROM ' . t('sessions') . ' WHERE token_hash = ?')->execute([hash('sha256', $raw)]);
            }
            respondJson(200, ['ok' => true]);

        default:
            respondError(404, 'Unknown action: ' . $action, 'UNKNOWN_ACTION');
    }
} catch (Throwable $e) {
    if (isset($pdo) && $pdo instanceof PDO && $pdo->inTransaction()) {
        $pdo->rollBack();
    }
    error_log('SmartBachat API error: ' . $e->getMessage());
    respondError(500, 'Server error occurred. Check HostKarle PHP error log.', 'SERVER_ERROR');
}
