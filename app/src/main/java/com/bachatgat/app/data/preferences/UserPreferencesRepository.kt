package com.bachatgat.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.bachatgat.app.data.model.AppLanguage
import com.bachatgat.app.data.model.OfficerRole
import com.bachatgat.app.data.remote.RemoteAppConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "bachat_gat_prefs"
)

data class StoredHostKarleSession(
    val token: String,
    val role: String,
    val groupId: String?,
    val officerRole: String?,
    val elevated: Boolean,
    val expiresAtMillis: Long
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val SELECTED_GROUP_ID = stringPreferencesKey("selected_group_id")
        val LOGGED_IN_MEMBER_ID = stringPreferencesKey("logged_in_member_id")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val PRESIDENT_PWD_HASH = stringPreferencesKey("president_pwd_hash")
        val SECRETARY_PWD_HASH = stringPreferencesKey("secretary_pwd_hash")
        val ELEVATED_PWD_HASH = stringPreferencesKey("elevated_pwd_hash")
        val HAS_SERVER_PRESIDENT_PWD = booleanPreferencesKey("has_server_president_pwd")
        val HAS_SERVER_SECRETARY_PWD = booleanPreferencesKey("has_server_secretary_pwd")
        val SUPER_ADMIN_PIN_HASH = stringPreferencesKey("super_admin_pin_hash")
        val CLOUD_SYNC_GROUP_ID = stringPreferencesKey("cloud_sync_group_id")
        val CLOUD_SYNC_VERSION = longPreferencesKey("cloud_sync_version")
        val CLOUD_LAST_SYNCED_MILLIS = longPreferencesKey("cloud_last_synced_millis")
        val HAS_PENDING_LOCAL_SYNC = booleanPreferencesKey("has_pending_local_sync")
        val ESTABLISHMENT_DATE_MILLIS = longPreferencesKey("establishment_date_millis")

        val HK_SESSION_TOKEN = stringPreferencesKey("hk_session_token")
        val HK_SESSION_ROLE = stringPreferencesKey("hk_session_role")
        val HK_SESSION_GROUP_ID = stringPreferencesKey("hk_session_group_id")
        val HK_SESSION_OFFICER_ROLE = stringPreferencesKey("hk_session_officer_role")
        val HK_SESSION_ELEVATED = booleanPreferencesKey("hk_session_elevated")
        val HK_SESSION_EXPIRES_MILLIS = longPreferencesKey("hk_session_expires_millis")
        val REMOTE_APP_CONFIG_JSON = stringPreferencesKey("remote_app_config_json")
        val DISMISSED_ANNOUNCEMENT_TS = longPreferencesKey("dismissed_announcement_ts")
        val OFFICER_PIN_HASH = stringPreferencesKey("officer_pin_hash")
        val OFFICER_PIN_GROUP_ID = stringPreferencesKey("officer_pin_group_id")
        val OFFICER_PIN_ROLE = stringPreferencesKey("officer_pin_role")
        val OFFICER_BIOMETRIC_ENABLED = booleanPreferencesKey("officer_biometric_enabled")
        val PERSISTED_OFFICER_GROUP_ID = stringPreferencesKey("persisted_officer_group_id")
        val PERSISTED_OFFICER_ROLE = stringPreferencesKey("persisted_officer_role")
        val PERSISTED_OFFICER_ELEVATED = booleanPreferencesKey("persisted_officer_elevated")
    }

    val selectedGroupId: Flow<String?> = context.userPreferencesDataStore.data.map { prefs ->
        prefs[Keys.SELECTED_GROUP_ID]
    }

    val loggedInMemberId: Flow<String?> = context.userPreferencesDataStore.data.map { prefs ->
        prefs[Keys.LOGGED_IN_MEMBER_ID]
    }

    val language: Flow<AppLanguage> = context.userPreferencesDataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[Keys.LANGUAGE_CODE])
    }

    val hasPresidentPassword: Flow<Boolean> = context.userPreferencesDataStore.data.map { prefs ->
        !prefs[Keys.PRESIDENT_PWD_HASH].isNullOrBlank() || (prefs[Keys.HAS_SERVER_PRESIDENT_PWD] ?: false)
    }

    val hasSecretaryPassword: Flow<Boolean> = context.userPreferencesDataStore.data.map { prefs ->
        !prefs[Keys.SECRETARY_PWD_HASH].isNullOrBlank() || (prefs[Keys.HAS_SERVER_SECRETARY_PWD] ?: false)
    }

    val hasSuperAdminPin: Flow<Boolean> = context.userPreferencesDataStore.data.map { prefs ->
        !prefs[Keys.SUPER_ADMIN_PIN_HASH].isNullOrBlank()
    }

    val cloudSyncVersion: Flow<Long> = context.userPreferencesDataStore.data.map { prefs ->
        val activeId = prefs[Keys.SELECTED_GROUP_ID]
        if (!activeId.isNullOrBlank() && prefs[Keys.CLOUD_SYNC_GROUP_ID] == activeId) {
            prefs[Keys.CLOUD_SYNC_VERSION] ?: 0L
        } else {
            0L
        }
    }

    val cloudLastSyncedMillis: Flow<Long> = context.userPreferencesDataStore.data.map { prefs ->
        val activeId = prefs[Keys.SELECTED_GROUP_ID]
        if (!activeId.isNullOrBlank() && prefs[Keys.CLOUD_SYNC_GROUP_ID] == activeId) {
            prefs[Keys.CLOUD_LAST_SYNCED_MILLIS] ?: 0L
        } else {
            0L
        }
    }

    val hasPendingLocalSync: Flow<Boolean> = context.userPreferencesDataStore.data.map { prefs ->
        prefs[Keys.HAS_PENDING_LOCAL_SYNC] ?: false
    }

    val establishmentDateMillis: Flow<Long?> = context.userPreferencesDataStore.data.map { prefs ->
        prefs[Keys.ESTABLISHMENT_DATE_MILLIS]
    }

    suspend fun getHostKarleSession(): StoredHostKarleSession? {
        val prefs = context.userPreferencesDataStore.data.first()
        val token = prefs[Keys.HK_SESSION_TOKEN]?.takeIf { it.isNotBlank() } ?: return null
        val expires = prefs[Keys.HK_SESSION_EXPIRES_MILLIS] ?: 0L
        return StoredHostKarleSession(
            token = token,
            role = prefs[Keys.HK_SESSION_ROLE].orEmpty(),
            groupId = prefs[Keys.HK_SESSION_GROUP_ID],
            officerRole = prefs[Keys.HK_SESSION_OFFICER_ROLE],
            elevated = prefs[Keys.HK_SESSION_ELEVATED] ?: false,
            expiresAtMillis = expires
        )
    }

    suspend fun setHostKarleSession(
        token: String,
        role: String,
        groupId: String?,
        officerRole: String?,
        elevated: Boolean,
        expiresAtMillis: Long
    ) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.HK_SESSION_TOKEN] = token
            prefs[Keys.HK_SESSION_ROLE] = role
            if (groupId.isNullOrBlank()) prefs.remove(Keys.HK_SESSION_GROUP_ID) else prefs[Keys.HK_SESSION_GROUP_ID] = groupId
            if (officerRole.isNullOrBlank()) prefs.remove(Keys.HK_SESSION_OFFICER_ROLE) else prefs[Keys.HK_SESSION_OFFICER_ROLE] = officerRole
            prefs[Keys.HK_SESSION_ELEVATED] = elevated
            prefs[Keys.HK_SESSION_EXPIRES_MILLIS] = expiresAtMillis
        }
    }

    suspend fun clearHostKarleSession() {
        context.userPreferencesDataStore.edit { prefs ->
            prefs.remove(Keys.HK_SESSION_TOKEN)
            prefs.remove(Keys.HK_SESSION_ROLE)
            prefs.remove(Keys.HK_SESSION_GROUP_ID)
            prefs.remove(Keys.HK_SESSION_OFFICER_ROLE)
            prefs.remove(Keys.HK_SESSION_ELEVATED)
            prefs.remove(Keys.HK_SESSION_EXPIRES_MILLIS)
        }
    }

    suspend fun setPersistedOfficerSession(groupId: String?, role: OfficerRole?, elevated: Boolean = false) {
        context.userPreferencesDataStore.edit { prefs ->
            if (groupId.isNullOrBlank() || role == null) {
                prefs.remove(Keys.PERSISTED_OFFICER_GROUP_ID)
                prefs.remove(Keys.PERSISTED_OFFICER_ROLE)
                prefs.remove(Keys.PERSISTED_OFFICER_ELEVATED)
            } else {
                prefs[Keys.PERSISTED_OFFICER_GROUP_ID] = groupId
                prefs[Keys.PERSISTED_OFFICER_ROLE] = role.name
                prefs[Keys.PERSISTED_OFFICER_ELEVATED] = elevated
            }
        }
    }

    suspend fun getPersistedOfficerSession(groupId: String): Pair<OfficerRole, Boolean>? {
        val prefs = context.userPreferencesDataStore.data.first()
        val savedGroup = prefs[Keys.PERSISTED_OFFICER_GROUP_ID]
        val savedRole = prefs[Keys.PERSISTED_OFFICER_ROLE]
        if (!savedGroup.equals(groupId, ignoreCase = true) || savedRole.isNullOrBlank()) return null
        val parsedRole = runCatching { OfficerRole.valueOf(savedRole) }.getOrNull() ?: return null
        return parsedRole to (prefs[Keys.PERSISTED_OFFICER_ELEVATED] ?: false)
    }

    suspend fun setServerOfficerPasswordFlags(hasPresident: Boolean, hasSecretary: Boolean) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.HAS_SERVER_PRESIDENT_PWD] = hasPresident
            prefs[Keys.HAS_SERVER_SECRETARY_PWD] = hasSecretary
        }
    }

    suspend fun getEstablishmentDateMillis(): Long? {
        return context.userPreferencesDataStore.data.first()[Keys.ESTABLISHMENT_DATE_MILLIS]
    }

    suspend fun setEstablishmentDateMillis(millis: Long?) {
        context.userPreferencesDataStore.edit { prefs ->
            if (millis == null) {
                prefs.remove(Keys.ESTABLISHMENT_DATE_MILLIS)
            } else {
                prefs[Keys.ESTABLISHMENT_DATE_MILLIS] = millis
            }
        }
    }

    suspend fun getHasPendingLocalSync(): Boolean {
        return context.userPreferencesDataStore.data.first()[Keys.HAS_PENDING_LOCAL_SYNC] ?: false
    }

    suspend fun setHasPendingLocalSync(pending: Boolean) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.HAS_PENDING_LOCAL_SYNC] = pending
        }
    }

    suspend fun getSelectedGroupId(): String? {
        return context.userPreferencesDataStore.data.first()[Keys.SELECTED_GROUP_ID]
    }

    suspend fun setSelectedGroupId(groupId: String?) {
        context.userPreferencesDataStore.edit { prefs ->
            if (groupId == null) {
                prefs.remove(Keys.SELECTED_GROUP_ID)
            } else {
                prefs[Keys.SELECTED_GROUP_ID] = groupId
            }
        }
    }

    suspend fun getLoggedInMemberId(): String? {
        return context.userPreferencesDataStore.data.first()[Keys.LOGGED_IN_MEMBER_ID]
    }

    suspend fun setLoggedInMemberId(memberId: String?) {
        context.userPreferencesDataStore.edit { prefs ->
            if (memberId.isNullOrBlank()) {
                prefs.remove(Keys.LOGGED_IN_MEMBER_ID)
            } else {
                prefs[Keys.LOGGED_IN_MEMBER_ID] = memberId
            }
        }
    }

    suspend fun getSharedGroupSyncVersion(groupId: String): Long {
        val prefs = context.userPreferencesDataStore.data.first()
        return if (prefs[Keys.CLOUD_SYNC_GROUP_ID] == groupId) {
            prefs[Keys.CLOUD_SYNC_VERSION] ?: 0L
        } else {
            0L
        }
    }

    suspend fun updateSharedGroupSyncState(
        groupId: String,
        version: Long,
        syncedAtMillis: Long = System.currentTimeMillis()
    ) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.CLOUD_SYNC_GROUP_ID] = groupId
            prefs[Keys.CLOUD_SYNC_VERSION] = version
            prefs[Keys.CLOUD_LAST_SYNCED_MILLIS] = syncedAtMillis
        }
    }

    suspend fun clearGroupSessionState(
        preserveSuperAdminToken: Boolean = false,
        preserveAuthSession: Boolean = false
    ) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs.remove(Keys.SELECTED_GROUP_ID)
            prefs.remove(Keys.LOGGED_IN_MEMBER_ID)
            prefs.remove(Keys.PRESIDENT_PWD_HASH)
            prefs.remove(Keys.SECRETARY_PWD_HASH)
            prefs.remove(Keys.ELEVATED_PWD_HASH)
            prefs.remove(Keys.HAS_SERVER_PRESIDENT_PWD)
            prefs.remove(Keys.HAS_SERVER_SECRETARY_PWD)
            prefs.remove(Keys.CLOUD_SYNC_GROUP_ID)
            prefs.remove(Keys.CLOUD_SYNC_VERSION)
            prefs.remove(Keys.CLOUD_LAST_SYNCED_MILLIS)
            prefs[Keys.HAS_PENDING_LOCAL_SYNC] = false
            prefs.remove(Keys.ESTABLISHMENT_DATE_MILLIS)
            if (!preserveAuthSession) {
                prefs.remove(Keys.PERSISTED_OFFICER_GROUP_ID)
                prefs.remove(Keys.PERSISTED_OFFICER_ROLE)
                prefs.remove(Keys.PERSISTED_OFFICER_ELEVATED)
            }
            if (!preserveAuthSession && (!preserveSuperAdminToken || prefs[Keys.HK_SESSION_ROLE] != "SUPER_ADMIN")) {
                prefs.remove(Keys.HK_SESSION_TOKEN)
                prefs.remove(Keys.HK_SESSION_ROLE)
                prefs.remove(Keys.HK_SESSION_GROUP_ID)
                prefs.remove(Keys.HK_SESSION_OFFICER_ROLE)
                prefs.remove(Keys.HK_SESSION_ELEVATED)
                prefs.remove(Keys.HK_SESSION_EXPIRES_MILLIS)
            }
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_CODE] = language.code
        }
    }

    suspend fun getOfficerPasswordHash(role: OfficerRole): String? {
        val prefs = context.userPreferencesDataStore.data.first()
        return when (role) {
            OfficerRole.PRESIDENT -> prefs[Keys.PRESIDENT_PWD_HASH]
            OfficerRole.SECRETARY -> prefs[Keys.SECRETARY_PWD_HASH]
        }
    }

    suspend fun setOfficerPasswordHash(role: OfficerRole, hash: String?) {
        context.userPreferencesDataStore.edit { prefs ->
            val key = when (role) {
                OfficerRole.PRESIDENT -> Keys.PRESIDENT_PWD_HASH
                OfficerRole.SECRETARY -> Keys.SECRETARY_PWD_HASH
            }
            if (hash.isNullOrBlank()) {
                prefs.remove(key)
            } else {
                prefs[key] = hash
            }
        }
    }

    suspend fun getElevatedPasswordHash(): String {
        val prefs = context.userPreferencesDataStore.data.first()
        return prefs[Keys.ELEVATED_PWD_HASH]?.takeIf { it.isNotBlank() } ?: DEFAULT_ELEVATED_PWD_HASH
    }

    suspend fun getCustomElevatedPasswordHashOrNull(): String? {
        val prefs = context.userPreferencesDataStore.data.first()
        return prefs[Keys.ELEVATED_PWD_HASH]?.takeIf { it.isNotBlank() }
    }

    suspend fun setElevatedPasswordHash(hash: String?) {
        context.userPreferencesDataStore.edit { prefs ->
            if (hash.isNullOrBlank()) {
                prefs.remove(Keys.ELEVATED_PWD_HASH)
            } else {
                prefs[Keys.ELEVATED_PWD_HASH] = hash
            }
        }
    }

    suspend fun getSuperAdminPinHash(): String? {
        return context.userPreferencesDataStore.data.first()[Keys.SUPER_ADMIN_PIN_HASH]?.takeIf { it.isNotBlank() }
    }

    suspend fun setSuperAdminPinHash(hash: String) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.SUPER_ADMIN_PIN_HASH] = hash
        }
    }

    suspend fun getCachedRemoteAppConfig(): RemoteAppConfig {
        val raw = context.userPreferencesDataStore.data.first()[Keys.REMOTE_APP_CONFIG_JSON]
        if (raw.isNullOrBlank()) return RemoteAppConfig()
        return runCatching { configJson.decodeFromString<RemoteAppConfig>(raw) }.getOrDefault(RemoteAppConfig())
    }

    suspend fun setCachedRemoteAppConfig(config: RemoteAppConfig) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.REMOTE_APP_CONFIG_JSON] = configJson.encodeToString(config)
        }
    }

    suspend fun getDismissedAnnouncementTimestamp(): Long {
        return context.userPreferencesDataStore.data.first()[Keys.DISMISSED_ANNOUNCEMENT_TS] ?: 0L
    }

    suspend fun setDismissedAnnouncementTimestamp(ts: Long) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.DISMISSED_ANNOUNCEMENT_TS] = ts
        }
    }

    suspend fun getOfficerPinHash(groupId: String, role: OfficerRole): String? {
        val prefs = context.userPreferencesDataStore.data.first()
        if (prefs[Keys.OFFICER_PIN_GROUP_ID] != groupId) return null
        if (prefs[Keys.OFFICER_PIN_ROLE] != role.name) return null
        return prefs[Keys.OFFICER_PIN_HASH]?.takeIf { it.isNotBlank() }
    }

    suspend fun setOfficerPin(groupId: String, role: OfficerRole, pinHash: String, biometricEnabled: Boolean) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.OFFICER_PIN_GROUP_ID] = groupId
            prefs[Keys.OFFICER_PIN_ROLE] = role.name
            prefs[Keys.OFFICER_PIN_HASH] = pinHash
            prefs[Keys.OFFICER_BIOMETRIC_ENABLED] = biometricEnabled
        }
    }

    suspend fun clearOfficerPin() {
        context.userPreferencesDataStore.edit { prefs ->
            prefs.remove(Keys.OFFICER_PIN_GROUP_ID)
            prefs.remove(Keys.OFFICER_PIN_ROLE)
            prefs.remove(Keys.OFFICER_PIN_HASH)
            prefs.remove(Keys.OFFICER_BIOMETRIC_ENABLED)
        }
    }

    suspend fun isOfficerBiometricEnabled(groupId: String, role: OfficerRole): Boolean {
        val prefs = context.userPreferencesDataStore.data.first()
        return prefs[Keys.OFFICER_PIN_GROUP_ID] == groupId &&
            prefs[Keys.OFFICER_PIN_ROLE] == role.name &&
            (prefs[Keys.OFFICER_BIOMETRIC_ENABLED] ?: false)
    }

    suspend fun setOfficerBiometricEnabled(enabled: Boolean) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.OFFICER_BIOMETRIC_ENABLED] = enabled
        }
    }

    companion object {
        private val configJson = Json { ignoreUnknownKeys = true }
        // Salted PBKDF2WithHmacSHA256 hash (120,000 iterations) — no plaintext stored
        private const val DEFAULT_ELEVATED_PWD_HASH =
            "aIOikM5u+SMcgn+Adxk+3A==:9+XjmeCm4bZ/9YQ9HXk6TnduI6JzvTha0pt5/mxrq7Y="
    }
}
