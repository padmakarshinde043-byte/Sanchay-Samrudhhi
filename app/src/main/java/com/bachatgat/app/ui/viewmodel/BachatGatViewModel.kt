package com.bachatgat.app.ui.viewmodel

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.bachatgat.app.R
import com.bachatgat.app.data.export.MasterRegisterExporter
import com.bachatgat.app.data.export.ReportGenerator
import com.bachatgat.app.data.local.DeletedMemberLogEntity
import com.bachatgat.app.data.local.ExternalBorrowingEntity
import com.bachatgat.app.data.local.ExternalInvestmentEntity
import com.bachatgat.app.data.local.GroupNoticeEntity
import com.bachatgat.app.data.local.LoanAccountEntity
import com.bachatgat.app.data.local.LoanRequestEntity
import com.bachatgat.app.data.local.MemberEntity
import com.bachatgat.app.data.local.SavingGroupEntity
import com.bachatgat.app.data.local.TransactionEntity
import com.bachatgat.app.data.model.ActiveLoanItem
import com.bachatgat.app.data.model.AppLanguage
import com.bachatgat.app.data.model.BatchMemberEntryInput
import com.bachatgat.app.data.model.ConsolidatedGroupOpeningInput
import com.bachatgat.app.data.model.ConsolidatedOpeningIds
import com.bachatgat.app.data.model.ConsolidatedOpeningMapper
import com.bachatgat.app.data.model.ExternalInterestCalculator
import com.bachatgat.app.data.model.LoanInterestCalculator
import com.bachatgat.app.data.model.LoanRiskLevel
import com.bachatgat.app.data.model.MasterRegisterCalculator
import com.bachatgat.app.data.model.MasterRegisterSnapshot
import com.bachatgat.app.data.model.MemberFinancials
import com.bachatgat.app.data.model.MemberLoanHistoryRow
import com.bachatgat.app.data.model.MemberLoanRiskRow
import com.bachatgat.app.data.model.MemberRole
import com.bachatgat.app.data.model.MonthlyBatchMemberRow
import com.bachatgat.app.data.model.MonthlyDashboardSnapshot
import com.bachatgat.app.data.model.MonthlyDisbursementRow
import com.bachatgat.app.data.model.MonthlyLedgerItemRow
import com.bachatgat.app.data.model.OfficerRole
import com.bachatgat.app.data.model.PaidEmiRow
import com.bachatgat.app.data.model.PaidSavingRow
import com.bachatgat.app.data.model.PendingEmiRow
import com.bachatgat.app.data.model.PendingLoanRequestItem
import com.bachatgat.app.data.model.PendingSavingRow
import com.bachatgat.app.data.model.PeriodFilter
import com.bachatgat.app.data.model.PeriodSummary
import com.bachatgat.app.data.model.TransactionType
import com.bachatgat.app.data.preferences.UserPreferencesRepository
import com.bachatgat.app.data.remote.CloudOfficerPasswords
import com.bachatgat.app.data.remote.CloudSyncPullResult
import com.bachatgat.app.data.remote.GroupSearchPreview
import com.bachatgat.app.data.remote.HostKarleApiException
import com.bachatgat.app.data.remote.HostKarleCloudSyncRepository
import com.bachatgat.app.data.remote.RemoteAppConfig
import com.bachatgat.app.data.repository.BachatGatRepository
import com.bachatgat.app.data.security.MemberPasswordGenerator
import com.bachatgat.app.data.security.PasswordHasher
import com.bachatgat.app.ui.i18n.MarathiBankingStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar
import java.util.Locale
import java.util.UUID

data class BachatGatUiState(
    val isLoading: Boolean = true,
    val activeGroup: SavingGroupEntity? = null,
    val members: List<MemberEntity> = emptyList(),
    val memberFinancials: List<MemberFinancials> = emptyList(),
    val allGroupTransactions: List<TransactionEntity> = emptyList(),
    val periodTransactions: List<TransactionEntity> = emptyList(),
    val filteredTransactions: List<TransactionEntity> = emptyList(),
    val loanAccounts: List<LoanAccountEntity> = emptyList(),
    val loanRequests: List<LoanRequestEntity> = emptyList(),
    val groupNotices: List<GroupNoticeEntity> = emptyList(),
    val externalBorrowings: List<ExternalBorrowingEntity> = emptyList(),
    val externalInvestments: List<ExternalInvestmentEntity> = emptyList(),
    val monthlyDashboard: MonthlyDashboardSnapshot = MonthlyDashboardSnapshot(),
    val selectedMemberForLoanViewId: String? = null,
    val loggedInMemberId: String? = null,
    val periodSummary: PeriodSummary = PeriodSummary(),
    val overallSummary: PeriodSummary = PeriodSummary(),
    val selectedPeriod: PeriodFilter = PeriodFilter.THIS_MONTH,
    val selectedCategoryFilter: TransactionType? = null,
    val searchQuery: String = "",
    val language: AppLanguage = AppLanguage.MARATHI,
    val loggedInOfficer: OfficerRole? = null,
    val isElevatedSession: Boolean = false,
    val hasPresidentPassword: Boolean = false,
    val hasSecretaryPassword: Boolean = false,
    val currentYearMonthKey: String = "",
    val isSelectedMonthEditable: Boolean = true,
    val batchEntryRows: List<MonthlyBatchMemberRow> = emptyList(),
    val isCloudSyncing: Boolean = false,
    val hasPendingLocalSync: Boolean = false,
    val cloudSyncVersion: Long = 0L,
    val cloudLastSyncedMillis: Long = 0L,
    val cloudSyncError: String? = null,
    val establishmentDateMillis: Long? = null,
    val searchedGroupPreview: GroupSearchPreview? = null,
    val isSearchingGroup: Boolean = false,
    val groupSearchError: String? = null,
    val hasSuperAdminPinConfigured: Boolean = false,
    val isSuperAdminUnlocked: Boolean = false,
    val adminRegisteredGroups: List<SavingGroupEntity> = emptyList(),
    val isAdminBusy: Boolean = false
) {
    val activeGroupCode: String
        get() = activeGroup?.id.orEmpty()

    val loggedInMember: MemberEntity?
        get() = loggedInMemberId?.let { id -> members.firstOrNull { it.id == id } }

    val canEdit: Boolean
        get() = loggedInOfficer == OfficerRole.PRESIDENT || loggedInOfficer == OfficerRole.SECRETARY

    val canEditExistingMembers: Boolean
        get() = canEdit

    fun isYearMonthEditable(yearMonthKey: String): Boolean =
        isElevatedSession || currentYearMonthKey.isBlank() || yearMonthKey >= currentYearMonthKey

    fun canEditTransaction(@Suppress("UNUSED_PARAMETER") tx: TransactionEntity): Boolean = canEdit

    fun hasPasswordFor(role: OfficerRole): Boolean = when (role) {
        OfficerRole.PRESIDENT -> hasPresidentPassword
        OfficerRole.SECRETARY -> hasSecretaryPassword
    }
}

sealed class OfficerAuthResult {
    data object Success : OfficerAuthResult()
    data class Error(val message: String) : OfficerAuthResult()
}

@OptIn(ExperimentalCoroutinesApi::class)
class BachatGatViewModel(
    private val repository: BachatGatRepository,
    private val preferences: UserPreferencesRepository,
    private val cloudSync: HostKarleCloudSyncRepository
) : ViewModel() {

    private val initialCal = Calendar.getInstance()
    private val _selectedYearMonth = MutableStateFlow(
        initialCal.get(Calendar.YEAR) to initialCal.get(Calendar.MONTH)
    )
    private val _selectedMemberForLoanView = MutableStateFlow<String?>(null)
    private val _selectedPeriod = MutableStateFlow(PeriodFilter.THIS_MONTH)
    private val _selectedCategory = MutableStateFlow<TransactionType?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _loggedInOfficer = MutableStateFlow<OfficerRole?>(null)
    private val _isElevatedSession = MutableStateFlow(false)
    private val _isCloudSyncing = MutableStateFlow(false)
    private val _cloudSyncError = MutableStateFlow<String?>(null)
    private val _isBootstrapping = MutableStateFlow(true)
    private val _searchedGroupPreview = MutableStateFlow<GroupSearchPreview?>(null)
    private val _isSearchingGroup = MutableStateFlow(false)
    private val _groupSearchError = MutableStateFlow<String?>(null)
    private val _hasServerAdminPin = MutableStateFlow<Boolean?>(null)
    private val _isSuperAdminUnlocked = MutableStateFlow(false)
    private val _adminRegisteredGroups = MutableStateFlow<List<SavingGroupEntity>>(emptyList())
    private val _isAdminBusy = MutableStateFlow(false)
    private val _isSavingBatch = MutableStateFlow(false)
    val isSavingBatch: StateFlow<Boolean> = _isSavingBatch.asStateFlow()
    private val _remoteAppConfig = MutableStateFlow(RemoteAppConfig())
    val remoteAppConfig: StateFlow<RemoteAppConfig> = _remoteAppConfig.asStateFlow()
    private val _dismissedAnnouncementTs = MutableStateFlow(0L)
    val dismissedAnnouncementTs: StateFlow<Long> = _dismissedAnnouncementTs.asStateFlow()

    private var lastManualSyncAttemptMillis = 0L
    private var lastAppOpenSyncMillis = 0L
    private var consecutiveFailedAttempts = 0
    private var lockoutUntilMillis = 0L

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 6)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        viewModelScope.launch {
            var resolvedGroupId: String? = null
            try {
                val savedGroupId = preferences.getSelectedGroupId()
                if (!savedGroupId.isNullOrBlank()) {
                    resolvedGroupId = savedGroupId
                } else {
                    val localSnap = repository.getFullLocalSnapshot()
                    val hasRealLocalData = localSnap.members.isNotEmpty() ||
                        localSnap.transactions.isNotEmpty() ||
                        localSnap.loanAccounts.isNotEmpty() ||
                        localSnap.loanRequests.isNotEmpty() ||
                        localSnap.groupNotices.isNotEmpty()
                    if (hasRealLocalData && localSnap.groups.isNotEmpty()) {
                        val existingId = localSnap.groups.first().id
                        preferences.setSelectedGroupId(existingId)
                        resolvedGroupId = existingId
                    }
                }

                val storedSession = preferences.getHostKarleSession()
                if (storedSession != null) {
                    cloudSync.setSessionToken(storedSession.token)
                    if (storedSession.role == "OFFICER" &&
                        !resolvedGroupId.isNullOrBlank() &&
                        storedSession.groupId.equals(resolvedGroupId, ignoreCase = true)
                    ) {
                        _loggedInOfficer.value = storedSession.officerRole?.let {
                            runCatching { OfficerRole.valueOf(it) }.getOrNull()
                        }
                        _isElevatedSession.value = storedSession.elevated
                    }
                }
                if (_loggedInOfficer.value == null && !resolvedGroupId.isNullOrBlank()) {
                    val persistedOfficer = preferences.getPersistedOfficerSession(resolvedGroupId)
                    if (persistedOfficer != null) {
                        _loggedInOfficer.value = persistedOfficer.first
                        _isElevatedSession.value = persistedOfficer.second
                    }
                }
            } finally {
                // Render UI immediately without blocking on remote network calls
                _isBootstrapping.value = false
            }

            launch {
                refreshAdminStatus()
            }
            launch {
                _remoteAppConfig.value = preferences.getCachedRemoteAppConfig()
                _dismissedAnnouncementTs.value = preferences.getDismissedAnnouncementTimestamp()
                refreshRemoteAppConfig()
            }

            if (!resolvedGroupId.isNullOrBlank() && cloudSync.hasActiveToken()) {
                lastAppOpenSyncMillis = System.currentTimeMillis()
                launch {
                    performCloudSync(userInitiated = false)
                }
            }
        }

        // Periodic push loop: sends pending local changes to HostKarle without repeated cloud fetching
        viewModelScope.launch {
            while (true) {
                delay(PERIODIC_LOCAL_PUSH_INTERVAL_MS)
                val targetGroupId = preferences.getSelectedGroupId()
                if (!targetGroupId.isNullOrBlank() &&
                    cloudSync.hasActiveToken() &&
                    preferences.getHasPendingLocalSync() &&
                    !_isCloudSyncing.value
                ) {
                    performCloudSync(userInitiated = false)
                }
            }
        }
    }

    private val activeGroupFlow = combine(
        preferences.selectedGroupId,
        repository.allGroups
    ) { selectedId, groups ->
        if (selectedId.isNullOrBlank()) {
            null
        } else {
            groups.firstOrNull { it.id == selectedId }
        }
    }

    private val membersFlow = activeGroupFlow.flatMapLatest { group ->
        if (group == null) {
            flowOf(emptyList())
        } else {
            repository.observeMembers(group.id).map { sortMembersCanonically(it) }
        }
    }

    private val transactionsFlow = activeGroupFlow.flatMapLatest { group ->
        if (group == null) flowOf(emptyList()) else repository.observeTransactions(group.id)
    }

    private val loanAccountsFlow = activeGroupFlow.flatMapLatest { group ->
        if (group == null) flowOf(emptyList()) else repository.observeLoanAccounts(group.id)
    }

    private val loanRequestsFlow = activeGroupFlow.flatMapLatest { group ->
        if (group == null) flowOf(emptyList()) else repository.observeLoanRequests(group.id)
    }

    private val noticesFlow = activeGroupFlow.flatMapLatest { group ->
        if (group == null) flowOf(emptyList()) else repository.observeGroupNotices(group.id)
    }

    private val externalBorrowingsFlow = activeGroupFlow.flatMapLatest { group ->
        if (group == null) flowOf(emptyList()) else repository.observeExternalBorrowings(group.id)
    }

    private val externalInvestmentsFlow = activeGroupFlow.flatMapLatest { group ->
        if (group == null) flowOf(emptyList()) else repository.observeExternalInvestments(group.id)
    }

    private val externalFinanceFlow = combine(
        externalBorrowingsFlow,
        externalInvestmentsFlow
    ) { borrowings, investments -> borrowings to investments }

    private val groupLedgerDataFlow = combine(
        activeGroupFlow,
        membersFlow,
        transactionsFlow,
        loanAccountsFlow,
        loanRequestsFlow
    ) { group, members, txs, loans, requests ->
        GroupLedgerData(group, members, txs, loans, requests)
    }

    private val syncAndPendingFlow = combine(
        _isCloudSyncing,
        preferences.hasPendingLocalSync
    ) { syncing, pending -> syncing to pending }

    private val cloudStatusFlow = combine(
        syncAndPendingFlow,
        preferences.cloudSyncVersion,
        preferences.cloudLastSyncedMillis,
        _cloudSyncError,
        preferences.establishmentDateMillis
    ) { (syncing, pending), version, lastMillis, error, estMillis ->
        CloudStatusSnapshot(syncing, pending, version, lastMillis, error, estMillis)
    }

    private val officerSessionFlow = combine(
        _loggedInOfficer,
        _isElevatedSession,
        preferences.loggedInMemberId
    ) { officer, elevated, memberId ->
        Triple(officer, elevated, memberId)
    }

    private val authAndNoticesFlow = combine(
        officerSessionFlow,
        preferences.hasPresidentPassword,
        preferences.hasSecretaryPassword,
        noticesFlow,
        cloudStatusFlow
    ) { (officer, elevated, memberId), hasPres, hasSec, notices, cloudStatus ->
        AuthAndNoticesSnapshot(officer, elevated, memberId, hasPres, hasSec, notices, cloudStatus)
    }

    private val hasSuperAdminPinEffectiveFlow = combine(
        _hasServerAdminPin,
        preferences.hasSuperAdminPin
    ) { serverPin, localPin ->
        serverPin ?: localPin
    }

    private val multiGroupAndAdminFlow = combine(
        _isBootstrapping,
        _searchedGroupPreview,
        _isSearchingGroup,
        _groupSearchError,
        combine(
            hasSuperAdminPinEffectiveFlow,
            _isSuperAdminUnlocked,
            _adminRegisteredGroups,
            _isAdminBusy
        ) { hasPin, unlocked, groups, busy ->
            AdminStateSnapshot(hasPin, unlocked, groups, busy)
        }
    ) { bootstrapping, preview, searching, searchErr, admin ->
        MultiGroupAndAdminSnapshot(bootstrapping, preview, searching, searchErr, admin)
    }

    private val monthSelectionFlow = combine(
        _selectedYearMonth,
        _selectedMemberForLoanView
    ) { ym, selectedMemberId ->
        MonthSelectionParams(ym.first, ym.second, selectedMemberId)
    }

    private val txFilterFlow = combine(
        _selectedPeriod,
        _selectedCategory,
        _searchQuery
    ) { period, category, query ->
        TxFilterParams(period, category, query)
    }

    // Heavy ledger & monthly snapshot calculations decoupled from search/category filters and run off Main
    private val computedLedgerFlow = combine(
        groupLedgerDataFlow,
        externalFinanceFlow,
        monthSelectionFlow
    ) { ledger, (extBorrowings, extInvestments), monthSel ->
        val activeGroup = ledger.group
        val members = ledger.members
        val allTx = ledger.transactions
        val loanAccounts = ledger.loanAccounts
        val loanRequests = ledger.loanRequests

        val memberMap = members.associateBy { it.id }
        val txByMember = allTx.groupBy { it.memberId }

        val memberFinancials = members.map { member ->
            val mTx = txByMember[member.id].orEmpty()
            var savings = 0.0
            var loanTaken = 0.0
            var loanRepaid = 0.0
            var interest = 0.0
            var lateFees = 0.0
            mTx.forEach { tx ->
                when (parseTransactionType(tx.type)) {
                    TransactionType.MONTHLY_SAVING -> savings += tx.amount
                    TransactionType.EXTRA_SAVING -> savings += tx.amount
                    TransactionType.SAVING_REFUND -> savings -= tx.amount
                    TransactionType.LOAN_DISBURSED -> loanTaken += tx.amount
                    TransactionType.LOAN_REPAYMENT -> loanRepaid += tx.amount
                    TransactionType.LOAN_INTEREST -> interest += tx.amount
                    TransactionType.LATE_FEE -> lateFees += tx.amount
                    else -> Unit
                }
            }
            MemberFinancials(
                memberId = member.id,
                name = member.name,
                phone = member.phone,
                email = member.email,
                role = parseMemberRole(member.role),
                joinedAt = member.joinedAt,
                totalSavings = savings.coerceAtLeast(0.0),
                totalLoanTaken = loanTaken,
                totalLoanRepaid = loanRepaid,
                totalInterestPaid = interest,
                totalLateFees = lateFees,
                transactionCount = mTx.size
            )
        }

        val overallSummary = computeSummary(allTx)
        val monthlySnapshot = if (activeGroup != null) {
            computeMonthlyDashboardSnapshot(
                group = activeGroup,
                members = members,
                memberFinancials = memberFinancials,
                allTx = allTx,
                loanAccounts = loanAccounts,
                loanRequests = loanRequests,
                externalBorrowings = extBorrowings,
                externalInvestments = extInvestments,
                overallSummary = overallSummary,
                year = monthSel.year,
                monthIndex = monthSel.monthIndex
            )
        } else {
            MonthlyDashboardSnapshot(
                year = monthSel.year,
                monthIndex = monthSel.monthIndex,
                yearMonthKey = formatYearMonthKey(monthSel.year, monthSel.monthIndex),
                marathiMonthYearLabel = formatMarathiMonthYear(monthSel.year, monthSel.monthIndex)
            )
        }

        val batchRows = if (activeGroup != null) {
            computeBatchEntryRows(
                group = activeGroup,
                members = members,
                allTx = allTx,
                loanAccounts = loanAccounts,
                yearMonthKey = monthlySnapshot.yearMonthKey
            )
        } else {
            emptyList()
        }

        ComputedLedgerSnapshot(
            ledger = ledger,
            externalBorrowings = extBorrowings,
            externalInvestments = extInvestments,
            memberMap = memberMap,
            memberFinancials = memberFinancials,
            overallSummary = overallSummary,
            monthlyDashboard = monthlySnapshot,
            batchEntryRows = batchRows,
            requestedSelectedMemberId = monthSel.selectedMemberForLoanViewId
        )
    }.flowOn(Dispatchers.Default)

    val uiState: StateFlow<BachatGatUiState> = combine(
        computedLedgerFlow,
        txFilterFlow,
        authAndNoticesFlow,
        multiGroupAndAdminFlow
    ) { computed, txFilter, authAndNotices, multiGroup ->
        val ledger = computed.ledger
        val activeGroup = ledger.group
        val members = ledger.members
        val allTx = ledger.transactions
        val memberMap = computed.memberMap

        val periodStart = periodStartMillis(txFilter.period)
        val periodTx = if (periodStart == null) {
            allTx
        } else {
            allTx.filter { it.dateMillis >= periodStart }
        }

        val queryLower = txFilter.query.trim().lowercase()
        val filteredTx = if (txFilter.category == null && queryLower.isEmpty()) {
            periodTx
        } else {
            periodTx.filter { tx ->
                val typeMatch = txFilter.category == null || tx.type == txFilter.category.name
                val queryMatch = if (queryLower.isEmpty()) {
                    true
                } else {
                    val memberName = tx.memberId?.let { memberMap[it]?.name }.orEmpty().lowercase()
                    val note = tx.note.lowercase()
                    memberName.contains(queryLower) || note.contains(queryLower)
                }
                typeMatch && queryMatch
            }
        }

        val validLoggedInMemberId = authAndNotices.loggedInMemberId
            ?.takeIf { id -> members.any { it.id == id } }
        val resolvedSelectedMemberId = computed.requestedSelectedMemberId
            ?.takeIf { id -> members.any { it.id == id } }
            ?: validLoggedInMemberId
            ?: members.firstOrNull()?.id

        val todayYmKey = currentYearMonthKey()
        val selectedYmEditable = authAndNotices.isElevatedSession || computed.monthlyDashboard.yearMonthKey >= todayYmKey

        BachatGatUiState(
            isLoading = multiGroup.isBootstrapping,
            activeGroup = activeGroup,
            members = members,
            memberFinancials = computed.memberFinancials,
            allGroupTransactions = allTx,
            periodTransactions = periodTx,
            filteredTransactions = filteredTx,
            loanAccounts = ledger.loanAccounts,
            loanRequests = ledger.loanRequests,
            groupNotices = authAndNotices.notices,
            externalBorrowings = computed.externalBorrowings,
            externalInvestments = computed.externalInvestments,
            monthlyDashboard = computed.monthlyDashboard,
            selectedMemberForLoanViewId = resolvedSelectedMemberId,
            loggedInMemberId = validLoggedInMemberId,
            periodSummary = computeSummary(periodTx),
            overallSummary = computed.overallSummary,
            selectedPeriod = txFilter.period,
            selectedCategoryFilter = txFilter.category,
            searchQuery = txFilter.query,
            language = AppLanguage.MARATHI,
            loggedInOfficer = authAndNotices.loggedInOfficer,
            isElevatedSession = authAndNotices.isElevatedSession,
            hasPresidentPassword = authAndNotices.hasPresidentPassword,
            hasSecretaryPassword = authAndNotices.hasSecretaryPassword,
            currentYearMonthKey = todayYmKey,
            isSelectedMonthEditable = selectedYmEditable,
            batchEntryRows = computed.batchEntryRows,
            isCloudSyncing = authAndNotices.cloudStatus.isSyncing,
            hasPendingLocalSync = authAndNotices.cloudStatus.hasPendingLocalSync,
            cloudSyncVersion = authAndNotices.cloudStatus.syncVersion,
            cloudLastSyncedMillis = authAndNotices.cloudStatus.lastSyncedMillis,
            cloudSyncError = authAndNotices.cloudStatus.error,
            establishmentDateMillis = authAndNotices.cloudStatus.establishmentDateMillis,
            searchedGroupPreview = multiGroup.searchedGroupPreview,
            isSearchingGroup = multiGroup.isSearchingGroup,
            groupSearchError = multiGroup.groupSearchError,
            hasSuperAdminPinConfigured = multiGroup.admin.hasSuperAdminPinConfigured,
            isSuperAdminUnlocked = multiGroup.admin.isSuperAdminUnlocked,
            adminRegisteredGroups = multiGroup.admin.adminRegisteredGroups,
            isAdminBusy = multiGroup.admin.isAdminBusy
        )
    }.flowOn(Dispatchers.Default).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BachatGatUiState()
    )

    // --- Shared HostKarle Sync (App-Open Pull + Periodic Local Push) ---

    fun syncOnAppOpen() {
        val now = System.currentTimeMillis()
        if (_isCloudSyncing.value) return
        if (now - lastAppOpenSyncMillis < APP_OPEN_SYNC_MIN_INTERVAL_MS) return
        lastAppOpenSyncMillis = now
        viewModelScope.launch {
            performCloudSync(userInitiated = false)
        }
    }

    fun triggerManualCloudSync() {
        val now = System.currentTimeMillis()
        if (_isCloudSyncing.value) return
        if (now - lastManualSyncAttemptMillis < MANUAL_SYNC_COOLDOWN_MS) {
            viewModelScope.launch {
                _messages.emit(MarathiBankingStrings.cloudSyncCooldownMsg)
            }
            return
        }
        lastManualSyncAttemptMillis = now
        lastAppOpenSyncMillis = now
        viewModelScope.launch {
            performCloudSync(userInitiated = true)
        }
    }

    private suspend fun performCloudSync(userInitiated: Boolean) {
        if (_isCloudSyncing.value) return
        val targetGroupId = preferences.getSelectedGroupId() ?: uiState.value.activeGroup?.id
        if (targetGroupId.isNullOrBlank()) {
            if (userInitiated) _messages.emit(MarathiBankingStrings.groupNotFoundMessage)
            return
        }
        if (!cloudSync.hasActiveToken()) {
            val msg = "कृपया सर्व्हर सिंकसाठी गट कोड व पासवर्डने पुन्हा लॉगिन करा."
            if (userInitiated) {
                _cloudSyncError.value = msg
                _messages.emit(msg)
            }
            return
        }
        _isCloudSyncing.value = true
        _cloudSyncError.value = null
        try {
            val localVersion = preferences.getSharedGroupSyncVersion(targetGroupId)
            val localSnap = repository.getFullLocalSnapshot()
            val localGroup = localSnap.groups.firstOrNull { it.id == targetGroupId }
            val estMillis = preferences.getEstablishmentDateMillis()
            val localPasswords = readLocalOfficerPasswords()
            val hasPendingLocal = preferences.getHasPendingLocalSync()
            val hasRealLocalData = localSnap.members.any { it.groupId == targetGroupId } ||
                localSnap.transactions.any { it.groupId == targetGroupId } ||
                localSnap.loanAccounts.any { it.groupId == targetGroupId } ||
                localSnap.loanRequests.any { it.groupId == targetGroupId } ||
                localSnap.groupNotices.any { it.groupId == targetGroupId } ||
                localSnap.externalBorrowings.any { it.groupId == targetGroupId } ||
                localSnap.externalInvestments.any { it.groupId == targetGroupId } ||
                localPasswords.hasAny()

            // Step A: Push any unsynced local changes to HostKarle first (if officer/admin)
            if (hasPendingLocal && localGroup != null && (_loggedInOfficer.value != null || _isSuperAdminUnlocked.value)) {
                val nextVer = (localVersion + 1L).coerceAtLeast(1L)
                val pushRes = cloudSync.uploadFullSnapshot(
                    group = localGroup.copy(id = targetGroupId),
                    establishmentDateMillis = estMillis,
                    officerPasswords = localPasswords,
                    members = localSnap.members.filter { it.groupId == targetGroupId },
                    transactions = localSnap.transactions.filter { it.groupId == targetGroupId },
                    loanAccounts = localSnap.loanAccounts.filter { it.groupId == targetGroupId },
                    loanRequests = localSnap.loanRequests.filter { it.groupId == targetGroupId },
                    notices = localSnap.groupNotices.filter { it.groupId == targetGroupId },
                    externalBorrowings = localSnap.externalBorrowings.filter { it.groupId == targetGroupId },
                    externalInvestments = localSnap.externalInvestments.filter { it.groupId == targetGroupId },
                    nextVersion = nextVer,
                    pruneMissing = true
                )
                val pushError = pushRes.exceptionOrNull()
                if (pushError != null) {
                    val msg = HostKarleCloudSyncRepository.formatSyncError(pushError)
                    _cloudSyncError.value = msg
                    if (userInitiated) _messages.emit(msg)
                    return
                }
                val pushedVersion = pushRes.getOrThrow()
                preferences.setHasPendingLocalSync(false)
                preferences.updateSharedGroupSyncState(targetGroupId, pushedVersion)
                if (userInitiated) _messages.emit(MarathiBankingStrings.cloudSyncSuccessMsg)
                return
            }

            // Step B: Lightweight group_version check (~80 bytes) before pulling full snapshot
            val forcePull = localVersion == 0L && !hasRealLocalData
            if (!forcePull && localVersion > 0L) {
                val versionRes = cloudSync.fetchGroupVersionOnly(targetGroupId)
                val remoteVersion = versionRes.getOrNull()
                if (remoteVersion != null && remoteVersion <= localVersion) {
                    preferences.updateSharedGroupSyncState(targetGroupId, remoteVersion)
                    if (userInitiated) _messages.emit(MarathiBankingStrings.cloudUpToDateMsg)
                    return
                }
            }

            val pullResult = cloudSync.pullIfCloudNewer(
                groupId = targetGroupId,
                localLastSyncedVersion = localVersion,
                forceFullPull = forcePull
            )

            pullResult.onSuccess { outcome ->
                when (outcome) {
                    is CloudSyncPullResult.NeedsInitialUpload -> {
                        if ((!hasRealLocalData && !userInitiated) || localGroup == null) {
                            return@onSuccess
                        }
                        val groupToUpload = localGroup.copy(id = targetGroupId)
                        val uploadRes = cloudSync.uploadFullSnapshot(
                            group = groupToUpload,
                            establishmentDateMillis = estMillis,
                            officerPasswords = localPasswords,
                            members = localSnap.members.filter { it.groupId == targetGroupId },
                            transactions = localSnap.transactions.filter { it.groupId == targetGroupId },
                            loanAccounts = localSnap.loanAccounts.filter { it.groupId == targetGroupId },
                            loanRequests = localSnap.loanRequests.filter { it.groupId == targetGroupId },
                            notices = localSnap.groupNotices.filter { it.groupId == targetGroupId },
                            externalBorrowings = localSnap.externalBorrowings.filter { it.groupId == targetGroupId },
                            externalInvestments = localSnap.externalInvestments.filter { it.groupId == targetGroupId },
                            nextVersion = 1L,
                            pruneMissing = false
                        )
                        uploadRes.onSuccess { newVersion ->
                            preferences.setHasPendingLocalSync(false)
                            preferences.updateSharedGroupSyncState(targetGroupId, newVersion)
                            if (userInitiated) _messages.emit(MarathiBankingStrings.cloudSyncSuccessMsg)
                        }.onFailure { err ->
                            preferences.setHasPendingLocalSync(true)
                            val msg = HostKarleCloudSyncRepository.formatSyncError(err)
                            _cloudSyncError.value = msg
                            if (userInitiated) _messages.emit(msg)
                        }
                    }

                    is CloudSyncPullResult.UpToDate -> {
                        val groupForPush = (localGroup ?: SavingGroupEntity(
                            id = targetGroupId,
                            name = MarathiBankingStrings.defaultGroupName
                        )).copy(id = targetGroupId)
                        val pushedMissing = reconcileOfficerPasswords(
                            cloudPasswords = outcome.officerPasswords,
                            localPasswords = localPasswords,
                            groupForUpload = groupForPush,
                            establishmentDateMillis = estMillis,
                            currentCloudVersion = outcome.version
                        )
                        if (!pushedMissing) {
                            preferences.updateSharedGroupSyncState(targetGroupId, outcome.version)
                        }
                        if (userInitiated) _messages.emit(MarathiBankingStrings.cloudUpToDateMsg)
                    }

                    is CloudSyncPullResult.UpdatedData -> {
                        val normGroup = outcome.group.copy(id = targetGroupId)
                        val normMembers = outcome.members.map { it.copy(groupId = targetGroupId) }
                        val normTx = outcome.transactions.map { it.copy(groupId = targetGroupId) }
                        val normLoans = outcome.loanAccounts.map { it.copy(groupId = targetGroupId) }
                        val normReqs = outcome.loanRequests.map { it.copy(groupId = targetGroupId) }
                        val normNotices = outcome.notices.map { it.copy(groupId = targetGroupId) }
                        val normExtBorrow = outcome.externalBorrowings.map { it.copy(groupId = targetGroupId) }
                        val normExtInvest = outcome.externalInvestments.map { it.copy(groupId = targetGroupId) }
                        repository.replaceAllFromCloud(
                            group = normGroup,
                            members = normMembers,
                            transactions = normTx,
                            loanAccounts = normLoans,
                            loanRequests = normReqs,
                            notices = normNotices,
                            externalBorrowings = normExtBorrow,
                            externalInvestments = normExtInvest
                        )
                        outcome.establishmentDateMillis?.let {
                            preferences.setEstablishmentDateMillis(it)
                        }
                        if (outcome.hasPresidentPassword != null || outcome.hasSecretaryPassword != null) {
                            preferences.setServerOfficerPasswordFlags(
                                hasPresident = outcome.hasPresidentPassword ?: !outcome.officerPasswords.presidentPasswordHash.isNullOrBlank(),
                                hasSecretary = outcome.hasSecretaryPassword ?: !outcome.officerPasswords.secretaryPasswordHash.isNullOrBlank()
                            )
                        }
                        preferences.setSelectedGroupId(targetGroupId)
                        preferences.setHasPendingLocalSync(false)
                        val pushedMissing = reconcileOfficerPasswords(
                            cloudPasswords = outcome.officerPasswords,
                            localPasswords = localPasswords,
                            groupForUpload = normGroup,
                            establishmentDateMillis = outcome.establishmentDateMillis ?: estMillis,
                            currentCloudVersion = outcome.version
                        )
                        if (!pushedMissing) {
                            preferences.updateSharedGroupSyncState(targetGroupId, outcome.version)
                        }
                        if (userInitiated) _messages.emit(MarathiBankingStrings.cloudSyncSuccessMsg)
                    }
                }
            }.onFailure { err ->
                val msg = HostKarleCloudSyncRepository.formatSyncError(err)
                _cloudSyncError.value = msg
                if (userInitiated) _messages.emit(msg)
            }
        } finally {
            _isCloudSyncing.value = false
        }
    }

    private suspend fun readLocalOfficerPasswords(): CloudOfficerPasswords =
        CloudOfficerPasswords(
            presidentPasswordHash = preferences.getOfficerPasswordHash(OfficerRole.PRESIDENT)?.takeIf { it.isNotBlank() },
            secretaryPasswordHash = preferences.getOfficerPasswordHash(OfficerRole.SECRETARY)?.takeIf { it.isNotBlank() },
            elevatedPasswordHash = preferences.getCustomElevatedPasswordHashOrNull()
        )

    private suspend fun saveCloudOfficerPasswordsLocally(cloudPasswords: CloudOfficerPasswords) {
        cloudPasswords.presidentPasswordHash?.takeIf { it.isNotBlank() }?.let { cloudHash ->
            if (preferences.getOfficerPasswordHash(OfficerRole.PRESIDENT) != cloudHash) {
                preferences.setOfficerPasswordHash(OfficerRole.PRESIDENT, cloudHash)
            }
        }
        cloudPasswords.secretaryPasswordHash?.takeIf { it.isNotBlank() }?.let { cloudHash ->
            if (preferences.getOfficerPasswordHash(OfficerRole.SECRETARY) != cloudHash) {
                preferences.setOfficerPasswordHash(OfficerRole.SECRETARY, cloudHash)
            }
        }
        cloudPasswords.elevatedPasswordHash?.takeIf { it.isNotBlank() }?.let { cloudHash ->
            if (preferences.getCustomElevatedPasswordHashOrNull() != cloudHash) {
                preferences.setElevatedPasswordHash(cloudHash)
            }
        }
    }

    private suspend fun reconcileOfficerPasswords(
        cloudPasswords: CloudOfficerPasswords,
        localPasswords: CloudOfficerPasswords,
        groupForUpload: SavingGroupEntity,
        establishmentDateMillis: Long?,
        currentCloudVersion: Long
    ): Boolean {
        saveCloudOfficerPasswordsLocally(cloudPasswords)

        val missingInCloud = CloudOfficerPasswords(
            presidentPasswordHash = if (cloudPasswords.presidentPasswordHash.isNullOrBlank()) {
                localPasswords.presidentPasswordHash
            } else null,
            secretaryPasswordHash = if (cloudPasswords.secretaryPasswordHash.isNullOrBlank()) {
                localPasswords.secretaryPasswordHash
            } else null,
            elevatedPasswordHash = if (cloudPasswords.elevatedPasswordHash.isNullOrBlank()) {
                localPasswords.elevatedPasswordHash
            } else null
        )

        if (!missingInCloud.hasAny() || _loggedInOfficer.value == null) return false

        val pushRes = cloudSync.saveOfficerPasswords(
            group = groupForUpload,
            establishmentDateMillis = establishmentDateMillis,
            passwords = missingInCloud
        )
        return if (pushRes.isSuccess) {
            preferences.setHasPendingLocalSync(false)
            preferences.updateSharedGroupSyncState(
                groupForUpload.id,
                (currentCloudVersion + 1L).coerceAtLeast(1L)
            )
            true
        } else {
            preferences.setHasPendingLocalSync(true)
            false
        }
    }

    private suspend fun markLocalCloudWriteSuccess() {
        val groupId = preferences.getSelectedGroupId() ?: uiState.value.activeGroup?.id ?: return
        val current = preferences.getSharedGroupSyncVersion(groupId)
        preferences.setHasPendingLocalSync(false)
        preferences.updateSharedGroupSyncState(groupId, (current + 1L).coerceAtLeast(1L))
        _cloudSyncError.value = null
    }

    private suspend fun handleBackgroundSyncFailure(err: Throwable) {
        preferences.setHasPendingLocalSync(true)
        _cloudSyncError.value = HostKarleCloudSyncRepository.formatSyncError(err)
    }

    // --- Multi-Group Discovery, Member Login (2027), Officer Setup & Hidden Super Admin ---

    fun clearSearchedGroupPreview() {
        _searchedGroupPreview.value = null
        _groupSearchError.value = null
    }

    fun searchGroupByCode(rawCode: String, onFound: (GroupSearchPreview) -> Unit = {}) {
        val code = HostKarleCloudSyncRepository.normalizeGroupCodeOrNull(rawCode)
        if (code == null) {
            _groupSearchError.value = MarathiBankingStrings.groupNotFoundMessage
            _searchedGroupPreview.value = null
            return
        }
        viewModelScope.launch {
            _isSearchingGroup.value = true
            _groupSearchError.value = null
            val cloudRes = cloudSync.searchGroupPreviewByCode(code)
            val err = cloudRes.exceptionOrNull()
            val rawPreview = cloudRes.getOrNull() ?: findLocalGroupPreviewFallback(code)
            val preview = rawPreview?.let(::ensureOfficersInPreview)
            _isSearchingGroup.value = false
            if (preview != null) {
                _searchedGroupPreview.value = preview
                onFound(preview)
            } else {
                _searchedGroupPreview.value = null
                _groupSearchError.value = if (err != null && err !is HostKarleApiException) {
                    HostKarleCloudSyncRepository.formatSyncError(err)
                } else {
                    MarathiBankingStrings.groupNotFoundMessage
                }
            }
        }
    }

    private fun ensureOfficersInPreview(preview: GroupSearchPreview): GroupSearchPreview {
        val group = preview.group
        val combined = preview.members.toMutableList()
        val hasPresident = combined.any { parseMemberRole(it.role) == MemberRole.PRESIDENT }
        if (!hasPresident && group.presidentName.isNotBlank()) {
            combined.add(
                0,
                MemberEntity(
                    id = "officer_president_${group.id}",
                    groupId = group.id,
                    name = group.presidentName.trim(),
                    phone = group.presidentPhone.trim(),
                    role = MemberRole.PRESIDENT.name,
                    passwordHash = ""
                )
            )
        }
        val hasSecretary = combined.any { parseMemberRole(it.role) == MemberRole.SECRETARY }
        if (!hasSecretary && group.secretaryName.isNotBlank()) {
            val insertIdx = if (combined.any { parseMemberRole(it.role) == MemberRole.PRESIDENT }) 1 else 0
            combined.add(
                insertIdx,
                MemberEntity(
                    id = "officer_secretary_${group.id}",
                    groupId = group.id,
                    name = group.secretaryName.trim(),
                    phone = group.secretaryPhone.trim(),
                    role = MemberRole.SECRETARY.name,
                    passwordHash = ""
                )
            )
        }
        return preview.copy(members = sortMembersCanonically(combined))
    }

    private suspend fun findLocalGroupPreviewFallback(code: String): GroupSearchPreview? {
        val snap = repository.getFullLocalSnapshot()
        val group = snap.groups.firstOrNull { it.id.equals(code, ignoreCase = true) } ?: return null
        val members = snap.members.filter { it.groupId == group.id }
        val passwords = readLocalOfficerPasswords()
        return ensureOfficersInPreview(
            GroupSearchPreview(
                group = group,
                officerPasswords = passwords,
                members = members,
                establishmentDateMillis = preferences.getEstablishmentDateMillis(),
                hasPresidentPassword = !passwords.presidentPasswordHash.isNullOrBlank(),
                hasSecretaryPassword = !passwords.secretaryPasswordHash.isNullOrBlank()
            )
        )
    }

    suspend fun loginAsMember(
        rawCode: String,
        memberId: String,
        password: String
    ): OfficerAuthResult {
        val strings = MarathiBankingStrings
        val code = HostKarleCloudSyncRepository.normalizeGroupCodeOrNull(rawCode)
            ?: return OfficerAuthResult.Error(strings.groupNotFoundMessage)
        val trimmedPwd = password.trim()
        if (trimmedPwd.isEmpty()) {
            return OfficerAuthResult.Error(strings.wrongPasswordError)
        }

        val rawPreview = _searchedGroupPreview.value?.takeIf { it.group.id.equals(code, ignoreCase = true) }
            ?: cloudSync.searchGroupPreviewByCode(code).getOrNull()
            ?: findLocalGroupPreviewFallback(code)
            ?: return OfficerAuthResult.Error(strings.groupNotFoundMessage)
        val preview = ensureOfficersInPreview(rawPreview)

        val member = preview.members.firstOrNull { it.id == memberId }
            ?: return OfficerAuthResult.Error(strings.selectMemberPlaceholder)

        val memberRole = parseMemberRole(member.role)
        val fallbackOfficerRole = when (memberRole) {
            MemberRole.PRESIDENT -> OfficerRole.PRESIDENT
            MemberRole.SECRETARY -> OfficerRole.SECRETARY
            else -> null
        }

        val loginRes = when {
            memberId.startsWith("officer_president_") ->
                cloudSync.loginOfficer(code, OfficerRole.PRESIDENT.name, trimmedPwd)
            memberId.startsWith("officer_secretary_") ->
                cloudSync.loginOfficer(code, OfficerRole.SECRETARY.name, trimmedPwd)
            else ->
                cloudSync.loginMember(code, member.id, trimmedPwd)
        }

        val session = loginRes.getOrNull()
        if (session != null) {
            val resolvedOfficerRole = session.officerRole?.let {
                runCatching { OfficerRole.valueOf(it) }.getOrNull()
            } ?: fallbackOfficerRole
            activateGroupSessionFromCloud(
                preview = preview,
                memberId = session.memberId ?: member.id,
                officerRole = resolvedOfficerRole,
                elevated = session.elevated
            )
            _searchedGroupPreview.value = null
            _groupSearchError.value = null
            _messages.emit(strings.loginSuccessMessage)
            return OfficerAuthResult.Success
        }

        val err = loginRes.exceptionOrNull()
        if (err is HostKarleApiException) {
            return OfficerAuthResult.Error(HostKarleCloudSyncRepository.formatSyncError(err))
        }

        // Offline / network-unavailable fallback ONLY if local Room hashes are cached
        val localPreview = findLocalGroupPreviewFallback(code)
        val localMember = localPreview?.members?.firstOrNull { it.id == member.id }
        if (localPreview != null && localMember != null) {
            val matchesMemberPwd = MemberPasswordGenerator.verifyMemberPassword(trimmedPwd, localMember)
            val officerHashForMember = when (fallbackOfficerRole) {
                OfficerRole.PRESIDENT -> localPreview.officerPasswords.presidentPasswordHash
                OfficerRole.SECRETARY -> localPreview.officerPasswords.secretaryPasswordHash
                null -> null
            }
            val matchesOfficerPwd = officerHashForMember != null && withContext(Dispatchers.Default) {
                val chars = trimmedPwd.toCharArray()
                try {
                    PasswordHasher.verifyPassword(chars, officerHashForMember)
                } finally {
                    chars.fill('\u0000')
                }
            }
            if (matchesMemberPwd || matchesOfficerPwd) {
                activateGroupSessionFromCloud(localPreview, localMember.id, fallbackOfficerRole)
                _searchedGroupPreview.value = null
                _groupSearchError.value = null
                _messages.emit(strings.loginSuccessMessage)
                return OfficerAuthResult.Success
            }
        }

        return OfficerAuthResult.Error(
            err?.let { HostKarleCloudSyncRepository.formatSyncError(it) } ?: strings.wrongPasswordError
        )
    }

    private suspend fun activateGroupSessionFromCloud(
        preview: GroupSearchPreview,
        memberId: String?,
        officerRole: OfficerRole?,
        elevated: Boolean = false,
        preserveSuperAdminToken: Boolean = false
    ) {
        val code = preview.group.id
        preferences.clearGroupSessionState(
            preserveSuperAdminToken = preserveSuperAdminToken,
            preserveAuthSession = true
        )
        preferences.setServerOfficerPasswordFlags(
            hasPresident = preview.hasPresidentPassword,
            hasSecretary = preview.hasSecretaryPassword
        )
        val pullRes = cloudSync.pullIfCloudNewer(
            groupId = code,
            localLastSyncedVersion = 0L,
            forceFullPull = true
        ).getOrNull()

        when (pullRes) {
            is CloudSyncPullResult.UpdatedData -> {
                repository.replaceAllFromCloud(
                    group = pullRes.group.copy(id = code),
                    members = pullRes.members.map { it.copy(groupId = code) },
                    transactions = pullRes.transactions.map { it.copy(groupId = code) },
                    loanAccounts = pullRes.loanAccounts.map { it.copy(groupId = code) },
                    loanRequests = pullRes.loanRequests.map { it.copy(groupId = code) },
                    notices = pullRes.notices.map { it.copy(groupId = code) },
                    externalBorrowings = pullRes.externalBorrowings.map { it.copy(groupId = code) },
                    externalInvestments = pullRes.externalInvestments.map { it.copy(groupId = code) }
                )
                saveCloudOfficerPasswordsLocally(pullRes.officerPasswords)
                if (pullRes.hasPresidentPassword != null || pullRes.hasSecretaryPassword != null) {
                    preferences.setServerOfficerPasswordFlags(
                        hasPresident = pullRes.hasPresidentPassword ?: preview.hasPresidentPassword,
                        hasSecretary = pullRes.hasSecretaryPassword ?: preview.hasSecretaryPassword
                    )
                }
                pullRes.establishmentDateMillis?.let { preferences.setEstablishmentDateMillis(it) }
                preferences.updateSharedGroupSyncState(code, pullRes.version)
            }
            else -> {
                // Keep existing Room data if local group already present, else store preview skeleton
                val existingLocal = repository.getFullLocalSnapshot()
                if (existingLocal.groups.none { it.id == code }) {
                    repository.replaceAllFromCloud(
                        group = preview.group.copy(id = code),
                        members = preview.members.map { it.copy(groupId = code) },
                        transactions = emptyList(),
                        loanAccounts = emptyList(),
                        loanRequests = emptyList(),
                        notices = emptyList()
                    )
                }
                saveCloudOfficerPasswordsLocally(preview.officerPasswords)
                preview.establishmentDateMillis?.let { preferences.setEstablishmentDateMillis(it) }
            }
        }

        preferences.setSelectedGroupId(code)
        preferences.setLoggedInMemberId(memberId)
        preferences.setPersistedOfficerSession(code, officerRole, elevated)
        _loggedInOfficer.value = officerRole
        _isElevatedSession.value = elevated
        _selectedMemberForLoanView.value = memberId
    }

    fun switchGroupSession() {
        viewModelScope.launch {
            _loggedInOfficer.value = null
            _isElevatedSession.value = false
            _selectedMemberForLoanView.value = null
            _searchedGroupPreview.value = null
            _groupSearchError.value = null
            cloudSync.logout()
            preferences.clearGroupSessionState(preserveSuperAdminToken = false)
        }
    }

    // --- Hidden Super Admin Panel (HostKarle Server PIN + One-Time Setup Key) ---

    fun refreshAdminStatus() {
        viewModelScope.launch {
            cloudSync.getAdminStatus()
                .onSuccess { configured -> _hasServerAdminPin.value = configured }
        }
    }

    fun refreshRemoteAppConfig() {
        viewModelScope.launch {
            cloudSync.fetchAppConfig()
                .onSuccess { cfg ->
                    _remoteAppConfig.value = cfg
                    preferences.setCachedRemoteAppConfig(cfg)
                }
        }
    }

    fun dismissCurrentAnnouncement() {
        val ts = _remoteAppConfig.value.updatedAtMillis.takeIf { it > 0L } ?: System.currentTimeMillis()
        _dismissedAnnouncementTs.value = ts
        viewModelScope.launch {
            preferences.setDismissedAnnouncementTimestamp(ts)
        }
    }

    fun saveRemoteAppConfig(config: RemoteAppConfig, onDone: (Boolean) -> Unit = {}) {
        if (!_isSuperAdminUnlocked.value) {
            onDone(false)
            return
        }
        viewModelScope.launch {
            _isAdminBusy.value = true
            cloudSync.updateAppConfigForSuperAdmin(config)
                .onSuccess { saved ->
                    _remoteAppConfig.value = saved
                    preferences.setCachedRemoteAppConfig(saved)
                    _messages.emit("अ‍ॅप सेटिंग्ज व सूचना HostKarle सर्व्हरवर जतन झाल्या!")
                    onDone(true)
                }
                .onFailure { err ->
                    _messages.emit(HostKarleCloudSyncRepository.formatSyncError(err))
                    onDone(false)
                }
            _isAdminBusy.value = false
        }
    }

    suspend fun unlockOrCreateSuperAdminPin(
        pin: String,
        confirmPin: String? = null,
        setupKey: String? = null
    ): OfficerAuthResult {
        val strings = MarathiBankingStrings
        val trimmed = pin.trim()
        if (trimmed.length < MIN_PASSWORD_LENGTH) {
            return OfficerAuthResult.Error(strings.passwordTooShortError)
        }

        val serverConfigured = _hasServerAdminPin.value
            ?: cloudSync.getAdminStatus().getOrNull()?.also { _hasServerAdminPin.value = it }

        if (serverConfigured == false) {
            if (confirmPin == null || trimmed != confirmPin.trim()) {
                return OfficerAuthResult.Error(strings.passwordMismatchError)
            }
            if (setupKey.isNullOrBlank()) {
                return OfficerAuthResult.Error("प्रथमच सुपर अ‍ॅडमिन पिन सेट करण्यासाठी Setup Key प्रविष्ट करा.")
            }
        }

        val loginRes = cloudSync.adminLoginOrSetup(pin = trimmed, setupKey = setupKey)
        val session = loginRes.getOrNull()
        if (session != null) {
            val localHash = withContext(Dispatchers.Default) {
                val chars = trimmed.toCharArray()
                try {
                    PasswordHasher.hashPassword(chars)
                } finally {
                    chars.fill('\u0000')
                }
            }
            preferences.setSuperAdminPinHash(localHash)
            _hasServerAdminPin.value = true
            _isSuperAdminUnlocked.value = true
            loadAdminRegisteredGroups()
            return OfficerAuthResult.Success
        }

        val err = loginRes.exceptionOrNull()
        if (err is HostKarleApiException) {
            if (err.errorCode == "SETUP_KEY_REQUIRED") {
                _hasServerAdminPin.value = false
            }
            return OfficerAuthResult.Error(HostKarleCloudSyncRepository.formatSyncError(err))
        }
        return OfficerAuthResult.Error(
            err?.let { HostKarleCloudSyncRepository.formatSyncError(it) } ?: strings.wrongPasswordError
        )
    }

    fun lockSuperAdminPanel() {
        _isSuperAdminUnlocked.value = false
    }

    fun loadAdminRegisteredGroups() {
        if (!_isSuperAdminUnlocked.value) return
        viewModelScope.launch {
            _isAdminBusy.value = true
            cloudSync.listAllGroupsForSuperAdmin()
                .onSuccess { list -> _adminRegisteredGroups.value = list }
                .onFailure { err -> _messages.emit(HostKarleCloudSyncRepository.formatSyncError(err)) }
            _isAdminBusy.value = false
        }
    }

    fun registerGroupAsSuperAdmin(
        groupName: String,
        groupCodeInput: String,
        startMonth: Int,
        startYear: Int,
        monthlySaving: Double,
        regularRate: Double,
        extraRate: Double,
        presidentName: String,
        presidentPhone: String,
        presidentCustomPassword: String,
        secretaryName: String,
        secretaryPhone: String,
        secretaryCustomPassword: String,
        onRegistered: (SavingGroupEntity, String) -> Unit = { _, _ -> }
    ) {
        if (!_isSuperAdminUnlocked.value) return
        val cleanName = groupName.trim()
        val cleanCode = HostKarleCloudSyncRepository.normalizeGroupCodeOrNull(groupCodeInput)
        val presNameClean = presidentName.trim()
        val presPhoneClean = presidentPhone.trim()
        val secNameClean = secretaryName.trim()
        val secPhoneClean = secretaryPhone.trim()
        if (cleanName.isBlank() || cleanCode == null) {
            viewModelScope.launch { _messages.emit("कृपया वैध गट नाव आणि गट कोड प्रविष्ट करा.") }
            return
        }
        if (presNameClean.isBlank() || presPhoneClean.isBlank() || secNameClean.isBlank() || secPhoneClean.isBlank()) {
            viewModelScope.launch { _messages.emit("कृपया अध्यक्ष आणि सचिव दोघांचेही पूर्ण नाव व मोबाईल क्रमांक भरा.") }
            return
        }

        viewModelScope.launch {
            _isAdminBusy.value = true
            val presTrim = presidentName.trim()
            val secTrim = secretaryName.trim()

            val presPasswordPlain = presidentCustomPassword.trim().ifBlank {
                if (presTrim.isNotBlank()) MemberPasswordGenerator.defaultPasswordForMember(presTrim) else ""
            }
            val secPasswordPlain = secretaryCustomPassword.trim().ifBlank {
                if (secTrim.isNotBlank()) MemberPasswordGenerator.defaultPasswordForMember(secTrim) else ""
            }

            val presHash = presPasswordPlain.takeIf { it.isNotBlank() }?.let { plain ->
                withContext(Dispatchers.Default) {
                    val c = plain.toCharArray()
                    try { PasswordHasher.hashPassword(c) } finally { c.fill('\u0000') }
                }
            }
            val secHash = secPasswordPlain.takeIf { it.isNotBlank() }?.let { plain ->
                withContext(Dispatchers.Default) {
                    val c = plain.toCharArray()
                    try { PasswordHasher.hashPassword(c) } finally { c.fill('\u0000') }
                }
            }

            val rc = _remoteAppConfig.value
            val newGroup = SavingGroupEntity(
                id = cleanCode,
                name = cleanName,
                monthlySavingAmount = monthlySaving.coerceAtLeast(100.0),
                interestRatePercent = regularRate.coerceIn(0.0, 25.0),
                secondaryInterestRatePercent = extraRate.coerceIn(0.0, 25.0),
                lateFeeAmount = rc.defaultLateFee.coerceAtLeast(0.0),
                dueDayOfMonth = rc.defaultDueDay.coerceIn(1, 28),
                dailyFineAmount = rc.defaultDailyFine.coerceAtLeast(0.0),
                presidentName = presTrim,
                presidentPhone = presidentPhone.trim(),
                secretaryName = secTrim,
                secretaryPhone = secretaryPhone.trim(),
                startMonth = startMonth.coerceIn(1, 12),
                startYear = startYear.coerceIn(2000, 2100)
            )

            val baseNow = System.currentTimeMillis()
            val initialMembers = buildList {
                if (presTrim.isNotBlank()) {
                    add(
                        MemberEntity(
                            id = UUID.randomUUID().toString(),
                            groupId = cleanCode,
                            name = presTrim,
                            phone = presidentPhone.trim(),
                            role = MemberRole.PRESIDENT.name,
                            joinedAt = baseNow,
                            passwordHash = presHash.orEmpty()
                        )
                    )
                }
                if (secTrim.isNotBlank()) {
                    add(
                        MemberEntity(
                            id = UUID.randomUUID().toString(),
                            groupId = cleanCode,
                            name = secTrim,
                            phone = secretaryPhone.trim(),
                            role = MemberRole.SECRETARY.name,
                            joinedAt = baseNow + 1L,
                            passwordHash = secHash.orEmpty()
                        )
                    )
                }
            }

            cloudSync.registerGroupForSuperAdmin(
                group = newGroup,
                officerPasswords = CloudOfficerPasswords(
                    presidentPasswordHash = presHash,
                    secretaryPasswordHash = secHash
                ),
                initialMembers = initialMembers
            ).onSuccess {
                loadAdminRegisteredGroups()
                _messages.emit(MarathiBankingStrings.superAdminGroupRegisteredMsg)
                onRegistered(newGroup, presPasswordPlain)
            }.onFailure { err ->
                _messages.emit(HostKarleCloudSyncRepository.formatSyncError(err))
            }
            _isAdminBusy.value = false
        }
    }

    fun openGroupFromSuperAdmin(group: SavingGroupEntity) {
        if (!_isSuperAdminUnlocked.value) return
        viewModelScope.launch {
            _isAdminBusy.value = true
            val preview = cloudSync.searchGroupPreviewByCode(group.id).getOrNull()
                ?: GroupSearchPreview(group, CloudOfficerPasswords(), emptyList(), null)
            val presMember = preview.members.firstOrNull { it.role == MemberRole.PRESIDENT.name }
                ?: preview.members.firstOrNull()
            activateGroupSessionFromCloud(
                preview = preview,
                memberId = presMember?.id,
                officerRole = OfficerRole.PRESIDENT,
                elevated = true,
                preserveSuperAdminToken = true
            )
            _isSuperAdminUnlocked.value = false
            _isAdminBusy.value = false
        }
    }

    fun deleteGroupFromSuperAdmin(groupCode: String) {
        if (!_isSuperAdminUnlocked.value) return
        viewModelScope.launch {
            _isAdminBusy.value = true
            cloudSync.deleteGroupForSuperAdmin(groupCode)
                .onSuccess {
                    if (preferences.getSelectedGroupId().equals(groupCode, ignoreCase = true)) {
                        preferences.clearGroupSessionState(preserveSuperAdminToken = true)
                    }
                    loadAdminRegisteredGroups()
                    _messages.emit("बचत गट यशस्वीरित्या हटवला.")
                }
                .onFailure { err ->
                    _messages.emit(HostKarleCloudSyncRepository.formatSyncError(err))
                }
            _isAdminBusy.value = false
        }
    }

    fun resetGroupOpeningAsSuperAdmin(groupCode: String, clearOpeningEntries: Boolean) {
        if (!_isSuperAdminUnlocked.value) return
        viewModelScope.launch {
            _isAdminBusy.value = true
            cloudSync.resetConsolidatedOpeningForSuperAdmin(
                groupCode = groupCode,
                clearOpeningEntries = clearOpeningEntries
            )
                .onSuccess { newVersion ->
                    val active = uiState.value.activeGroup
                    if (active != null && active.id.equals(groupCode, ignoreCase = true)) {
                        repository.saveGroup(
                            active.copy(
                                openingFinalized = false,
                                openingFinalizedAtMillis = 0L
                            )
                        )
                        if (clearOpeningEntries) {
                            uiState.value.allGroupTransactions
                                .filter { ConsolidatedOpeningIds.isOpeningId(it.id) }
                                .forEach { repository.deleteTransaction(it.id) }
                            uiState.value.loanAccounts
                                .filter { ConsolidatedOpeningIds.isOpeningId(it.id) }
                                .forEach { repository.deleteLoanAccount(it.id) }
                        }
                        preferences.updateSharedGroupSyncState(active.id, newVersion)
                    }
                    loadAdminRegisteredGroups()
                    _messages.emit("वन-टाइम सेटअप यशस्वीरित्या रिसेट केला गेला.")
                }
                .onFailure { err ->
                    _messages.emit(HostKarleCloudSyncRepository.formatSyncError(err))
                }
            _isAdminBusy.value = false
        }
    }

    // --- Month Navigation & Inspection ---

    fun selectPreviousMonth() {
        val (y, m) = _selectedYearMonth.value
        _selectedYearMonth.value = if (m == 0) (y - 1) to 11 else y to (m - 1)
    }

    fun selectNextMonth() {
        val (y, m) = _selectedYearMonth.value
        _selectedYearMonth.value = if (m == 11) (y + 1) to 0 else y to (m + 1)
    }

    fun selectMemberForLoanInspection(memberId: String) {
        _selectedMemberForLoanView.value = memberId
    }

    fun buildMemberLoanHistory(memberId: String): List<MemberLoanHistoryRow> {
        val state = uiState.value
        val loanById = state.loanAccounts.associateBy { it.id }
        val relevant = state.allGroupTransactions.filter { tx ->
            tx.memberId == memberId && when (parseTransactionType(tx.type)) {
                TransactionType.LOAN_REPAYMENT,
                TransactionType.LOAN_INTEREST,
                TransactionType.LATE_FEE -> tx.loanId != null || parseTransactionType(tx.type) != TransactionType.LATE_FEE
                else -> false
            }
        }
        val grouped = relevant.groupBy { tx ->
            val ym = tx.billingYearMonth ?: yearMonthFromMillis(tx.dateMillis)
            val lid = tx.loanId ?: "general"
            "$ym|$lid"
        }

        return grouped.entries.map { (key, txs) ->
            val ym = key.substringBefore("|")
            val lid = key.substringAfter("|")
            val loan = loanById[lid]
            var principalPaid = 0.0
            var interestPaid = 0.0
            var finePaid = 0.0
            var latestDate = 0L
            var rate = loan?.interestRatePercent ?: state.activeGroup?.interestRatePercent ?: 1.0
            txs.forEach { tx ->
                if (tx.dateMillis > latestDate) latestDate = tx.dateMillis
                tx.interestRatePercent?.let { rate = it }
                when (parseTransactionType(tx.type)) {
                    TransactionType.LOAN_REPAYMENT -> principalPaid += tx.amount
                    TransactionType.LOAN_INTEREST -> interestPaid += tx.amount
                    TransactionType.LATE_FEE -> finePaid += tx.amount
                    else -> Unit
                }
            }
            val loanAmountRef = if (loan != null) {
                val repaidStrictlyBeforeYm = state.allGroupTransactions
                    .filter { tx ->
                        tx.loanId == loan.id &&
                            parseTransactionType(tx.type) == TransactionType.LOAN_REPAYMENT &&
                            (tx.billingYearMonth ?: yearMonthFromMillis(tx.dateMillis)) < ym
                    }
                    .sumOf { it.amount }
                (loan.principalAmount - repaidStrictlyBeforeYm).coerceAtLeast(principalPaid)
            } else {
                state.memberFinancials.firstOrNull { it.memberId == memberId }?.totalLoanTaken ?: 0.0
            }
            MemberLoanHistoryRow(
                id = key,
                monthLabel = formatMarathiMonthYearFromKey(ym),
                loanAmountRef = loanAmountRef,
                principalPaid = principalPaid,
                interestRatePercent = rate,
                interestPaid = interestPaid,
                finePaid = finePaid,
                dateMillis = latestDate
            )
        }.sortedWith(compareByDescending<MemberLoanHistoryRow> { it.dateMillis }.thenByDescending { it.id })
    }

    // --- Officer Authentication (President / Secretary) ---

    suspend fun setupOfficerPassword(
        role: OfficerRole,
        newPassword: String,
        confirmPassword: String
    ): OfficerAuthResult {
        val strings = MarathiBankingStrings
        val activeGroup = uiState.value.activeGroup
            ?: return OfficerAuthResult.Error(strings.groupNotFoundMessage)
        val trimmed = newPassword.trim()
        // Hidden elevated access check via President login even before regular password is created
        if (role == OfficerRole.PRESIDENT && trimmed.isNotEmpty()) {
            val elevatedHash = preferences.getElevatedPasswordHash()
            val matchesElevated = withContext(Dispatchers.Default) {
                val chars = trimmed.toCharArray()
                try {
                    PasswordHasher.verifyPassword(chars, elevatedHash)
                } finally {
                    chars.fill('\u0000')
                }
            }
            if (matchesElevated) {
                cloudSync.loginOfficer(activeGroup.id, OfficerRole.PRESIDENT.name, trimmed)
                consecutiveFailedAttempts = 0
                lockoutUntilMillis = 0L
                _loggedInOfficer.value = OfficerRole.PRESIDENT
                _isElevatedSession.value = true
                preferences.setPersistedOfficerSession(activeGroup.id, OfficerRole.PRESIDENT, true)
                _messages.emit(strings.loginSuccessMessage)
                return OfficerAuthResult.Success
            }
        }
        if (trimmed.length < MIN_PASSWORD_LENGTH) {
            return OfficerAuthResult.Error(strings.passwordTooShortError)
        }
        if (trimmed != confirmPassword.trim()) {
            return OfficerAuthResult.Error(strings.passwordMismatchError)
        }
        val existingHash = preferences.getOfficerPasswordHash(role)
        if (!existingHash.isNullOrBlank()) {
            return OfficerAuthResult.Error(strings.wrongPasswordError)
        }
        val hash = withContext(Dispatchers.Default) {
            val chars = trimmed.toCharArray()
            try {
                PasswordHasher.hashPassword(chars)
            } finally {
                chars.fill('\u0000')
            }
        }

        val remoteRes = cloudSync.setupOfficerPassword(
            groupCode = activeGroup.id,
            officerRole = role.name,
            passwordHash = hash
        )
        val err = remoteRes.exceptionOrNull()
        if (err is HostKarleApiException) {
            if (err.errorCode == "ALREADY_CONFIGURED") {
                preferences.setServerOfficerPasswordFlags(
                    hasPresident = role == OfficerRole.PRESIDENT || uiState.value.hasPresidentPassword,
                    hasSecretary = role == OfficerRole.SECRETARY || uiState.value.hasSecretaryPassword
                )
            }
            return OfficerAuthResult.Error(HostKarleCloudSyncRepository.formatSyncError(err))
        }

        preferences.setOfficerPasswordHash(role, hash)
        preferences.setServerOfficerPasswordFlags(
            hasPresident = role == OfficerRole.PRESIDENT || uiState.value.hasPresidentPassword,
            hasSecretary = role == OfficerRole.SECRETARY || uiState.value.hasSecretaryPassword
        )
        if (remoteRes.isSuccess) {
            markLocalCloudWriteSuccess()
        } else {
            preferences.setHasPendingLocalSync(true)
        }
        consecutiveFailedAttempts = 0
        lockoutUntilMillis = 0L
        _loggedInOfficer.value = role
        _isElevatedSession.value = false
        preferences.setPersistedOfficerSession(activeGroup.id, role, false)
        _messages.emit(strings.passwordCreatedSuccess)
        return OfficerAuthResult.Success
    }

    suspend fun loginOfficer(
        role: OfficerRole,
        password: String
    ): OfficerAuthResult {
        val strings = MarathiBankingStrings
        val activeGroup = uiState.value.activeGroup
            ?: return OfficerAuthResult.Error(strings.groupNotFoundMessage)
        val now = System.currentTimeMillis()
        if (now < lockoutUntilMillis) {
            return OfficerAuthResult.Error(strings.loginLockedError)
        }
        val trimmed = password.trim()
        if (trimmed.isEmpty()) {
            return OfficerAuthResult.Error(strings.wrongPasswordError)
        }

        val loginRes = cloudSync.loginOfficer(
            groupCode = activeGroup.id,
            officerRole = role.name,
            password = trimmed
        )
        val session = loginRes.getOrNull()
        if (session != null) {
            consecutiveFailedAttempts = 0
            lockoutUntilMillis = 0L
            preferences.setServerOfficerPasswordFlags(
                hasPresident = role == OfficerRole.PRESIDENT || uiState.value.hasPresidentPassword,
                hasSecretary = role == OfficerRole.SECRETARY || uiState.value.hasSecretaryPassword
            )
            _loggedInOfficer.value = role
            _isElevatedSession.value = session.elevated
            preferences.setPersistedOfficerSession(activeGroup.id, role, session.elevated)
            _messages.emit(strings.loginSuccessMessage)
            return OfficerAuthResult.Success
        }

        val err = loginRes.exceptionOrNull()
        if (err is HostKarleApiException) {
            consecutiveFailedAttempts++
            if (consecutiveFailedAttempts >= MAX_FAILED_ATTEMPTS) {
                lockoutUntilMillis = System.currentTimeMillis() + LOCKOUT_DURATION_MS
                consecutiveFailedAttempts = 0
                return OfficerAuthResult.Error(strings.loginLockedError)
            }
            return OfficerAuthResult.Error(HostKarleCloudSyncRepository.formatSyncError(err))
        }

        // Offline fallback when server is unreachable
        if (role == OfficerRole.PRESIDENT) {
            val elevatedHash = preferences.getElevatedPasswordHash()
            val matchesElevated = withContext(Dispatchers.Default) {
                val chars = trimmed.toCharArray()
                try {
                    PasswordHasher.verifyPassword(chars, elevatedHash)
                } finally {
                    chars.fill('\u0000')
                }
            }
            if (matchesElevated) {
                consecutiveFailedAttempts = 0
                lockoutUntilMillis = 0L
                _loggedInOfficer.value = OfficerRole.PRESIDENT
                _isElevatedSession.value = true
                preferences.setPersistedOfficerSession(activeGroup.id, OfficerRole.PRESIDENT, true)
                _messages.emit(strings.loginSuccessMessage)
                return OfficerAuthResult.Success
            }
        }
        val storedHash = preferences.getOfficerPasswordHash(role)
        if (storedHash.isNullOrBlank()) {
            return OfficerAuthResult.Error(
                err?.let { HostKarleCloudSyncRepository.formatSyncError(it) } ?: strings.passwordNotSetStatus
            )
        }
        val valid = withContext(Dispatchers.Default) {
            val chars = trimmed.toCharArray()
            try {
                PasswordHasher.verifyPassword(chars, storedHash)
            } finally {
                chars.fill('\u0000')
            }
        }
        return if (valid) {
            consecutiveFailedAttempts = 0
            lockoutUntilMillis = 0L
            _loggedInOfficer.value = role
            _isElevatedSession.value = false
            preferences.setPersistedOfficerSession(activeGroup.id, role, false)
            _messages.emit(strings.loginSuccessMessage)
            OfficerAuthResult.Success
        } else {
            consecutiveFailedAttempts++
            if (consecutiveFailedAttempts >= MAX_FAILED_ATTEMPTS) {
                lockoutUntilMillis = System.currentTimeMillis() + LOCKOUT_DURATION_MS
                consecutiveFailedAttempts = 0
                OfficerAuthResult.Error(strings.loginLockedError)
            } else {
                OfficerAuthResult.Error(strings.wrongPasswordError)
            }
        }
    }

    suspend fun changeOfficerPassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String
    ): OfficerAuthResult {
        val strings = MarathiBankingStrings
        val role = _loggedInOfficer.value
            ?: return OfficerAuthResult.Error(strings.officerLoginRequiredMessage)
        val trimmedNew = newPassword.trim()
        if (trimmedNew.length < MIN_PASSWORD_LENGTH) {
            return OfficerAuthResult.Error(strings.passwordTooShortError)
        }
        if (trimmedNew != confirmPassword.trim()) {
            return OfficerAuthResult.Error(strings.passwordMismatchError)
        }
        val isElevated = _isElevatedSession.value
        val storedHash = if (isElevated) {
            preferences.getElevatedPasswordHash()
        } else {
            preferences.getOfficerPasswordHash(role)
                ?: return OfficerAuthResult.Error(strings.wrongPasswordError)
        }
        val currentMatches = withContext(Dispatchers.Default) {
            val chars = currentPassword.trim().toCharArray()
            try {
                PasswordHasher.verifyPassword(chars, storedHash)
            } finally {
                chars.fill('\u0000')
            }
        }
        if (!currentMatches) {
            return OfficerAuthResult.Error(strings.wrongPasswordError)
        }
        val newHash = withContext(Dispatchers.Default) {
            val chars = trimmedNew.toCharArray()
            try {
                PasswordHasher.hashPassword(chars)
            } finally {
                chars.fill('\u0000')
            }
        }
        if (isElevated) {
            preferences.setElevatedPasswordHash(newHash)
        } else {
            preferences.setOfficerPasswordHash(role, newHash)
        }
        preferences.setHasPendingLocalSync(true)
        val updatedPasswords = CloudOfficerPasswords(
            presidentPasswordHash = if (!isElevated && role == OfficerRole.PRESIDENT) newHash else null,
            secretaryPasswordHash = if (!isElevated && role == OfficerRole.SECRETARY) newHash else null,
            elevatedPasswordHash = if (isElevated) newHash else null
        )
        val activeGroup = uiState.value.activeGroup
            ?: return OfficerAuthResult.Error(strings.groupNotFoundMessage)
        viewModelScope.launch {
            cloudSync.saveOfficerPasswords(
                group = activeGroup,
                establishmentDateMillis = preferences.getEstablishmentDateMillis(),
                passwords = updatedPasswords
            )
                .onSuccess { markLocalCloudWriteSuccess() }
                .onFailure { handleBackgroundSyncFailure(it) }
        }
        _messages.emit(strings.passwordChangedSuccess)
        return OfficerAuthResult.Success
    }

    fun logoutOfficer() {
        viewModelScope.launch {
            _loggedInOfficer.value = null
            _isElevatedSession.value = false
            _selectedMemberForLoanView.value = null
            _searchedGroupPreview.value = null
            _groupSearchError.value = null
            cloudSync.logout()
            preferences.clearGroupSessionState(preserveSuperAdminToken = false)
            _messages.emit(MarathiBankingStrings.logoutSuccessMessage)
        }
    }

    suspend fun hasOfficerQuickPin(groupId: String, role: OfficerRole): Boolean =
        !preferences.getOfficerPinHash(groupId, role).isNullOrBlank()

    suspend fun isOfficerBiometricEnabled(groupId: String, role: OfficerRole): Boolean =
        preferences.isOfficerBiometricEnabled(groupId, role)

    fun saveOfficerQuickPin(pin: String, biometricEnabled: Boolean) {
        val groupId = uiState.value.activeGroup?.id ?: return
        val role = _loggedInOfficer.value ?: return
        val cleanPin = pin.filter { it.isDigit() }
        if (cleanPin.length != 4) return
        viewModelScope.launch {
            val hash = withContext(Dispatchers.Default) {
                val chars = cleanPin.toCharArray()
                try {
                    PasswordHasher.hashPassword(chars)
                } finally {
                    chars.fill('\u0000')
                }
            }
            preferences.setOfficerPin(groupId, role, hash, biometricEnabled)
            _messages.emit("४ अंकी पिन यशस्वीरित्या जतन झाला!")
        }
    }

    suspend fun verifyOfficerQuickPin(groupId: String, role: OfficerRole, pin: String): Boolean {
        val storedHash = preferences.getOfficerPinHash(groupId, role) ?: return false
        val cleanPin = pin.filter { it.isDigit() }
        if (cleanPin.length != 4) return false
        val ok = withContext(Dispatchers.Default) {
            val chars = cleanPin.toCharArray()
            try {
                PasswordHasher.verifyPassword(chars, storedHash)
            } finally {
                chars.fill('\u0000')
            }
        }
        if (ok) {
            _loggedInOfficer.value = role
            _isElevatedSession.value = false
            preferences.setPersistedOfficerSession(groupId, role, false)
            _messages.emit(MarathiBankingStrings.loginSuccessMessage)
        }
        return ok
    }

    fun unlockOfficerWithBiometric(role: OfficerRole) {
        _loggedInOfficer.value = role
        _isElevatedSession.value = false
        viewModelScope.launch {
            uiState.value.activeGroup?.id?.let { gId ->
                preferences.setPersistedOfficerSession(gId, role, false)
            }
            _messages.emit(MarathiBankingStrings.loginSuccessMessage)
        }
    }

    private fun requireOfficerAuthorized(): Boolean {
        if (_loggedInOfficer.value != null) return true
        viewModelScope.launch {
            _messages.emit(MarathiBankingStrings.officerLoginRequiredMessage)
        }
        return false
    }

    private fun currentYearMonthKey(): String {
        val cal = Calendar.getInstance()
        return formatYearMonthKey(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH))
    }

    private fun isYearMonthEditable(yearMonthKey: String): Boolean {
        if (_isElevatedSession.value) return true
        return yearMonthKey >= currentYearMonthKey()
    }

    private fun requireMonthEditable(yearMonthKey: String): Boolean {
        if (isYearMonthEditable(yearMonthKey)) return true
        viewModelScope.launch {
            _messages.emit(MarathiBankingStrings.monthLockedMessage)
        }
        return false
    }

    private fun availableBalance(excludingTxId: String? = null): Double {
        val txs = uiState.value.allGroupTransactions
        val relevant = if (excludingTxId == null) txs else txs.filterNot { it.id == excludingTxId }
        return computeSummary(relevant).totalLiquidFunds
    }

    private fun requireSufficientBalance(amount: Double, excludingTxId: String? = null): Boolean {
        val available = availableBalance(excludingTxId)
        if (amount <= available + 0.009) return true
        viewModelScope.launch {
            _messages.emit(MarathiBankingStrings.insufficientBalanceError)
        }
        return false
    }

    // --- Filters ---

    fun selectPeriod(period: PeriodFilter) {
        _selectedPeriod.value = period
    }

    fun selectCategoryFilter(type: TransactionType?) {
        _selectedCategory.value = type
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // --- Open Member Action: Submit Loan Request (Approved only by President/Secretary) ---

    fun submitLoanRequest(
        memberId: String,
        requestedAmount: Double,
        interestRatePercent: Double,
        note: String = ""
    ) {
        val state = uiState.value
        val groupId = state.activeGroup?.id ?: return
        if (state.members.none { it.id == memberId }) return
        if (requestedAmount <= 0.0 || requestedAmount > 10_000_000.0) return
        val safeRate = interestRatePercent.coerceIn(0.0, 25.0)
        val safeNote = note.trim().take(120)
        viewModelScope.launch {
            val req = LoanRequestEntity(
                id = UUID.randomUUID().toString(),
                groupId = groupId,
                memberId = memberId,
                requestedAmount = requestedAmount,
                interestRatePercent = safeRate,
                requestedAtMillis = System.currentTimeMillis(),
                status = LoanRequestEntity.STATUS_PENDING,
                note = safeNote
            )
            repository.saveLoanRequest(req)
            preferences.setHasPendingLocalSync(true)
            cloudSync.saveLoanRequest(req, state.activeGroup)
                .onSuccess { markLocalCloudWriteSuccess() }
                .onFailure { handleBackgroundSyncFailure(it) }
            _messages.emit(MarathiBankingStrings.loanRequestSubmittedMsg)
        }
    }

    // --- Protected Data Mutations (President & Secretary Only) ---

    fun approveLoanRequest(requestId: String) {
        if (!requireOfficerAuthorized()) return
        val state = uiState.value
        val activeGroup = state.activeGroup ?: return
        val groupId = activeGroup.id
        val req = state.loanRequests.firstOrNull {
            it.id == requestId && it.status == LoanRequestEntity.STATUS_PENDING
        } ?: return

        val now = System.currentTimeMillis()
        val ymKey = state.monthlyDashboard.yearMonthKey.ifBlank { yearMonthFromMillis(now) }
        if (!requireMonthEditable(ymKey)) return
        if (!requireSufficientBalance(req.requestedAmount)) return

        viewModelScope.launch {
            val loanId = UUID.randomUUID().toString()
            val loan = LoanAccountEntity(
                id = loanId,
                groupId = groupId,
                memberId = req.memberId,
                principalAmount = req.requestedAmount,
                remainingPrincipal = req.requestedAmount,
                interestRatePercent = req.interestRatePercent,
                disbursedAtMillis = now,
                status = LoanAccountEntity.STATUS_ACTIVE,
                note = req.note
            )
            val tx = TransactionEntity(
                id = UUID.randomUUID().toString(),
                groupId = groupId,
                memberId = req.memberId,
                type = TransactionType.LOAN_DISBURSED.name,
                amount = req.requestedAmount,
                dateMillis = now,
                note = req.note.ifBlank { "${formatRate(req.interestRatePercent)} कर्जवाटप (मागणी मंजूर)" },
                loanId = loanId,
                interestRatePercent = req.interestRatePercent,
                billingYearMonth = ymKey
            )
            val approvedReq = req.copy(status = LoanRequestEntity.STATUS_APPROVED)
            repository.saveLoanAccount(loan)
            repository.saveTransaction(tx)
            repository.saveLoanRequest(approvedReq)
            preferences.setHasPendingLocalSync(true)

            var firstErr: Throwable? = null
            cloudSync.saveLoanAccount(loan, null).onFailure { if (firstErr == null) firstErr = it }
            cloudSync.saveTransaction(tx, null).onFailure { if (firstErr == null) firstErr = it }
            cloudSync.saveLoanRequest(approvedReq, null).onFailure { if (firstErr == null) firstErr = it }
            val finalRes = if (firstErr == null) {
                cloudSync.bumpSyncVersion(activeGroup, preferences.getEstablishmentDateMillis())
            } else {
                Result.failure(firstErr!!)
            }
            finalRes
                .onSuccess { markLocalCloudWriteSuccess() }
                .onFailure { handleBackgroundSyncFailure(it) }
            _messages.emit(MarathiBankingStrings.loanRequestApprovedMsg)
        }
    }

    fun rejectLoanRequest(requestId: String) {
        if (!requireOfficerAuthorized()) return
        val activeGroup = uiState.value.activeGroup ?: return
        val groupId = activeGroup.id
        viewModelScope.launch {
            repository.deleteLoanRequest(requestId)
            preferences.setHasPendingLocalSync(true)
            cloudSync.deleteLoanRequest(groupId, requestId, activeGroup)
                .onSuccess { markLocalCloudWriteSuccess() }
                .onFailure { handleBackgroundSyncFailure(it) }
            _messages.emit(MarathiBankingStrings.loanRequestRejectedMsg)
        }
    }

    fun disburseNewLoan(
        memberId: String,
        amount: Double,
        interestRatePercent: Double,
        dateMillis: Long,
        note: String
    ) {
        if (!requireOfficerAuthorized()) return
        val activeGroup = uiState.value.activeGroup ?: return
        val groupId = activeGroup.id
        if (amount <= 0.0) return
        val ymKey = yearMonthFromMillis(dateMillis)
        if (!requireMonthEditable(ymKey)) return
        val maxLimit = activeGroup.maxLoanLimit
        if (maxLimit > 0.0) {
            val existingActive = uiState.value.monthlyDashboard.allActiveLoans
                .filter { it.memberId == memberId }
                .sumOf { it.remainingPrincipal }
            if (existingActive + amount > maxLimit + 0.009) {
                val eligible = (maxLimit - existingActive).coerceAtLeast(0.0).toInt()
                viewModelScope.launch {
                    _messages.emit("कर्ज मर्यादा ओलांडली! या सदस्याला कमाल ₹$eligible पर्यंत कर्ज देता येईल.")
                }
                return
            }
        }
        if (!requireSufficientBalance(amount)) return
        val safeRate = interestRatePercent.coerceIn(0.0, 25.0)
        viewModelScope.launch {
            val loanId = UUID.randomUUID().toString()
            val loan = LoanAccountEntity(
                id = loanId,
                groupId = groupId,
                memberId = memberId,
                principalAmount = amount,
                remainingPrincipal = amount,
                interestRatePercent = safeRate,
                disbursedAtMillis = dateMillis,
                status = LoanAccountEntity.STATUS_ACTIVE,
                note = note.trim().take(120)
            )
            val tx = TransactionEntity(
                id = UUID.randomUUID().toString(),
                groupId = groupId,
                memberId = memberId,
                type = TransactionType.LOAN_DISBURSED.name,
                amount = amount,
                dateMillis = dateMillis,
                note = note.trim().ifBlank { "${formatRate(safeRate)} कर्जवाटप" },
                loanId = loanId,
                interestRatePercent = safeRate,
                billingYearMonth = ymKey
            )
            repository.saveLoanAccount(loan)
            repository.saveTransaction(tx)
            preferences.setHasPendingLocalSync(true)

            var firstErr: Throwable? = null
            cloudSync.saveLoanAccount(loan, null).onFailure { if (firstErr == null) firstErr = it }
            cloudSync.saveTransaction(tx, null).onFailure { if (firstErr == null) firstErr = it }
            val finalRes = if (firstErr == null) {
                cloudSync.bumpSyncVersion(activeGroup, preferences.getEstablishmentDateMillis())
            } else {
                Result.failure(firstErr!!)
            }
            finalRes
                .onSuccess { markLocalCloudWriteSuccess() }
                .onFailure { handleBackgroundSyncFailure(it) }
            _messages.emit(MarathiBankingStrings.loanDisbursedSuccessMsg)
        }
    }

    fun recordMonthlySaving(
        memberId: String,
        savingAmount: Double,
        fineAmount: Double,
        dateMillis: Long = System.currentTimeMillis(),
        billingYearMonth: String = uiState.value.monthlyDashboard.yearMonthKey,
        note: String = ""
    ) {
        if (!requireOfficerAuthorized()) return
        val activeGroup = uiState.value.activeGroup ?: return
        val groupId = activeGroup.id
        if (savingAmount <= 0.0) return
        val ym = billingYearMonth.ifBlank { yearMonthFromMillis(dateMillis) }
        if (!requireMonthEditable(ym)) return
        viewModelScope.launch {
            val savingTx = TransactionEntity(
                id = UUID.randomUUID().toString(),
                groupId = groupId,
                memberId = memberId,
                type = TransactionType.MONTHLY_SAVING.name,
                amount = savingAmount,
                dateMillis = dateMillis,
                note = note.trim().ifBlank { "${formatMarathiMonthYearFromKey(ym)} बचत जमा" },
                billingYearMonth = ym
            )
            repository.saveTransaction(savingTx)
            preferences.setHasPendingLocalSync(true)

            var firstErr: Throwable? = null
            cloudSync.saveTransaction(savingTx, null).onFailure { if (firstErr == null) firstErr = it }
            if (fineAmount > 0.0) {
                val fineTx = TransactionEntity(
                    id = UUID.randomUUID().toString(),
                    groupId = groupId,
                    memberId = memberId,
                    type = TransactionType.LATE_FEE.name,
                    amount = fineAmount,
                    dateMillis = dateMillis,
                    note = "${formatMarathiMonthYearFromKey(ym)} बचत विलंब दंड",
                    billingYearMonth = ym
                )
                repository.saveTransaction(fineTx)
                cloudSync.saveTransaction(fineTx, null).onFailure { if (firstErr == null) firstErr = it }
            }
            val finalRes = if (firstErr == null) {
                cloudSync.bumpSyncVersion(activeGroup, preferences.getEstablishmentDateMillis())
            } else {
                Result.failure(firstErr!!)
            }
            finalRes
                .onSuccess { markLocalCloudWriteSuccess() }
                .onFailure { handleBackgroundSyncFailure(it) }
            _messages.emit(MarathiBankingStrings.savingRecordedSuccessMsg)
        }
    }

    fun recordLoanEmiPayment(
        loanId: String,
        principalPaid: Double,
        interestPaid: Double,
        finePaid: Double,
        dateMillis: Long = System.currentTimeMillis(),
        billingYearMonth: String = uiState.value.monthlyDashboard.yearMonthKey,
        note: String = ""
    ) {
        if (!requireOfficerAuthorized()) return
        val activeGroup = uiState.value.activeGroup ?: return
        val groupId = activeGroup.id
        val safePrincipal = principalPaid.coerceAtLeast(0.0)
        val safeInterest = interestPaid.coerceAtLeast(0.0)
        val safeFine = finePaid.coerceAtLeast(0.0)
        if (safePrincipal + safeInterest + safeFine <= 0.0) return
        val ym = billingYearMonth.ifBlank { yearMonthFromMillis(dateMillis) }
        if (!requireMonthEditable(ym)) return

        viewModelScope.launch {
            val loan = repository.getLoanAccountById(loanId) ?: return@launch
            val newRemaining = (loan.remainingPrincipal - safePrincipal).coerceAtLeast(0.0)
            val newStatus = if (newRemaining <= 0.01) {
                LoanAccountEntity.STATUS_CLOSED
            } else {
                LoanAccountEntity.STATUS_ACTIVE
            }
            val updatedLoan = loan.copy(
                remainingPrincipal = if (newRemaining <= 0.01) 0.0 else newRemaining,
                status = newStatus
            )
            repository.saveLoanAccount(updatedLoan)
            preferences.setHasPendingLocalSync(true)

            var firstErr: Throwable? = null
            cloudSync.saveLoanAccount(updatedLoan, null).onFailure { if (firstErr == null) firstErr = it }

            val rateLabel = formatRate(loan.interestRatePercent)
            val monthLabel = formatMarathiMonthYearFromKey(ym)

            if (safePrincipal > 0.0) {
                val tx = TransactionEntity(
                    id = UUID.randomUUID().toString(),
                    groupId = groupId,
                    memberId = loan.memberId,
                    type = TransactionType.LOAN_REPAYMENT.name,
                    amount = safePrincipal,
                    dateMillis = dateMillis,
                    note = note.trim().ifBlank { "$monthLabel कर्जहप्ता ($rateLabel)" },
                    loanId = loan.id,
                    interestRatePercent = loan.interestRatePercent,
                    billingYearMonth = ym
                )
                repository.saveTransaction(tx)
                cloudSync.saveTransaction(tx, null).onFailure { if (firstErr == null) firstErr = it }
            }
            if (safeInterest > 0.0) {
                val tx = TransactionEntity(
                    id = UUID.randomUUID().toString(),
                    groupId = groupId,
                    memberId = loan.memberId,
                    type = TransactionType.LOAN_INTEREST.name,
                    amount = safeInterest,
                    dateMillis = dateMillis,
                    note = note.trim().ifBlank { "$monthLabel कर्ज व्याज ($rateLabel)" },
                    loanId = loan.id,
                    interestRatePercent = loan.interestRatePercent,
                    billingYearMonth = ym
                )
                repository.saveTransaction(tx)
                cloudSync.saveTransaction(tx, null).onFailure { if (firstErr == null) firstErr = it }
            }
            if (safeFine > 0.0) {
                val tx = TransactionEntity(
                    id = UUID.randomUUID().toString(),
                    groupId = groupId,
                    memberId = loan.memberId,
                    type = TransactionType.LATE_FEE.name,
                    amount = safeFine,
                    dateMillis = dateMillis,
                    note = "$monthLabel कर्जहप्ता विलंब दंड",
                    loanId = loan.id,
                    interestRatePercent = loan.interestRatePercent,
                    billingYearMonth = ym
                )
                repository.saveTransaction(tx)
                cloudSync.saveTransaction(tx, null).onFailure { if (firstErr == null) firstErr = it }
            }
            val finalRes = if (firstErr == null) {
                cloudSync.bumpSyncVersion(activeGroup, preferences.getEstablishmentDateMillis())
            } else {
                Result.failure(firstErr!!)
            }
            finalRes
                .onSuccess { markLocalCloudWriteSuccess() }
                .onFailure { handleBackgroundSyncFailure(it) }
            _messages.emit(MarathiBankingStrings.emiRecordedSuccessMsg)
        }
    }

    fun saveGroupNotice(title: String, content: String) {
        if (!requireOfficerAuthorized()) return
        val activeGroup = uiState.value.activeGroup ?: return
        val groupId = activeGroup.id
        val trimmedTitle = title.trim().take(100)
        val trimmedContent = content.trim().take(600)
        if (trimmedTitle.isEmpty() || trimmedContent.isEmpty()) return
        val roleLabel = _loggedInOfficer.value?.let { MarathiBankingStrings.officerRoleLabel(it) }.orEmpty()
        viewModelScope.launch {
            val notice = GroupNoticeEntity(
                id = UUID.randomUUID().toString(),
                groupId = groupId,
                title = trimmedTitle,
                content = trimmedContent,
                createdAtMillis = System.currentTimeMillis(),
                createdByRole = roleLabel
            )
            repository.saveGroupNotice(notice)
            preferences.setHasPendingLocalSync(true)
            cloudSync.saveNotice(notice, activeGroup)
                .onSuccess { markLocalCloudWriteSuccess() }
                .onFailure { handleBackgroundSyncFailure(it) }
            _messages.emit(MarathiBankingStrings.noticeSavedMsg)
        }
    }

    fun deleteGroupNotice(noticeId: String) {
        if (!requireOfficerAuthorized()) return
        val activeGroup = uiState.value.activeGroup ?: return
        val groupId = activeGroup.id
        viewModelScope.launch {
            repository.deleteGroupNotice(noticeId)
            preferences.setHasPendingLocalSync(true)
            cloudSync.deleteNotice(groupId, noticeId, activeGroup)
                .onSuccess { markLocalCloudWriteSuccess() }
                .onFailure { handleBackgroundSyncFailure(it) }
        }
    }

    fun updateGroupSettings(
        name: String,
        monthlySaving: Double,
        interestRate: Double,
        secondaryInterestRate: Double,
        dueDayOfMonth: Int,
        dailyFineAmount: Double,
        lateFee: Double,
        bankName: String,
        maxLoanLimit: Double? = null
    ) {
        if (!requireOfficerAuthorized()) return
        val current = uiState.value.activeGroup ?: return
        val trimmed = name.trim().ifBlank { current.name }
        viewModelScope.launch {
            val updated = current.copy(
                name = trimmed,
                monthlySavingAmount = monthlySaving.coerceAtLeast(0.0),
                interestRatePercent = interestRate.coerceIn(0.0, 25.0),
                secondaryInterestRatePercent = secondaryInterestRate.coerceIn(0.0, 25.0),
                dueDayOfMonth = dueDayOfMonth.coerceIn(1, 28),
                dailyFineAmount = dailyFineAmount.coerceAtLeast(0.0),
                lateFeeAmount = lateFee.coerceAtLeast(0.0),
                bankName = bankName.trim(),
                maxLoanLimit = (maxLoanLimit ?: current.maxLoanLimit).coerceAtLeast(0.0)
            )
            repository.saveGroup(updated)
            preferences.setHasPendingLocalSync(true)
            cloudSync.saveGroup(updated, preferences.getEstablishmentDateMillis())
                .onSuccess { markLocalCloudWriteSuccess() }
                .onFailure { handleBackgroundSyncFailure(it) }
        }
    }

    fun saveMember(
        existingId: String?,
        name: String,
        phone: String,
        email: String,
        role: MemberRole
    ) {
        if (!requireOfficerAuthorized()) return
        val activeGroup = uiState.value.activeGroup ?: return
        val groupId = activeGroup.id
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        val normalizedRole = if (role == MemberRole.TREASURER) MemberRole.MEMBER else role
        if (existingId == null && uiState.value.members.size >= MAX_MEMBERS_PER_GROUP) {
            viewModelScope.launch {
                _messages.emit(MarathiBankingStrings.maxMembersLimitError)
            }
            return
        }
        viewModelScope.launch {
            val existing = uiState.value.members.firstOrNull { it.id == existingId }
            val resolvedPasswordHash = existing?.passwordHash?.takeIf { it.isNotBlank() }
                ?: MemberPasswordGenerator.hashMemberDefaultPassword(trimmed)
            val maxJoinedAt = uiState.value.members.maxOfOrNull { it.joinedAt } ?: 0L
            val resolvedJoinedAt = existing?.joinedAt ?: maxOf(System.currentTimeMillis(), maxJoinedAt + 1L)
            val entity = MemberEntity(
                id = existingId ?: UUID.randomUUID().toString(),
                groupId = groupId,
                name = trimmed,
                phone = phone.trim(),
                email = email.trim().take(160),
                role = normalizedRole.name,
                joinedAt = resolvedJoinedAt,
                passwordHash = resolvedPasswordHash
            )
            repository.saveMember(entity)
            preferences.setHasPendingLocalSync(true)
            cloudSync.saveMember(entity, activeGroup)
                .onSuccess { markLocalCloudWriteSuccess() }
                .onFailure { handleBackgroundSyncFailure(it) }
            if (existingId == null) {
                val pwd = MemberPasswordGenerator.defaultPasswordForMember(trimmed)
                _messages.emit("सभासद जतन झाला (पासवर्ड: $pwd)")
            }
        }
    }

    // --- External Borrowings & External Investments (बाह्य कर्ज व बाह्य गुंतवणूक) ---

    fun addExternalBorrowing(
        sourceType: String,
        lenderName: String,
        principalAmount: Double,
        interestRatePercent: Double,
        rateBasis: String,
        intervalType: String,
        customDays: Int,
        note: String
    ) {
        if (!requireOfficerAuthorized()) return
        val activeGroup = uiState.value.activeGroup ?: return
        if (principalAmount <= 0.0 || lenderName.isBlank()) return
        val now = System.currentTimeMillis()
        val ym = currentSelectedYearMonthKey()
        val borrowingId = UUID.randomUUID().toString()
        val entity = ExternalBorrowingEntity(
            id = borrowingId,
            groupId = activeGroup.id,
            sourceType = sourceType,
            lenderName = lenderName.trim().take(120),
            principalAmount = principalAmount,
            remainingPrincipal = principalAmount,
            interestRatePercent = interestRatePercent.coerceIn(0.0, 50.0),
            interestRateBasis = rateBasis,
            interestInterval = intervalType,
            customIntervalDays = customDays.coerceIn(1, 3650),
            startDateMillis = now,
            status = ExternalBorrowingEntity.STATUS_ACTIVE,
            note = note.trim().take(200)
        )
        val txNote = listOf("बाह्य कर्ज घेतले: ${entity.lenderName}", entity.note).filter { it.isNotBlank() }.joinToString(" • ").take(200)
        val tx = TransactionEntity(
            id = UUID.randomUUID().toString(),
            groupId = activeGroup.id,
            memberId = null,
            type = TransactionType.EXTERNAL_BORROWING.name,
            amount = principalAmount,
            dateMillis = now,
            note = txNote,
            loanId = borrowingId,
            interestRatePercent = interestRatePercent.coerceIn(0.0, 25.0),
            billingYearMonth = ym
        )
        viewModelScope.launch {
            repository.saveExternalBorrowing(entity)
            repository.saveTransaction(tx)
            preferences.setHasPendingLocalSync(true)
            cloudSync.saveExternalBorrowing(entity, activeGroup)
            cloudSync.saveTransaction(tx, activeGroup)
                .onSuccess { markLocalCloudWriteSuccess() }
                .onFailure { handleBackgroundSyncFailure(it) }
            _messages.emit("नवीन बाह्य कर्ज नोंदवले गेले.")
        }
    }

    fun recordExternalBorrowingInterest(
        borrowing: ExternalBorrowingEntity,
        amount: Double,
        note: String
    ) {
        if (!requireOfficerAuthorized()) return
        val activeGroup = uiState.value.activeGroup ?: return
        if (amount <= 0.0) return
        val now = System.currentTimeMillis()
        val ym = currentSelectedYearMonthKey()
        val txNote = listOf("बाह्य कर्ज व्याज: ${borrowing.lenderName}", note.trim()).filter { it.isNotBlank() }.joinToString(" • ").take(200)
        val tx = TransactionEntity(
            id = UUID.randomUUID().toString(),
            groupId = activeGroup.id,
            memberId = null,
            type = TransactionType.BANK_INTEREST_PAID.name,
            amount = amount,
            dateMillis = now,
            note = txNote,
            loanId = borrowing.id,
            interestRatePercent = borrowing.interestRatePercent.coerceIn(0.0, 25.0),
            billingYearMonth = ym
        )
        viewModelScope.launch {
            repository.saveTransaction(tx)
            preferences.setHasPendingLocalSync(true)
            cloudSync.saveTransaction(tx, activeGroup)
                .onSuccess { markLocalCloudWriteSuccess() }
                .onFailure { handleBackgroundSyncFailure(it) }
            _messages.emit("बाह्य कर्ज व्याज खर्चामध्ये नोंदवले गेले.")
        }
    }

    fun recordExternalBorrowingRepayment(
        borrowing: ExternalBorrowingEntity,
        amount: Double,
        note: String
    ) {
        if (!requireOfficerAuthorized()) return
        val activeGroup = uiState.value.activeGroup ?: return
        if (amount <= 0.0) return
        val available = uiState.value.monthlyDashboard.availableBalance
        if (amount > available + 0.01) {
            viewModelScope.launch { _messages.emit(MarathiBankingStrings.insufficientBalanceError) }
            return
        }
        val repayAmt = amount.coerceAtMost(borrowing.remainingPrincipal)
        val newRemaining = (borrowing.remainingPrincipal - repayAmt).coerceAtLeast(0.0)
        val updated = borrowing.copy(
            remainingPrincipal = if (newRemaining <= 0.01) 0.0 else newRemaining,
            status = if (newRemaining <= 0.01) ExternalBorrowingEntity.STATUS_CLOSED else ExternalBorrowingEntity.STATUS_ACTIVE
        )
        val now = System.currentTimeMillis()
        val ym = currentSelectedYearMonthKey()
        val txNote = listOf("बाह्य कर्ज परतफेड: ${borrowing.lenderName}", note.trim()).filter { it.isNotBlank() }.joinToString(" • ").take(200)
        val tx = TransactionEntity(
            id = UUID.randomUUID().toString(),
            groupId = activeGroup.id,
            memberId = null,
            type = TransactionType.BANK_LOAN_REPAYMENT.name,
            amount = repayAmt,
            dateMillis = now,
            note = txNote,
            loanId = borrowing.id,
            billingYearMonth = ym
        )
        viewModelScope.launch {
            repository.saveExternalBorrowing(updated)
            repository.saveTransaction(tx)
            preferences.setHasPendingLocalSync(true)
            cloudSync.saveExternalBorrowing(updated, activeGroup)
            cloudSync.saveTransaction(tx, activeGroup)
                .onSuccess { markLocalCloudWriteSuccess() }
                .onFailure { handleBackgroundSyncFailure(it) }
            _messages.emit("बाह्य कर्ज परतफेड नोंदवली गेली.")
        }
    }

    fun deleteExternalBorrowing(borrowing: ExternalBorrowingEntity) {
        if (!requireOfficerAuthorized()) return
        val activeGroup = uiState.value.activeGroup ?: return
        viewModelScope.launch {
            repository.deleteExternalBorrowing(borrowing.id)
            preferences.setHasPendingLocalSync(true)
            cloudSync.deleteExternalBorrowing(activeGroup.id, borrowing.id, activeGroup)
                .onSuccess { markLocalCloudWriteSuccess() }
                .onFailure { handleBackgroundSyncFailure(it) }
            _messages.emit("बाह्य कर्ज खाते काढले गेले.")
        }
    }

    fun addExternalInvestment(
        investmentType: String,
        institutionName: String,
        principalAmount: Double,
        interestRatePercent: Double,
        rateBasis: String,
        maturityMonths: Int,
        note: String
    ) {
        if (!requireOfficerAuthorized()) return
        val activeGroup = uiState.value.activeGroup ?: return
        if (principalAmount <= 0.0 || institutionName.isBlank()) return
        val available = uiState.value.monthlyDashboard.availableBalance
        if (principalAmount > available + 0.01) {
            viewModelScope.launch { _messages.emit(MarathiBankingStrings.insufficientBalanceError) }
            return
        }
        val now = System.currentTimeMillis()
        val maturityMillis = if (maturityMonths > 0) {
            Calendar.getInstance().apply {
                timeInMillis = now
                add(Calendar.MONTH, maturityMonths.coerceIn(1, 180))
            }.timeInMillis
        } else {
            0L
        }
        val ym = currentSelectedYearMonthKey()
        val invId = UUID.randomUUID().toString()
        val entity = ExternalInvestmentEntity(
            id = invId,
            groupId = activeGroup.id,
            investmentType = investmentType,
            institutionName = institutionName.trim().take(120),
            principalAmount = principalAmount,
            remainingPrincipal = principalAmount,
            interestRatePercent = interestRatePercent.coerceIn(0.0, 50.0),
            interestRateBasis = rateBasis,
            startDateMillis = now,
            maturityDateMillis = maturityMillis,
            status = ExternalInvestmentEntity.STATUS_ACTIVE,
            note = note.trim().take(200)
        )
        val label = if (investmentType == ExternalInvestmentEntity.TYPE_OTHER_GROUP_LOAN) "इतर गट कर्ज" else "बँक FD"
        val txNote = listOf("बाह्य गुंतवणूक ($label): ${entity.institutionName}", entity.note).filter { it.isNotBlank() }.joinToString(" • ").take(200)
        val tx = TransactionEntity(
            id = UUID.randomUUID().toString(),
            groupId = activeGroup.id,
            memberId = null,
            type = TransactionType.EXTERNAL_INVESTMENT_DISBURSED.name,
            amount = principalAmount,
            dateMillis = now,
            note = txNote,
            loanId = invId,
            interestRatePercent = interestRatePercent.coerceIn(0.0, 25.0),
            billingYearMonth = ym
        )
        viewModelScope.launch {
            repository.saveExternalInvestment(entity)
            repository.saveTransaction(tx)
            preferences.setHasPendingLocalSync(true)
            cloudSync.saveExternalInvestment(entity, activeGroup)
            cloudSync.saveTransaction(tx, activeGroup)
                .onSuccess { markLocalCloudWriteSuccess() }
                .onFailure { handleBackgroundSyncFailure(it) }
            _messages.emit("नवीन बाह्य गुंतवणूक नोंदवली गेली.")
        }
    }

    fun recordExternalInvestmentInterest(
        investment: ExternalInvestmentEntity,
        amount: Double,
        note: String
    ) {
        if (!requireOfficerAuthorized()) return
        val activeGroup = uiState.value.activeGroup ?: return
        if (amount <= 0.0) return
        val now = System.currentTimeMillis()
        val ym = currentSelectedYearMonthKey()
        val txNote = listOf("गुंतवणूक व्याज: ${investment.institutionName}", note.trim()).filter { it.isNotBlank() }.joinToString(" • ").take(200)
        val tx = TransactionEntity(
            id = UUID.randomUUID().toString(),
            groupId = activeGroup.id,
            memberId = null,
            type = TransactionType.EXTERNAL_INVESTMENT_INTEREST.name,
            amount = amount,
            dateMillis = now,
            note = txNote,
            loanId = investment.id,
            interestRatePercent = investment.interestRatePercent.coerceIn(0.0, 25.0),
            billingYearMonth = ym
        )
        viewModelScope.launch {
            repository.saveTransaction(tx)
            preferences.setHasPendingLocalSync(true)
            cloudSync.saveTransaction(tx, activeGroup)
                .onSuccess { markLocalCloudWriteSuccess() }
                .onFailure { handleBackgroundSyncFailure(it) }
            _messages.emit("गुंतवणूक व्याज उत्पन्नामध्ये जमा झाले.")
        }
    }

    fun recordExternalInvestmentReturn(
        investment: ExternalInvestmentEntity,
        amount: Double,
        note: String
    ) {
        if (!requireOfficerAuthorized()) return
        val activeGroup = uiState.value.activeGroup ?: return
        if (amount <= 0.0) return
        val returnAmt = amount.coerceAtMost(investment.remainingPrincipal)
        val newRemaining = (investment.remainingPrincipal - returnAmt).coerceAtLeast(0.0)
        val updated = investment.copy(
            remainingPrincipal = if (newRemaining <= 0.01) 0.0 else newRemaining,
            status = if (newRemaining <= 0.01) ExternalInvestmentEntity.STATUS_CLOSED else ExternalInvestmentEntity.STATUS_ACTIVE
        )
        val now = System.currentTimeMillis()
        val ym = currentSelectedYearMonthKey()
        val txNote = listOf("गुंतवणूक मुद्दल परत: ${investment.institutionName}", note.trim()).filter { it.isNotBlank() }.joinToString(" • ").take(200)
        val tx = TransactionEntity(
            id = UUID.randomUUID().toString(),
            groupId = activeGroup.id,
            memberId = null,
            type = TransactionType.EXTERNAL_INVESTMENT_PRINCIPAL_RETURN.name,
            amount = returnAmt,
            dateMillis = now,
            note = txNote,
            loanId = investment.id,
            billingYearMonth = ym
        )
        viewModelScope.launch {
            repository.saveExternalInvestment(updated)
            repository.saveTransaction(tx)
            preferences.setHasPendingLocalSync(true)
            cloudSync.saveExternalInvestment(updated, activeGroup)
            cloudSync.saveTransaction(tx, activeGroup)
                .onSuccess { markLocalCloudWriteSuccess() }
                .onFailure { handleBackgroundSyncFailure(it) }
            _messages.emit("बाह्य गुंतवणूक मुद्दल परत जमा झाली.")
        }
    }

    fun deleteExternalInvestment(investment: ExternalInvestmentEntity) {
        if (!requireOfficerAuthorized()) return
        val activeGroup = uiState.value.activeGroup ?: return
        viewModelScope.launch {
            repository.deleteExternalInvestment(investment.id)
            preferences.setHasPendingLocalSync(true)
            cloudSync.deleteExternalInvestment(activeGroup.id, investment.id, activeGroup)
                .onSuccess { markLocalCloudWriteSuccess() }
                .onFailure { handleBackgroundSyncFailure(it) }
            _messages.emit("बाह्य गुंतवणूक खाते काढले गेले.")
        }
    }

    fun resetMemberPasswordToDefault(memberId: String) {
        if (!requireOfficerAuthorized()) return
        val activeGroup = uiState.value.activeGroup ?: return
        val member = uiState.value.members.firstOrNull { it.id == memberId } ?: return
        viewModelScope.launch {
            val defaultPwd = MemberPasswordGenerator.defaultPasswordForMember(member.name)
            val newHash = MemberPasswordGenerator.hashMemberDefaultPassword(member.name)
            val updated = member.copy(passwordHash = newHash)
            repository.saveMember(updated)
            preferences.setHasPendingLocalSync(true)
            cloudSync.saveMember(updated, activeGroup)
                .onSuccess { markLocalCloudWriteSuccess() }
                .onFailure { handleBackgroundSyncFailure(it) }
            _messages.emit("पासवर्ड रीसेट झाला: $defaultPwd")
        }
    }

    fun deleteMember(memberId: String, reason: String = "") {
        if (!requireOfficerAuthorized()) return
        val activeGroup = uiState.value.activeGroup ?: return
        val groupId = activeGroup.id
        val memberName = uiState.value.members.firstOrNull { it.id == memberId }?.name.orEmpty()
        val deletedByRole = _loggedInOfficer.value?.name.orEmpty()
        val cleanReason = reason.trim().take(500)
        viewModelScope.launch {
            repository.saveDeletedMemberLog(
                DeletedMemberLogEntity(
                    groupId = groupId,
                    memberId = memberId,
                    memberName = memberName,
                    reason = cleanReason,
                    deletedByRole = deletedByRole
                )
            )
            repository.deleteMember(memberId)
            preferences.setHasPendingLocalSync(true)
            cloudSync.deleteMember(
                groupId = groupId,
                id = memberId,
                groupFallback = activeGroup,
                memberName = memberName,
                reason = cleanReason
            )
                .onSuccess { markLocalCloudWriteSuccess() }
                .onFailure { handleBackgroundSyncFailure(it) }
            _messages.emit("सदस्य डिलीट करून कारण नोंदवले गेले आहे.")
        }
    }

    fun recordExternalBorrowing(
        sourceLabel: String,
        lenderName: String,
        contactInfo: String,
        amount: Double,
        interestRatePercent: Double?,
        repaymentDueNote: String,
        dateMillis: Long,
        extraNote: String
    ) {
        if (!requireOfficerAuthorized()) return
        val activeGroup = uiState.value.activeGroup ?: return
        val trimmedLender = lenderName.trim()
        if (amount <= 0.0 || trimmedLender.isEmpty()) return
        val ymKey = yearMonthFromMillis(dateMillis)
        if (!requireMonthEditable(ymKey)) return

        val details = buildString {
            append("[").append(sourceLabel.trim()).append("] ").append(trimmedLender)
            if (interestRatePercent != null && interestRatePercent > 0.0) {
                append(" • व्याज: ").append(formatRate(interestRatePercent))
            }
            if (contactInfo.trim().isNotEmpty()) {
                append(" • संपर्क: ").append(contactInfo.trim())
            }
            if (repaymentDueNote.trim().isNotEmpty()) {
                append(" • मुदत: ").append(repaymentDueNote.trim())
            }
            if (extraNote.trim().isNotEmpty()) {
                append(" • ").append(extraNote.trim())
            }
        }.take(200)

        viewModelScope.launch {
            val tx = TransactionEntity(
                id = UUID.randomUUID().toString(),
                groupId = activeGroup.id,
                memberId = null,
                type = TransactionType.EXTERNAL_BORROWING.name,
                amount = amount,
                dateMillis = dateMillis,
                note = details,
                interestRatePercent = interestRatePercent?.coerceIn(0.0, 25.0),
                billingYearMonth = ymKey
            )
            repository.saveTransaction(tx)
            preferences.setHasPendingLocalSync(true)
            cloudSync.saveTransaction(tx, activeGroup)
                .onSuccess { markLocalCloudWriteSuccess() }
                .onFailure { handleBackgroundSyncFailure(it) }
            _messages.emit(MarathiBankingStrings.borrowSuccessMsg)
        }
    }

    fun saveMonthlyBatchEntries(
        billingYearMonth: String,
        entries: List<BatchMemberEntryInput>
    ) {
        if (!requireOfficerAuthorized()) return
        if (_isSavingBatch.value) return
        val activeGroup = uiState.value.activeGroup ?: return
        if (!requireMonthEditable(billingYearMonth)) return
        if (entries.isEmpty()) return

        _isSavingBatch.value = true
        val allTx = uiState.value.allGroupTransactions
        val monthLabel = formatMarathiMonthYearFromKey(billingYearMonth)
        val entryDateMillis = resolveDateMillisForMonth(billingYearMonth, activeGroup.dueDayOfMonth)

        viewModelScope.launch {
            try {
                val upserts = mutableListOf<TransactionEntity>()
                val deleteIds = mutableListOf<String>()
                val updatedLoans = mutableListOf<LoanAccountEntity>()

                for (row in entries) {
                    val memberMonthTx = allTx.filter { tx ->
                        tx.memberId == row.memberId &&
                            (tx.billingYearMonth ?: yearMonthFromMillis(tx.dateMillis)) == billingYearMonth
                    }

                    // 1. Monthly Saving (deterministic ID prevents duplicates)
                    val existingSavings = memberMonthTx.filter {
                        parseTransactionType(it.type) == TransactionType.MONTHLY_SAVING
                    }
                    val newSaving = row.savingAmount.coerceAtLeast(0.0)
                    if (newSaving > 0.0) {
                        val primary = existingSavings.firstOrNull()
                        if (primary == null || primary.amount != newSaving || existingSavings.size > 1) {
                            val updated = primary?.copy(amount = newSaving) ?: TransactionEntity(
                                id = "batch_${billingYearMonth}_${row.memberId}_SAVING",
                                groupId = activeGroup.id,
                                memberId = row.memberId,
                                type = TransactionType.MONTHLY_SAVING.name,
                                amount = newSaving,
                                dateMillis = entryDateMillis,
                                note = "$monthLabel बचत जमा",
                                billingYearMonth = billingYearMonth
                            )
                            upserts += updated
                            existingSavings.drop(1).forEach { deleteIds += it.id }
                        }
                    } else if (existingSavings.isNotEmpty()) {
                        existingSavings.forEach { deleteIds += it.id }
                    }

                    // 2. Loan Repayment (Principal) + LoanAccount remainingPrincipal delta sync
                    val existingRepays = memberMonthTx.filter {
                        parseTransactionType(it.type) == TransactionType.LOAN_REPAYMENT
                    }
                    val oldPrincipalSum = existingRepays.sumOf { it.amount }
                    val newPrincipal = row.principalPaid.coerceAtLeast(0.0)
                    val targetLoanId = row.activeLoanId ?: existingRepays.firstOrNull()?.loanId
                    val targetLoan = targetLoanId?.let { repository.getLoanAccountById(it) }

                    if (newPrincipal > 0.0) {
                        val primary = existingRepays.firstOrNull()
                        if (primary == null || primary.amount != newPrincipal || existingRepays.size > 1) {
                            val updated = primary?.copy(
                                amount = newPrincipal,
                                loanId = targetLoanId ?: primary.loanId
                            ) ?: TransactionEntity(
                                id = "batch_${billingYearMonth}_${row.memberId}_REPAY",
                                groupId = activeGroup.id,
                                memberId = row.memberId,
                                type = TransactionType.LOAN_REPAYMENT.name,
                                amount = newPrincipal,
                                dateMillis = entryDateMillis,
                                note = "$monthLabel कर्जहप्ता मुद्दल",
                                loanId = targetLoanId,
                                interestRatePercent = targetLoan?.interestRatePercent,
                                billingYearMonth = billingYearMonth
                            )
                            upserts += updated
                            existingRepays.drop(1).forEach { deleteIds += it.id }
                        }
                    } else if (existingRepays.isNotEmpty()) {
                        existingRepays.forEach { deleteIds += it.id }
                    }

                    if (targetLoan != null && newPrincipal != oldPrincipalSum) {
                        val delta = newPrincipal - oldPrincipalSum
                        val nextRem = (targetLoan.remainingPrincipal - delta)
                            .coerceIn(0.0, targetLoan.principalAmount)
                        val nextStatus = if (nextRem <= 0.01) {
                            LoanAccountEntity.STATUS_CLOSED
                        } else {
                            LoanAccountEntity.STATUS_ACTIVE
                        }
                        updatedLoans += targetLoan.copy(
                            remainingPrincipal = if (nextRem <= 0.01) 0.0 else nextRem,
                            status = nextStatus
                        )
                    }

                    // 3. Loan Interest
                    val existingInterests = memberMonthTx.filter {
                        parseTransactionType(it.type) == TransactionType.LOAN_INTEREST
                    }
                    val newInterest = row.interestPaid.coerceAtLeast(0.0)
                    if (newInterest > 0.0) {
                        val primary = existingInterests.firstOrNull()
                        if (primary == null || primary.amount != newInterest || existingInterests.size > 1) {
                            val updated = primary?.copy(
                                amount = newInterest,
                                loanId = targetLoanId ?: primary.loanId
                            ) ?: TransactionEntity(
                                id = "batch_${billingYearMonth}_${row.memberId}_INTEREST",
                                groupId = activeGroup.id,
                                memberId = row.memberId,
                                type = TransactionType.LOAN_INTEREST.name,
                                amount = newInterest,
                                dateMillis = entryDateMillis,
                                note = "$monthLabel कर्ज व्याज",
                                loanId = targetLoanId,
                                interestRatePercent = targetLoan?.interestRatePercent,
                                billingYearMonth = billingYearMonth
                            )
                            upserts += updated
                            existingInterests.drop(1).forEach { deleteIds += it.id }
                        }
                    } else if (existingInterests.isNotEmpty()) {
                        existingInterests.forEach { deleteIds += it.id }
                    }

                    // 4. Fine (Late Fee)
                    val existingFines = memberMonthTx.filter {
                        parseTransactionType(it.type) == TransactionType.LATE_FEE
                    }
                    val newFine = row.finePaid.coerceAtLeast(0.0)
                    if (newFine > 0.0) {
                        val primary = existingFines.firstOrNull()
                        if (primary == null || primary.amount != newFine || existingFines.size > 1) {
                            val updated = primary?.copy(amount = newFine) ?: TransactionEntity(
                                id = "batch_${billingYearMonth}_${row.memberId}_FINE",
                                groupId = activeGroup.id,
                                memberId = row.memberId,
                                type = TransactionType.LATE_FEE.name,
                                amount = newFine,
                                dateMillis = entryDateMillis,
                                note = "$monthLabel विलंब दंड",
                                billingYearMonth = billingYearMonth
                            )
                            upserts += updated
                            existingFines.drop(1).forEach { deleteIds += it.id }
                        }
                    } else if (existingFines.isNotEmpty()) {
                        existingFines.forEach { deleteIds += it.id }
                    }
                }

                val anyChanged = upserts.isNotEmpty() || deleteIds.isNotEmpty() || updatedLoans.isNotEmpty()
                if (anyChanged) {
                    // Apply locally first (instant UI refresh)
                    deleteIds.forEach { repository.deleteTransaction(it) }
                    upserts.forEach { repository.saveTransaction(it) }
                    updatedLoans.forEach { repository.saveLoanAccount(it) }

                    preferences.setHasPendingLocalSync(true)
                    // Single atomic bulk API call instead of dozens of individual requests
                    cloudSync.saveTransactionsBulk(
                        groupCode = activeGroup.id,
                        upserts = upserts,
                        deleteIds = deleteIds,
                        updatedLoans = updatedLoans
                    )
                        .onSuccess { markLocalCloudWriteSuccess() }
                        .onFailure { handleBackgroundSyncFailure(it) }
                }
                _messages.emit(MarathiBankingStrings.batchSavedSuccessMsg)
            } finally {
                _isSavingBatch.value = false
            }
        }
    }

    fun saveTransaction(
        existingId: String?,
        memberId: String?,
        type: TransactionType,
        amount: Double,
        dateMillis: Long,
        note: String
    ) {
        if (!requireOfficerAuthorized()) return
        val activeGroup = uiState.value.activeGroup ?: return
        if (amount <= 0.0) return
        val existing = uiState.value.allGroupTransactions.firstOrNull { it.id == existingId }
        val existingYm = existing?.let { it.billingYearMonth ?: yearMonthFromMillis(it.dateMillis) }
        val targetYm = existingYm ?: yearMonthFromMillis(dateMillis)
        if (existing == null && !requireMonthEditable(targetYm)) return

        val outflowBalanceChecked = type == TransactionType.LOAN_DISBURSED ||
            type == TransactionType.SAVING_REFUND ||
            type == TransactionType.BANK_LOAN_REPAYMENT ||
            type == TransactionType.BANK_INTEREST_PAID ||
            type == TransactionType.OTHER_EXPENSE
        if (outflowBalanceChecked) {
            if (!requireSufficientBalance(amount, excludingTxId = existingId)) return
        }

        viewModelScope.launch {
            var linkedLoanId = existing?.loanId
            var linkedRate = existing?.interestRatePercent
            var firstErr: Throwable? = null

            // Keep LoanAccountEntity synchronized when a new Loan Disbursement is entered via generic form
            if (existingId == null && type == TransactionType.LOAN_DISBURSED && memberId != null) {
                val newLoanId = UUID.randomUUID().toString()
                linkedLoanId = newLoanId
                linkedRate = activeGroup.interestRatePercent
                val newLoan = LoanAccountEntity(
                    id = newLoanId,
                    groupId = activeGroup.id,
                    memberId = memberId,
                    principalAmount = amount,
                    remainingPrincipal = amount,
                    interestRatePercent = activeGroup.interestRatePercent,
                    disbursedAtMillis = dateMillis,
                    status = LoanAccountEntity.STATUS_ACTIVE,
                    note = note.trim()
                )
                repository.saveLoanAccount(newLoan)
                cloudSync.saveLoanAccount(newLoan, null).onFailure { if (firstErr == null) firstErr = it }
            }

            val entity = TransactionEntity(
                id = existingId ?: UUID.randomUUID().toString(),
                groupId = activeGroup.id,
                memberId = memberId,
                type = type.name,
                amount = amount,
                dateMillis = dateMillis,
                note = note.trim(),
                createdAt = existing?.createdAt ?: System.currentTimeMillis(),
                loanId = linkedLoanId,
                interestRatePercent = linkedRate,
                billingYearMonth = targetYm
            )
            repository.saveTransaction(entity)
            preferences.setHasPendingLocalSync(true)
            cloudSync.saveTransaction(entity, null).onFailure { if (firstErr == null) firstErr = it }

            val finalRes = if (firstErr == null) {
                cloudSync.bumpSyncVersion(activeGroup, preferences.getEstablishmentDateMillis())
            } else {
                Result.failure(firstErr!!)
            }
            finalRes
                .onSuccess { markLocalCloudWriteSuccess() }
                .onFailure { handleBackgroundSyncFailure(it) }
        }
    }

    fun deleteTransaction(transactionId: String) {
        if (!requireOfficerAuthorized()) return
        val existing = uiState.value.allGroupTransactions.firstOrNull { it.id == transactionId }
        val activeGroup = uiState.value.activeGroup ?: return
        val groupId = activeGroup.id
        viewModelScope.launch {
            var firstErr: Throwable? = null
            if (existing != null && existing.loanId != null) {
                when (parseTransactionType(existing.type)) {
                    TransactionType.LOAN_REPAYMENT -> {
                        val loan = repository.getLoanAccountById(existing.loanId)
                        if (loan != null) {
                            val restored = (loan.remainingPrincipal + existing.amount)
                                .coerceAtMost(loan.principalAmount)
                            val updatedLoan = loan.copy(
                                remainingPrincipal = restored,
                                status = if (restored > 0.01) LoanAccountEntity.STATUS_ACTIVE else LoanAccountEntity.STATUS_CLOSED
                            )
                            repository.saveLoanAccount(updatedLoan)
                            cloudSync.saveLoanAccount(updatedLoan, null).onFailure { if (firstErr == null) firstErr = it }
                        }
                    }
                    TransactionType.LOAN_DISBURSED -> {
                        val loan = repository.getLoanAccountById(existing.loanId)
                        if (loan != null && !ConsolidatedOpeningIds.isOpeningId(loan.id)) {
                            repository.deleteLoanAccount(loan.id)
                            cloudSync.deleteLoanAccount(groupId, loan.id, null).onFailure { if (firstErr == null) firstErr = it }
                        }
                    }
                    else -> Unit
                }
            }
            repository.deleteTransaction(transactionId)
            preferences.setHasPendingLocalSync(true)
            cloudSync.deleteTransaction(groupId, transactionId, null).onFailure { if (firstErr == null) firstErr = it }
            val finalRes = if (firstErr == null && activeGroup != null) {
                cloudSync.bumpSyncVersion(activeGroup, preferences.getEstablishmentDateMillis())
            } else if (firstErr != null) {
                Result.failure(firstErr!!)
            } else {
                Result.success(Unit)
            }
            finalRes
                .onSuccess { markLocalCloudWriteSuccess() }
                .onFailure { handleBackgroundSyncFailure(it) }
        }
    }

    // --- Master Register (23-Column Historical जमा-खर्च पुस्तक व खाते वही) ---

    fun updateEstablishmentDate(millis: Long) {
        if (!requireOfficerAuthorized()) return
        val activeGroup = uiState.value.activeGroup
        viewModelScope.launch {
            preferences.setEstablishmentDateMillis(millis)
            preferences.setHasPendingLocalSync(true)
            if (activeGroup != null) {
                cloudSync.saveGroup(activeGroup, millis)
                    .onSuccess { markLocalCloudWriteSuccess() }
                    .onFailure { handleBackgroundSyncFailure(it) }
            }
        }
    }

    fun buildMasterRegisterSnapshot(
        year: Int,
        monthIndex: Int,
        asOfDateMillis: Long,
        meetingDateMillis: Long
    ): MasterRegisterSnapshot? {
        val state = uiState.value
        val group = state.activeGroup ?: return null
        return MasterRegisterCalculator.compute(
            group = group,
            members = state.members,
            allTransactions = state.allGroupTransactions,
            loanAccounts = state.loanAccounts,
            year = year,
            monthIndex = monthIndex,
            asOfDateMillis = asOfDateMillis,
            meetingDateMillis = meetingDateMillis,
            establishmentDateMillis = state.establishmentDateMillis ?: group.createdAt
        )
    }

    // --- Consolidated Opening Setup for Existing Running Bachat Gats ---

    fun loadConsolidatedOpeningInput(): ConsolidatedGroupOpeningInput? {
        val state = uiState.value
        val group = state.activeGroup ?: return null
        return ConsolidatedOpeningMapper.loadExisting(
            group = group,
            members = state.members,
            allTransactions = state.allGroupTransactions,
            loanAccounts = state.loanAccounts,
            establishmentDateMillis = state.establishmentDateMillis
        )
    }

    fun saveConsolidatedOpeningData(
        input: ConsolidatedGroupOpeningInput,
        finalizeAfterSave: Boolean = false,
        onSaved: () -> Unit = {}
    ) {
        if (!requireOfficerAuthorized()) return
        val state = uiState.value
        val activeGroup = state.activeGroup ?: return
        if (activeGroup.openingFinalized) {
            viewModelScope.launch {
                _messages.emit("वन-टाइम सेटअप फायनलाईज झाला आहे. रिसेट करण्यासाठी सुपर ॲडमिनशी संपर्क साधा.")
            }
            return
        }

        val invalidLoanRow = input.memberRows.any {
            it.totalLoanRepaid > it.totalLoanTaken + 0.009
        }
        if (invalidLoanRow) {
            viewModelScope.launch {
                _messages.emit(MarathiBankingStrings.consolidatedLoanRepaidExceedsError)
            }
            return
        }

        val cutoffMillis = input.cutoffDateMillis
        val cutoffYm = ConsolidatedOpeningIds.yearMonthFromMillis(cutoffMillis)
        val cutoffLabel = java.text.SimpleDateFormat("dd/MM/yyyy", Locale.US).format(java.util.Date(cutoffMillis))
        val tag = ConsolidatedOpeningIds.NOTE_PREFIX

        val existingOpeningTxById = state.allGroupTransactions
            .filter { ConsolidatedOpeningIds.isOpeningId(it.id) }
            .associateBy { it.id }
        val existingOpeningLoansById = state.loanAccounts
            .filter { ConsolidatedOpeningIds.isOpeningId(it.id) }
            .associateBy { it.id }

        // Preserve any regular post-opening EMI repayments already recorded against opening loan accounts
        val postOpeningRepaidByLoanId = state.allGroupTransactions
            .filter {
                !ConsolidatedOpeningIds.isOpeningId(it.id) &&
                    parseTransactionType(it.type) == TransactionType.LOAN_REPAYMENT &&
                    !it.loanId.isNullOrBlank()
            }
            .groupBy { it.loanId!! }
            .mapValues { (_, txs) -> txs.sumOf { it.amount } }

        val desiredTx = LinkedHashMap<String, TransactionEntity>()
        val desiredLoans = LinkedHashMap<String, LoanAccountEntity>()

        fun addOpeningTx(
            id: String,
            memberId: String?,
            type: TransactionType,
            amount: Double,
            note: String,
            loanId: String? = null,
            ratePercent: Double? = null
        ) {
            if (amount <= 0.009) return
            val prev = existingOpeningTxById[id]
            desiredTx[id] = TransactionEntity(
                id = id,
                groupId = activeGroup.id,
                memberId = memberId,
                type = type.name,
                amount = amount,
                dateMillis = cutoffMillis,
                note = note.take(200),
                createdAt = prev?.createdAt ?: System.currentTimeMillis(),
                loanId = loanId,
                interestRatePercent = ratePercent?.coerceIn(0.0, 25.0),
                billingYearMonth = cutoffYm
            )
        }

        input.memberRows.forEach { row ->
            val mId = row.memberId
            val loanId = ConsolidatedOpeningIds.memberLoanAccount(mId)
            val hasLoan = row.totalLoanTaken > 0.009

            if (hasLoan) {
                val postRepaid = postOpeningRepaidByLoanId[loanId] ?: 0.0
                val rem = (row.totalLoanTaken - row.totalLoanRepaid - postRepaid).coerceAtLeast(0.0)
                val safeRate = row.loanInterestRate.coerceIn(0.0, 25.0)
                desiredLoans[loanId] = LoanAccountEntity(
                    id = loanId,
                    groupId = activeGroup.id,
                    memberId = mId,
                    principalAmount = row.totalLoanTaken,
                    remainingPrincipal = if (rem <= 0.01) 0.0 else rem,
                    interestRatePercent = safeRate,
                    disbursedAtMillis = cutoffMillis,
                    status = if (rem <= 0.01) LoanAccountEntity.STATUS_CLOSED else LoanAccountEntity.STATUS_ACTIVE,
                    note = "$tag $cutoffLabel अखेर संकलित कर्ज (${formatRate(safeRate)})"
                )
            }

            addOpeningTx(
                id = ConsolidatedOpeningIds.memberSaving(mId),
                memberId = mId,
                type = TransactionType.MONTHLY_SAVING,
                amount = row.totalSaving,
                note = "$tag $cutoffLabel अखेर संकलित बचत"
            )
            addOpeningTx(
                id = ConsolidatedOpeningIds.memberExtraSaving(mId),
                memberId = mId,
                type = TransactionType.EXTRA_SAVING,
                amount = row.extraSaving,
                note = "$tag $cutoffLabel अखेर जास्तीची बचत"
            )
            addOpeningTx(
                id = ConsolidatedOpeningIds.memberSavingRefund(mId),
                memberId = mId,
                type = TransactionType.SAVING_REFUND,
                amount = row.savingRefund,
                note = "$tag $cutoffLabel अखेर बचत परत"
            )
            if (hasLoan) {
                addOpeningTx(
                    id = ConsolidatedOpeningIds.memberLoanDisbursed(mId),
                    memberId = mId,
                    type = TransactionType.LOAN_DISBURSED,
                    amount = row.totalLoanTaken,
                    note = "$tag $cutoffLabel अखेर घेतलेले कर्ज",
                    loanId = loanId,
                    ratePercent = row.loanInterestRate
                )
            }
            addOpeningTx(
                id = ConsolidatedOpeningIds.memberLoanRepaid(mId),
                memberId = mId,
                type = TransactionType.LOAN_REPAYMENT,
                amount = row.totalLoanRepaid,
                note = "$tag $cutoffLabel अखेर कर्ज परतफेड",
                loanId = if (hasLoan) loanId else null,
                ratePercent = if (hasLoan) row.loanInterestRate else null
            )
            addOpeningTx(
                id = ConsolidatedOpeningIds.memberLoanInterest(mId),
                memberId = mId,
                type = TransactionType.LOAN_INTEREST,
                amount = row.totalInterestPaid,
                note = "$tag $cutoffLabel अखेर भरलेले व्याज",
                loanId = if (hasLoan) loanId else null,
                ratePercent = if (hasLoan) row.loanInterestRate else null
            )
            addOpeningTx(
                id = ConsolidatedOpeningIds.memberFine(mId),
                memberId = mId,
                type = TransactionType.LATE_FEE,
                amount = row.totalFinePaid,
                note = "$tag $cutoffLabel अखेर भरलेला दंड"
            )
            addOpeningTx(
                id = ConsolidatedOpeningIds.memberOtherInflow(mId),
                memberId = mId,
                type = TransactionType.OTHER_INCOME,
                amount = row.totalOtherInflow,
                note = "$tag $cutoffLabel अखेर इतर जमा"
            )
        }

        // Group-level consolidated opening balances
        addOpeningTx(
            id = ConsolidatedOpeningIds.GROUP_BANK_DEPOSIT,
            memberId = null,
            type = TransactionType.BANK_DEPOSIT,
            amount = input.bankBalance,
            note = "$tag $cutoffLabel अखेर बँक खाते शिल्लक"
        )
        addOpeningTx(
            id = ConsolidatedOpeningIds.GROUP_BANK_LOAN_TAKEN,
            memberId = null,
            type = TransactionType.EXTERNAL_BORROWING,
            amount = input.bankLoanTaken,
            note = "$tag $cutoffLabel अखेर बँक / बाह्य कर्ज घेतले"
        )
        addOpeningTx(
            id = ConsolidatedOpeningIds.GROUP_BANK_LOAN_REPAID,
            memberId = null,
            type = TransactionType.BANK_LOAN_REPAYMENT,
            amount = input.bankLoanRepaid,
            note = "$tag $cutoffLabel अखेर बँक / बाह्य कर्ज परतफेड"
        )
        addOpeningTx(
            id = ConsolidatedOpeningIds.GROUP_BANK_INT_RECEIVED,
            memberId = null,
            type = TransactionType.BANK_INTEREST_RECEIVED,
            amount = input.bankInterestReceived,
            note = "$tag $cutoffLabel अखेर बँक व्याज मिळाले"
        )
        addOpeningTx(
            id = ConsolidatedOpeningIds.GROUP_BANK_INT_PAID,
            memberId = null,
            type = TransactionType.BANK_INTEREST_PAID,
            amount = input.bankInterestPaid,
            note = "$tag $cutoffLabel अखेर बँक व्याज भरलेले"
        )
        addOpeningTx(
            id = ConsolidatedOpeningIds.GROUP_EXPENSE,
            memberId = null,
            type = TransactionType.OTHER_EXPENSE,
            amount = input.totalGroupExpense,
            note = "$tag $cutoffLabel अखेर गटाचा संकलित खर्च"
        )
        addOpeningTx(
            id = ConsolidatedOpeningIds.GROUP_OTHER_INCOME,
            memberId = null,
            type = TransactionType.OTHER_INCOME,
            amount = input.totalGroupOtherIncome,
            note = "$tag $cutoffLabel अखेर गटाचे इतर उत्पन्न"
        )

        val createdLoans = mutableListOf<LoanAccountEntity>()
        val updatedLoans = mutableListOf<LoanAccountEntity>()
        val deletedLoanIds = existingOpeningLoansById.keys.filter { it !in desiredLoans }
        desiredLoans.forEach { (id, loan) ->
            val old = existingOpeningLoansById[id]
            when {
                old == null -> createdLoans += loan
                old != loan -> updatedLoans += loan
            }
        }

        val createdTx = mutableListOf<TransactionEntity>()
        val updatedTx = mutableListOf<TransactionEntity>()
        val deletedTxIds = existingOpeningTxById.keys.filter { it !in desiredTx }
        desiredTx.forEach { (id, tx) ->
            val old = existingOpeningTxById[id]
            when {
                old == null -> createdTx += tx
                old.amount != tx.amount || old.dateMillis != tx.dateMillis || old.billingYearMonth != tx.billingYearMonth ||
                    old.loanId != tx.loanId || old.interestRatePercent != tx.interestRatePercent || old.note != tx.note ->
                    updatedTx += tx
            }
        }

        viewModelScope.launch {
            preferences.setEstablishmentDateMillis(input.establishmentDateMillis)

            // Apply to local Room DB first (instant UI refresh)
            deletedTxIds.forEach { repository.deleteTransaction(it) }
            deletedLoanIds.forEach { repository.deleteLoanAccount(it) }
            (createdLoans + updatedLoans).forEach { repository.saveLoanAccount(it) }
            (createdTx + updatedTx).forEach { repository.saveTransaction(it) }
            val anyCloudChange = createdLoans.isNotEmpty() || updatedLoans.isNotEmpty() ||
                deletedLoanIds.isNotEmpty() || createdTx.isNotEmpty() ||
                updatedTx.isNotEmpty() || deletedTxIds.isNotEmpty() ||
                input.establishmentDateMillis != state.establishmentDateMillis
            if (anyCloudChange) {
                preferences.setHasPendingLocalSync(true)
                cloudSync.syncConsolidatedOpeningBatch(
                    group = activeGroup,
                    establishmentDateMillis = input.establishmentDateMillis,
                    createdTransactions = createdTx,
                    updatedTransactions = updatedTx,
                    deletedTransactionIds = deletedTxIds,
                    createdLoans = createdLoans,
                    updatedLoans = updatedLoans,
                    deletedLoanIds = deletedLoanIds
                )
                    .onSuccess { markLocalCloudWriteSuccess() }
                    .onFailure { handleBackgroundSyncFailure(it) }
            }

            if (finalizeAfterSave) {
                val now = System.currentTimeMillis()
                repository.saveGroup(
                    activeGroup.copy(
                        openingFinalized = true,
                        openingFinalizedAtMillis = now
                    )
                )
                preferences.setHasPendingLocalSync(true)
                cloudSync.finalizeConsolidatedOpening(activeGroup.id)
                    .onSuccess { markLocalCloudWriteSuccess() }
                    .onFailure { handleBackgroundSyncFailure(it) }
                _messages.emit("वन-टाइम सेटअप फायनलाईज व लॉक झाला आहे.")
            } else {
                _messages.emit(MarathiBankingStrings.consolidatedSavedSuccess)
            }
            onSaved()
        }
    }

    fun exportMasterRegisterPdfToUri(context: Context, uri: Uri, snapshot: MasterRegisterSnapshot) {
        val strings = MarathiBankingStrings
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        MasterRegisterExporter.writeMasterRegisterPdf(out, snapshot)
                    } ?: error("Cannot open output stream")
                }
            }
            _messages.emit(if (result.isSuccess) strings.masterRegisterPdfSuccess else strings.operationFailed)
        }
    }

    fun generateShareableMasterRegisterPdf(
        context: Context,
        snapshot: MasterRegisterSnapshot,
        onReady: (File) -> Unit
    ) {
        val strings = MarathiBankingStrings
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val dir = File(context.cacheDir, "reports").apply { mkdirs() }
                    val file = File(dir, "jama_kharch_register_${snapshot.yearMonthKey}.pdf")
                    FileOutputStream(file).use { out ->
                        MasterRegisterExporter.writeMasterRegisterPdf(out, snapshot)
                    }
                    file
                }
            }
            result.onSuccess(onReady)
                .onFailure { _messages.emit(strings.operationFailed) }
        }
    }

    fun exportMasterRegisterExcelToUri(context: Context, uri: Uri, snapshot: MasterRegisterSnapshot) {
        val strings = MarathiBankingStrings
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val xml = MasterRegisterExporter.generateMasterRegisterExcelXml(snapshot)
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(xml.toByteArray(Charsets.UTF_8))
                    } ?: error("Cannot open output stream")
                }
            }
            _messages.emit(if (result.isSuccess) strings.masterRegisterExcelSuccess else strings.operationFailed)
        }
    }

    fun printMasterRegister(context: Context, snapshot: MasterRegisterSnapshot) {
        MasterRegisterExporter.printMasterRegister(context, snapshot)
        viewModelScope.launch {
            _messages.emit(MarathiBankingStrings.masterRegisterPrintStarted)
        }
    }

    // --- Reports & Backup ---

    fun exportPdfToUri(context: Context, uri: Uri) {
        val state = uiState.value
        val group = state.activeGroup ?: return
        val strings = MarathiBankingStrings
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val logoBitmap = BitmapFactory.decodeResource(
                        context.resources,
                        R.drawable.smart_bachat_logo
                    )
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        ReportGenerator.writePdfReport(
                            outputStream = out,
                            group = group,
                            periodLabel = state.monthlyDashboard.marathiMonthYearLabel.ifBlank {
                                strings.periodLabel(state.selectedPeriod)
                            },
                            summary = state.periodSummary,
                            members = state.memberFinancials,
                            transactions = state.periodTransactions,
                            memberNames = state.members.associate { it.id to it.name },
                            strings = strings,
                            logoBitmap = logoBitmap
                        )
                    } ?: error("Cannot open output stream")
                }
            }
            _messages.emit(if (result.isSuccess) strings.pdfExportSuccess else strings.operationFailed)
        }
    }

    fun generateShareablePdf(context: Context, onReady: (File) -> Unit) {
        val state = uiState.value
        val group = state.activeGroup ?: return
        val strings = MarathiBankingStrings
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val dir = File(context.cacheDir, "reports").apply { mkdirs() }
                    val file = File(dir, "smartbachat_${group.id}_report.pdf")
                    val logoBitmap = BitmapFactory.decodeResource(
                        context.resources,
                        R.drawable.smart_bachat_logo
                    )
                    FileOutputStream(file).use { out ->
                        ReportGenerator.writePdfReport(
                            outputStream = out,
                            group = group,
                            periodLabel = state.monthlyDashboard.marathiMonthYearLabel.ifBlank {
                                strings.periodLabel(state.selectedPeriod)
                            },
                            summary = state.periodSummary,
                            members = state.memberFinancials,
                            transactions = state.periodTransactions,
                            memberNames = state.members.associate { it.id to it.name },
                            strings = strings,
                            logoBitmap = logoBitmap
                        )
                    }
                    file
                }
            }
            result.onSuccess(onReady)
                .onFailure { _messages.emit(strings.operationFailed) }
        }
    }

    fun exportExcelToUri(context: Context, uri: Uri) {
        val state = uiState.value
        val group = state.activeGroup ?: return
        val strings = MarathiBankingStrings
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val xml = ReportGenerator.generateExcelWorkbookXml(
                        group = group,
                        periodLabel = state.monthlyDashboard.marathiMonthYearLabel.ifBlank {
                            strings.periodLabel(state.selectedPeriod)
                        },
                        summary = state.periodSummary,
                        members = state.memberFinancials,
                        transactions = state.periodTransactions,
                        memberNames = state.members.associate { it.id to it.name },
                        strings = strings
                    )
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(xml.toByteArray(Charsets.UTF_8))
                    } ?: error("Cannot open output stream")
                }
            }
            _messages.emit(if (result.isSuccess) strings.excelExportSuccess else strings.operationFailed)
        }
    }

    fun exportBackupToUri(context: Context, uri: Uri) {
        val strings = MarathiBankingStrings
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val json = repository.exportBackupJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Cannot open output stream")
                }
            }
            _messages.emit(if (result.isSuccess) strings.backupSuccess else strings.operationFailed)
        }
    }

    fun restoreBackupFromUri(context: Context, uri: Uri) {
        if (!requireOfficerAuthorized()) return
        val strings = MarathiBankingStrings
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val raw = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)
                        ?.use { it.readText() } ?: error("Cannot read backup file")
                    repository.restoreBackupJson(raw).getOrThrow()
                }
            }
            result.onSuccess { payload ->
                val currentGroup = uiState.value.activeGroup ?: return@onSuccess
                val targetGroupId = currentGroup.id
                val rawGroup = payload.groups.firstOrNull { it.id == targetGroupId }
                    ?: payload.groups.firstOrNull()
                val rawGroupId = rawGroup?.id
                val targetGroup = (rawGroup ?: currentGroup).copy(id = targetGroupId)
                val normMembers = payload.members
                    .filter { rawGroupId == null || it.groupId == rawGroupId }
                    .map { it.copy(groupId = targetGroupId) }
                val normTx = payload.transactions
                    .filter { rawGroupId == null || it.groupId == rawGroupId }
                    .map { it.copy(groupId = targetGroupId) }
                val normLoans = payload.loanAccounts
                    .filter { rawGroupId == null || it.groupId == rawGroupId }
                    .map { it.copy(groupId = targetGroupId) }
                val normReqs = payload.loanRequests
                    .filter { rawGroupId == null || it.groupId == rawGroupId }
                    .map { it.copy(groupId = targetGroupId) }
                val normNotices = payload.groupNotices
                    .filter { rawGroupId == null || it.groupId == rawGroupId }
                    .map { it.copy(groupId = targetGroupId) }
                val normExtBorrow = payload.externalBorrowings
                    .filter { rawGroupId == null || it.groupId == rawGroupId }
                    .map { it.copy(groupId = targetGroupId) }
                val normExtInvest = payload.externalInvestments
                    .filter { rawGroupId == null || it.groupId == rawGroupId }
                    .map { it.copy(groupId = targetGroupId) }

                repository.replaceAllFromCloud(
                    group = targetGroup,
                    members = normMembers,
                    transactions = normTx,
                    loanAccounts = normLoans,
                    loanRequests = normReqs,
                    notices = normNotices,
                    externalBorrowings = normExtBorrow,
                    externalInvestments = normExtInvest
                )
                preferences.setSelectedGroupId(targetGroupId)
                preferences.setHasPendingLocalSync(true)
                val nextVer = preferences.getSharedGroupSyncVersion(targetGroupId) + 1L
                cloudSync.uploadFullSnapshot(
                    group = targetGroup,
                    establishmentDateMillis = preferences.getEstablishmentDateMillis(),
                    members = normMembers,
                    transactions = normTx,
                    loanAccounts = normLoans,
                    loanRequests = normReqs,
                    notices = normNotices,
                    externalBorrowings = normExtBorrow,
                    externalInvestments = normExtInvest,
                    nextVersion = nextVer,
                    pruneMissing = true
                ).onSuccess { ver ->
                    preferences.setHasPendingLocalSync(false)
                    preferences.updateSharedGroupSyncState(targetGroupId, ver)
                    _cloudSyncError.value = null
                }.onFailure { handleBackgroundSyncFailure(it) }
                _messages.emit(strings.restoreSuccess)
            }.onFailure {
                _messages.emit(strings.operationFailed)
            }
        }
    }

    // --- Monthly Snapshot, Daily Fine, Multi-Rate Loans & Risk Engine ---

    private fun computeMonthlyDashboardSnapshot(
        group: SavingGroupEntity,
        members: List<MemberEntity>,
        memberFinancials: List<MemberFinancials>,
        allTx: List<TransactionEntity>,
        loanAccounts: List<LoanAccountEntity>,
        loanRequests: List<LoanRequestEntity>,
        externalBorrowings: List<ExternalBorrowingEntity>,
        externalInvestments: List<ExternalInvestmentEntity>,
        overallSummary: PeriodSummary,
        year: Int,
        monthIndex: Int
    ): MonthlyDashboardSnapshot {
        val ymKey = formatYearMonthKey(year, monthIndex)
        val monthLabel = formatMarathiMonthYear(year, monthIndex)
        val memberMap = members.associateBy { it.id }
        val memberOrderIndex = members.mapIndexed { idx, m -> m.id to idx }.toMap()
        val finMap = memberFinancials.associateBy { it.memberId }

        // Single-pass Calendar reuse to compute yearMonthKey once per transaction
        val reusableCal = Calendar.getInstance()
        val monthTx = ArrayList<TransactionEntity>()
        val priorTx = ArrayList<TransactionEntity>()
        val repaidByLoanUpToYm = HashMap<String, Double>()
        val txTypeById = HashMap<String, TransactionType>(allTx.size)

        allTx.forEach { tx ->
            val type = parseTransactionType(tx.type)
            txTypeById[tx.id] = type
            val txYm = tx.billingYearMonth ?: run {
                reusableCal.timeInMillis = tx.dateMillis
                formatYearMonthKey(reusableCal.get(Calendar.YEAR), reusableCal.get(Calendar.MONTH))
            }
            if (txYm == ymKey) {
                monthTx.add(tx)
            } else if (txYm < ymKey) {
                priorTx.add(tx)
            }
            if (txYm <= ymKey && type == TransactionType.LOAN_REPAYMENT && !tx.loanId.isNullOrBlank()) {
                repaidByLoanUpToYm[tx.loanId] = (repaidByLoanUpToYm[tx.loanId] ?: 0.0) + tx.amount
            }
        }

        val monthTxByMember = monthTx.groupBy { it.memberId }
        val monthTxByLoan = monthTx.filter { !it.loanId.isNullOrBlank() }.groupBy { it.loanId!! }

        val daysLate = computeDaysLateForMonth(year, monthIndex, group.dueDayOfMonth)
        val autoFine = (daysLate * group.dailyFineAmount).coerceAtLeast(0.0)
        val dueDateLabel = formatDueDateForMonth(year, monthIndex, group.dueDayOfMonth)

        // Monthly Saving: Pending vs Paid (O(M + T_m))
        val pendingSavings = mutableListOf<PendingSavingRow>()
        val paidSavings = mutableListOf<PaidSavingRow>()
        members.forEach { member ->
            val mMonthTx = monthTxByMember[member.id].orEmpty()
            var savingSum = 0.0
            var savingCount = 0
            var savingFineSum = 0.0
            var maxDate = 0L
            mMonthTx.forEach { tx ->
                when (txTypeById[tx.id]) {
                    TransactionType.MONTHLY_SAVING -> {
                        savingSum += tx.amount
                        savingCount++
                        if (tx.dateMillis > maxDate) maxDate = tx.dateMillis
                    }
                    TransactionType.LATE_FEE -> if (tx.loanId == null) savingFineSum += tx.amount
                    else -> Unit
                }
            }
            if (savingCount > 0) {
                paidSavings += PaidSavingRow(
                    memberId = member.id,
                    memberName = member.name,
                    amountPaid = savingSum,
                    finePaid = savingFineSum,
                    dateMillis = maxDate
                )
            } else {
                pendingSavings += PendingSavingRow(
                    memberId = member.id,
                    memberName = member.name,
                    expectedAmount = group.monthlySavingAmount,
                    calculatedFine = autoFine,
                    daysLate = daysLate
                )
            }
        }

        // Active Loan Accounts (supports multiple loans at 1%, 2%, etc. per member)
        val activeLoansEntities = loanAccounts.filter {
            it.status == LoanAccountEntity.STATUS_ACTIVE && it.remainingPrincipal > 0.01
        }
        val activeLoanItems = activeLoansEntities.mapNotNull { loan ->
            val mName = memberMap[loan.memberId]?.name ?: return@mapNotNull null
            val isHalfMonth = LoanInterestCalculator.isHalfMonthDisbursement(loan.disbursedAtMillis, ymKey)
            val expectedInt = LoanInterestCalculator.calculateExpectedInterestForMonth(
                remainingPrincipal = loan.remainingPrincipal,
                interestRatePercent = loan.interestRatePercent,
                disbursedAtMillis = loan.disbursedAtMillis,
                targetYearMonthKey = ymKey
            )
            ActiveLoanItem(
                loanId = loan.id,
                memberId = loan.memberId,
                memberName = mName,
                originalPrincipal = loan.principalAmount,
                remainingPrincipal = loan.remainingPrincipal,
                interestRatePercent = loan.interestRatePercent,
                expectedMonthlyInterest = expectedInt,
                disbursedAtMillis = loan.disbursedAtMillis,
                dueDateLabel = dueDateLabel,
                isHalfMonthInterestApplied = isHalfMonth
            )
        }.sortedWith(compareBy({ memberOrderIndex[it.memberId] ?: Int.MAX_VALUE }, { it.interestRatePercent }))
        val activeLoanSumByMember = activeLoanItems.groupBy { it.memberId }
            .mapValues { (_, list) -> list.sumOf { it.remainingPrincipal } }

        // Monthly Loan EMI: Pending vs Paid (O(L + T_m))
        val monthEndMillis = endOfMonthMillis(year, monthIndex)
        val pendingEmis = mutableListOf<PendingEmiRow>()
        val paidEmis = mutableListOf<PaidEmiRow>()

        val emiEligibleLoans = loanAccounts.filter { loan ->
            if (loan.disbursedAtMillis > monthEndMillis) return@filter false
            if (loan.status == LoanAccountEntity.STATUS_ACTIVE && loan.remainingPrincipal > 0.01) return@filter true
            val lMonth = monthTxByLoan[loan.id].orEmpty()
            lMonth.any { tx ->
                val t = txTypeById[tx.id]
                t == TransactionType.LOAN_REPAYMENT || t == TransactionType.LOAN_INTEREST
            }
        }.sortedWith(compareBy({ memberOrderIndex[it.memberId] ?: Int.MAX_VALUE }, { it.interestRatePercent }))

        emiEligibleLoans.forEach { loan ->
            val mName = memberMap[loan.memberId]?.name ?: return@forEach
            val lMonthTx = monthTxByLoan[loan.id].orEmpty()
            var repaySum = 0.0
            var intSum = 0.0
            var fineSum = 0.0
            var maxDate = 0L
            lMonthTx.forEach { tx ->
                when (txTypeById[tx.id]) {
                    TransactionType.LOAN_REPAYMENT -> repaySum += tx.amount
                    TransactionType.LOAN_INTEREST -> intSum += tx.amount
                    TransactionType.LATE_FEE -> fineSum += tx.amount
                    else -> Unit
                }
                if (tx.dateMillis > maxDate) maxDate = tx.dateMillis
            }
            if (repaySum > 0.0 || intSum > 0.0) {
                val repaidUpToYm = repaidByLoanUpToYm[loan.id] ?: 0.0
                val remainingAfter = (loan.principalAmount - repaidUpToYm).coerceAtLeast(0.0)
                paidEmis += PaidEmiRow(
                    loanId = loan.id,
                    memberId = loan.memberId,
                    memberName = mName,
                    principalPaid = repaySum,
                    interestPaid = intSum,
                    finePaid = fineSum,
                    interestRatePercent = loan.interestRatePercent,
                    dateMillis = maxDate,
                    remainingLoanAfterPayment = if (remainingAfter <= 0.01) 0.0 else remainingAfter
                )
            } else if (loan.remainingPrincipal > 0.01) {
                val isHalfMonth = LoanInterestCalculator.isHalfMonthDisbursement(loan.disbursedAtMillis, ymKey)
                val expectedInt = LoanInterestCalculator.calculateExpectedInterestForMonth(
                    remainingPrincipal = loan.remainingPrincipal,
                    interestRatePercent = loan.interestRatePercent,
                    disbursedAtMillis = loan.disbursedAtMillis,
                    targetYearMonthKey = ymKey
                )
                pendingEmis += PendingEmiRow(
                    loanId = loan.id,
                    memberId = loan.memberId,
                    memberName = mName,
                    remainingLoan = loan.remainingPrincipal,
                    interestRatePercent = loan.interestRatePercent,
                    expectedInterest = expectedInt,
                    calculatedFine = autoFine,
                    daysLate = daysLate,
                    isHalfMonthInterestApplied = isHalfMonth
                )
            }
        }

        // Monthly summary tiles & dedicated lists (includes external interest in expense/income!)
        val monthlyDisbursedTx = monthTx
            .filter { txTypeById[it.id] == TransactionType.LOAN_DISBURSED }
            .sortedBy { it.dateMillis }
        val monthlyExpenseTx = monthTx
            .filter {
                val t = txTypeById[it.id]
                t == TransactionType.OTHER_EXPENSE || t == TransactionType.BANK_INTEREST_PAID
            }
            .sortedBy { it.dateMillis }
        val monthlyIncomeTx = monthTx
            .filter {
                val t = txTypeById[it.id]
                t == TransactionType.OTHER_INCOME ||
                    t == TransactionType.BANK_INTEREST_RECEIVED ||
                    t == TransactionType.EXTERNAL_INVESTMENT_INTEREST
            }
            .sortedBy { it.dateMillis }

        val loanById = loanAccounts.associateBy { it.id }
        val monthlyDisbursementItems = monthlyDisbursedTx.map { tx ->
            val mName = tx.memberId?.let { memberMap[it]?.name }.orEmpty().ifBlank { MarathiBankingStrings.noMemberSelected }
            val rate = tx.interestRatePercent
                ?: tx.loanId?.let { loanById[it]?.interestRatePercent }
                ?: group.interestRatePercent
            MonthlyDisbursementRow(
                id = tx.id,
                memberId = tx.memberId.orEmpty(),
                memberName = mName,
                amount = tx.amount,
                interestRatePercent = rate,
                dateMillis = tx.dateMillis,
                note = tx.note
            )
        }
        val monthlyExpenseItems = monthlyExpenseTx.map { tx ->
            val t = txTypeById[tx.id] ?: TransactionType.OTHER_EXPENSE
            MonthlyLedgerItemRow(
                id = tx.id,
                title = tx.note.ifBlank { MarathiBankingStrings.transactionTypeLabel(t) },
                amount = tx.amount,
                dateMillis = tx.dateMillis
            )
        }
        val monthlyIncomeItems = monthlyIncomeTx.map { tx ->
            val t = txTypeById[tx.id] ?: TransactionType.OTHER_INCOME
            MonthlyLedgerItemRow(
                id = tx.id,
                title = tx.note.ifBlank { MarathiBankingStrings.transactionTypeLabel(t) },
                amount = tx.amount,
                dateMillis = tx.dateMillis
            )
        }

        // Monthly Fund Flow Statement (exact reconciliation with totalLiquidFunds)
        val openingLiquidBalance = computeSummary(priorTx).totalLiquidFunds
        val monthSummary = computeSummary(monthTx)
        val monthlySavingsInflow = monthSummary.totalSavings + monthSummary.totalExtraSavings
        val monthlyPrincipalInflow = monthSummary.totalLoanRepayments
        val monthlyInterestInflow = monthSummary.totalInterestEarned
        val monthlyFineInflow = monthSummary.totalLateFees
        val monthlyOtherInflow = monthSummary.totalOtherIncome +
            monthSummary.totalBankInterestReceived +
            monthSummary.totalExternalBorrowing +
            monthSummary.totalExternalInvestmentReturned +
            monthSummary.totalExternalInvestmentInterest
        val monthlyTotalInflow = monthSummary.totalInflow
        val totalAvailableFunds = openingLiquidBalance + monthlyTotalInflow
        val monthlyDisbursedSum = monthSummary.totalLoansDisbursed
        val monthlyOtherOutflow = monthSummary.totalOtherExpenses +
            monthSummary.totalSavingRefunds +
            monthSummary.totalBankLoanRepayments +
            monthSummary.totalBankInterestPaid +
            monthSummary.totalExternalInvestmentDisbursed
        val monthlyTotalOutflow = monthSummary.totalOutflow
        val closingLiquidBalance = totalAvailableFunds - monthlyTotalOutflow

        // External Borrowings & Investments
        val activeExtBorrowings = externalBorrowings.filter {
            it.status == ExternalBorrowingEntity.STATUS_ACTIVE && it.remainingPrincipal > 0.01
        }
        val activeExtInvestments = externalInvestments.filter {
            it.status == ExternalInvestmentEntity.STATUS_ACTIVE && it.remainingPrincipal > 0.01
        }
        val totalExtBorrowBalance = activeExtBorrowings.sumOf { it.remainingPrincipal }
        val totalExtInvestBalance = if (activeExtInvestments.isNotEmpty()) {
            activeExtInvestments.sumOf { it.remainingPrincipal }
        } else {
            overallSummary.outstandingExternalInvestments
        }

        // Group corpus (includes External Investments per confirmed decision Q3) & per-member share
        val totalActiveLoansAmt = if (activeLoanItems.isNotEmpty()) {
            activeLoanItems.sumOf { it.remainingPrincipal }
        } else {
            overallSummary.outstandingLoans
        }
        val availableBalance = overallSummary.totalLiquidFunds
        val totalCorpus = availableBalance + totalActiveLoansAmt + totalExtInvestBalance
        val perMemberShare = if (members.isNotEmpty()) totalCorpus / members.size else 0.0

        // Pending Loan Requests
        val pendingRequests = loanRequests
            .filter { it.status == LoanRequestEntity.STATUS_PENDING }
            .mapNotNull { req ->
                val mName = memberMap[req.memberId]?.name ?: return@mapNotNull null
                PendingLoanRequestItem(
                    requestId = req.id,
                    memberId = req.memberId,
                    memberName = mName,
                    requestedAmount = req.requestedAmount,
                    interestRatePercent = req.interestRatePercent,
                    requestedAtMillis = req.requestedAtMillis,
                    note = req.note
                )
            }

        // Loan Risk Meter per Member (vs Per-Member Share)
        val riskRows = members.map { member ->
            val fromAccounts = activeLoanSumByMember[member.id] ?: 0.0
            val memberLoan = if (fromAccounts > 0.0) {
                fromAccounts
            } else {
                finMap[member.id]?.activeLoanBalance ?: 0.0
            }
            val percent = if (perMemberShare > 0.0) {
                (memberLoan / perMemberShare) * 100.0
            } else if (memberLoan > 0.0) {
                100.0
            } else {
                0.0
            }
            val level = when {
                percent > 100.0 -> LoanRiskLevel.HIGH
                percent > 80.0 -> LoanRiskLevel.MODERATE
                else -> LoanRiskLevel.NONE
            }
            MemberLoanRiskRow(
                memberId = member.id,
                memberName = member.name,
                totalActiveLoan = memberLoan,
                riskPercent = percent,
                riskLevel = level
            )
        }

        return MonthlyDashboardSnapshot(
            year = year,
            monthIndex = monthIndex,
            yearMonthKey = ymKey,
            marathiMonthYearLabel = monthLabel,
            totalGroupCorpus = totalCorpus,
            perMemberShare = perMemberShare,
            availableBalance = availableBalance,
            totalActiveLoansAmount = totalActiveLoansAmt,
            activeLoansCount = activeLoanItems.size,
            monthlyDisbursedAmount = monthlyDisbursedSum,
            monthlyDisbursedCount = monthlyDisbursedTx.size,
            monthlyExpenseAmount = monthlyExpenseTx.sumOf { it.amount },
            monthlyExpenseCount = monthlyExpenseTx.size,
            monthlyIncomeAmount = monthlyIncomeTx.sumOf { it.amount },
            monthlyIncomeCount = monthlyIncomeTx.size,
            openingLiquidBalance = openingLiquidBalance,
            monthlySavingsInflow = monthlySavingsInflow,
            monthlyPrincipalInflow = monthlyPrincipalInflow,
            monthlyInterestInflow = monthlyInterestInflow,
            monthlyFineInflow = monthlyFineInflow,
            monthlyOtherInflow = monthlyOtherInflow,
            monthlyTotalInflow = monthlyTotalInflow,
            totalAvailableFunds = totalAvailableFunds,
            monthlyOtherOutflow = monthlyOtherOutflow,
            monthlyTotalOutflow = monthlyTotalOutflow,
            closingLiquidBalance = closingLiquidBalance,
            monthlyDisbursementItems = monthlyDisbursementItems,
            monthlyExpenseItems = monthlyExpenseItems,
            monthlyIncomeItems = monthlyIncomeItems,
            pendingSavings = pendingSavings,
            paidSavings = paidSavings,
            pendingEmis = pendingEmis,
            paidEmis = paidEmis,
            allActiveLoans = activeLoanItems,
            pendingLoanRequests = pendingRequests,
            riskRows = riskRows,
            totalExternalBorrowingBalance = totalExtBorrowBalance,
            activeExternalBorrowingsCount = activeExtBorrowings.size,
            totalExternalInvestmentBalance = totalExtInvestBalance,
            activeExternalInvestmentsCount = activeExtInvestments.size,
            monthlyExternalInvestmentInterestInflow = monthSummary.totalExternalInvestmentInterest,
            monthlyExternalBorrowingInterestOutflow = monthSummary.totalBankInterestPaid
        )
    }

    private fun computeDaysLateForMonth(year: Int, monthIndex: Int, dueDay: Int): Int {
        val safeDueDay = dueDay.coerceIn(1, 28)
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val due = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthIndex)
            set(Calendar.DAY_OF_MONTH, safeDueDay)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diffMillis = today.timeInMillis - due.timeInMillis
        if (diffMillis <= 0L) return 0
        val days = (diffMillis / 86_400_000L).toInt()
        return days.coerceIn(0, 365)
    }

    private fun endOfMonthMillis(year: Int, monthIndex: Int): Long {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthIndex)
            set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis
    }

    private fun resolveDateMillisForMonth(yearMonthKey: String, dueDay: Int): Long {
        if (yearMonthKey == currentYearMonthKey()) return System.currentTimeMillis()
        val parts = yearMonthKey.split("-")
        val y = parts.getOrNull(0)?.toIntOrNull() ?: return System.currentTimeMillis()
        val m = (parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, y)
            set(Calendar.MONTH, m.coerceIn(0, 11))
            val maxDay = getActualMaximum(Calendar.DAY_OF_MONTH)
            set(Calendar.DAY_OF_MONTH, dueDay.coerceIn(1, maxDay))
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun computeBatchEntryRows(
        group: SavingGroupEntity,
        members: List<MemberEntity>,
        allTx: List<TransactionEntity>,
        loanAccounts: List<LoanAccountEntity>,
        yearMonthKey: String
    ): List<MonthlyBatchMemberRow> {
        val monthTx = allTx.filter { tx ->
            (tx.billingYearMonth ?: yearMonthFromMillis(tx.dateMillis)) == yearMonthKey
        }
        return members.map { member ->
            val mMonthTx = monthTx.filter { it.memberId == member.id }
            val existingSaving = mMonthTx
                .filter { parseTransactionType(it.type) == TransactionType.MONTHLY_SAVING }
                .sumOf { it.amount }
            val existingPrincipal = mMonthTx
                .filter { parseTransactionType(it.type) == TransactionType.LOAN_REPAYMENT }
                .sumOf { it.amount }
            val existingInterest = mMonthTx
                .filter { parseTransactionType(it.type) == TransactionType.LOAN_INTEREST }
                .sumOf { it.amount }
            val existingFine = mMonthTx
                .filter { parseTransactionType(it.type) == TransactionType.LATE_FEE }
                .sumOf { it.amount }
            val hasExisting = existingSaving > 0.0 ||
                existingPrincipal > 0.0 ||
                existingInterest > 0.0 ||
                existingFine > 0.0

            val activeLoans = loanAccounts.filter {
                it.memberId == member.id &&
                    it.status == LoanAccountEntity.STATUS_ACTIVE &&
                    it.remainingPrincipal > 0.01
            }
            val primaryLoan = activeLoans.firstOrNull()
                ?: mMonthTx.firstNotNullOfOrNull { tx ->
                    tx.loanId?.let { lid -> loanAccounts.firstOrNull { it.id == lid } }
                }
            val totalRemaining = activeLoans.sumOf { it.remainingPrincipal }
            val hasHalfMonthLoan = activeLoans.any {
                LoanInterestCalculator.isHalfMonthDisbursement(it.disbursedAtMillis, yearMonthKey)
            }
            val suggestedInterest = activeLoans.sumOf {
                LoanInterestCalculator.calculateExpectedInterestForMonth(
                    remainingPrincipal = it.remainingPrincipal,
                    interestRatePercent = it.interestRatePercent,
                    disbursedAtMillis = it.disbursedAtMillis,
                    targetYearMonthKey = yearMonthKey
                )
            }

            MonthlyBatchMemberRow(
                memberId = member.id,
                memberName = member.name,
                activeLoanId = primaryLoan?.id,
                activeLoanRemaining = totalRemaining,
                activeLoanRatePercent = primaryLoan?.interestRatePercent ?: group.interestRatePercent,
                suggestedMonthlyInterest = suggestedInterest,
                savingAmount = if (hasExisting) existingSaving else group.monthlySavingAmount,
                principalPaid = existingPrincipal,
                interestPaid = if (hasExisting) existingInterest else suggestedInterest,
                finePaid = existingFine,
                hasExistingMonthEntry = hasExisting,
                isHalfMonthInterestApplied = hasHalfMonthLoan
            )
        }
    }

    private fun computeSummary(transactions: List<TransactionEntity>): PeriodSummary {
        var savings = 0.0
        var extraSavings = 0.0
        var savingRefunds = 0.0
        var loansDisbursed = 0.0
        var loanRepayments = 0.0
        var interestEarned = 0.0
        var lateFees = 0.0
        var bankDeposits = 0.0
        var bankWithdrawals = 0.0
        var bankLoanRepayments = 0.0
        var bankInterestReceived = 0.0
        var bankInterestPaid = 0.0
        var otherExpenses = 0.0
        var otherIncome = 0.0
        var externalBorrowing = 0.0
        var externalInvestmentDisbursed = 0.0
        var externalInvestmentReturned = 0.0
        var externalInvestmentInterest = 0.0

        transactions.forEach { tx ->
            when (parseTransactionType(tx.type)) {
                TransactionType.MONTHLY_SAVING -> savings += tx.amount
                TransactionType.EXTRA_SAVING -> extraSavings += tx.amount
                TransactionType.SAVING_REFUND -> savingRefunds += tx.amount
                TransactionType.LOAN_DISBURSED -> loansDisbursed += tx.amount
                TransactionType.LOAN_REPAYMENT -> loanRepayments += tx.amount
                TransactionType.LOAN_INTEREST -> interestEarned += tx.amount
                TransactionType.LATE_FEE -> lateFees += tx.amount
                TransactionType.BANK_DEPOSIT -> bankDeposits += tx.amount
                TransactionType.BANK_WITHDRAWAL -> bankWithdrawals += tx.amount
                TransactionType.BANK_LOAN_REPAYMENT -> bankLoanRepayments += tx.amount
                TransactionType.BANK_INTEREST_RECEIVED -> bankInterestReceived += tx.amount
                TransactionType.BANK_INTEREST_PAID -> bankInterestPaid += tx.amount
                TransactionType.OTHER_EXPENSE -> otherExpenses += tx.amount
                TransactionType.OTHER_INCOME -> otherIncome += tx.amount
                TransactionType.EXTERNAL_BORROWING -> externalBorrowing += tx.amount
                TransactionType.EXTERNAL_INVESTMENT_DISBURSED -> externalInvestmentDisbursed += tx.amount
                TransactionType.EXTERNAL_INVESTMENT_PRINCIPAL_RETURN -> externalInvestmentReturned += tx.amount
                TransactionType.EXTERNAL_INVESTMENT_INTEREST -> externalInvestmentInterest += tx.amount
            }
        }
        return PeriodSummary(
            totalSavings = savings,
            totalExtraSavings = extraSavings,
            totalSavingRefunds = savingRefunds,
            totalLoansDisbursed = loansDisbursed,
            totalLoanRepayments = loanRepayments,
            totalInterestEarned = interestEarned,
            totalLateFees = lateFees,
            totalBankDeposits = bankDeposits,
            totalBankWithdrawals = bankWithdrawals,
            totalBankLoanRepayments = bankLoanRepayments,
            totalBankInterestReceived = bankInterestReceived,
            totalBankInterestPaid = bankInterestPaid,
            totalOtherExpenses = otherExpenses,
            totalOtherIncome = otherIncome,
            totalExternalBorrowing = externalBorrowing,
            totalExternalInvestmentDisbursed = externalInvestmentDisbursed,
            totalExternalInvestmentReturned = externalInvestmentReturned,
            totalExternalInvestmentInterest = externalInvestmentInterest,
            transactionCount = transactions.size
        )
    }

    private fun periodStartMillis(period: PeriodFilter): Long? {
        if (period == PeriodFilter.ALL_TIME) return null
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        when (period) {
            PeriodFilter.THIS_MONTH -> cal.set(Calendar.DAY_OF_MONTH, 1)
            PeriodFilter.LAST_3_MONTHS -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.add(Calendar.MONTH, -2)
            }
            PeriodFilter.THIS_YEAR -> {
                cal.set(Calendar.MONTH, Calendar.JANUARY)
                cal.set(Calendar.DAY_OF_MONTH, 1)
            }
            PeriodFilter.ALL_TIME -> return null
        }
        return cal.timeInMillis
    }

    private data class GroupLedgerData(
        val group: SavingGroupEntity?,
        val members: List<MemberEntity>,
        val transactions: List<TransactionEntity>,
        val loanAccounts: List<LoanAccountEntity>,
        val loanRequests: List<LoanRequestEntity>
    )

    private data class MonthSelectionParams(
        val year: Int,
        val monthIndex: Int,
        val selectedMemberForLoanViewId: String?
    )

    private data class TxFilterParams(
        val period: PeriodFilter,
        val category: TransactionType?,
        val query: String
    )

    private data class ComputedLedgerSnapshot(
        val ledger: GroupLedgerData,
        val externalBorrowings: List<ExternalBorrowingEntity>,
        val externalInvestments: List<ExternalInvestmentEntity>,
        val memberMap: Map<String, MemberEntity>,
        val memberFinancials: List<MemberFinancials>,
        val overallSummary: PeriodSummary,
        val monthlyDashboard: MonthlyDashboardSnapshot,
        val batchEntryRows: List<MonthlyBatchMemberRow>,
        val requestedSelectedMemberId: String?
    )

    private data class CloudStatusSnapshot(
        val isSyncing: Boolean,
        val hasPendingLocalSync: Boolean,
        val syncVersion: Long,
        val lastSyncedMillis: Long,
        val error: String?,
        val establishmentDateMillis: Long?
    )

    private data class AuthAndNoticesSnapshot(
        val loggedInOfficer: OfficerRole?,
        val isElevatedSession: Boolean,
        val loggedInMemberId: String?,
        val hasPresidentPassword: Boolean,
        val hasSecretaryPassword: Boolean,
        val notices: List<GroupNoticeEntity>,
        val cloudStatus: CloudStatusSnapshot
    )

    private data class AdminStateSnapshot(
        val hasSuperAdminPinConfigured: Boolean,
        val isSuperAdminUnlocked: Boolean,
        val adminRegisteredGroups: List<SavingGroupEntity>,
        val isAdminBusy: Boolean
    )

    private data class MultiGroupAndAdminSnapshot(
        val isBootstrapping: Boolean,
        val searchedGroupPreview: GroupSearchPreview?,
        val isSearchingGroup: Boolean,
        val groupSearchError: String?,
        val admin: AdminStateSnapshot
    )

    private fun currentSelectedYearMonthKey(): String {
        val (year, monthIndex) = _selectedYearMonth.value
        return formatYearMonthKey(year, monthIndex)
    }

    companion object {
        const val MAX_MEMBERS_PER_GROUP = 24
        private const val MIN_PASSWORD_LENGTH = 4
        private const val MAX_FAILED_ATTEMPTS = 5
        private const val LOCKOUT_DURATION_MS = 30_000L
        private const val MANUAL_SYNC_COOLDOWN_MS = 5_000L
        private const val APP_OPEN_SYNC_MIN_INTERVAL_MS = 180_000L
        private const val PERIODIC_LOCAL_PUSH_INTERVAL_MS = 120_000L

        private val MARATHI_MONTHS = listOf(
            "जानेवारी", "फेब्रुवारी", "मार्च", "एप्रिल", "मे", "जून",
            "जुलै", "ऑगस्ट", "सप्टेंबर", "ऑक्टोबर", "नोव्हेंबर", "डिसेंबर"
        )

        fun formatYearMonthKey(year: Int, monthIndex: Int): String =
            String.format(Locale.US, "%04d-%02d", year, (monthIndex + 1).coerceIn(1, 12))

        fun yearMonthFromMillis(millis: Long): String {
            val cal = Calendar.getInstance().apply { timeInMillis = millis }
            return formatYearMonthKey(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH))
        }

        fun formatMarathiMonthYear(year: Int, monthIndex: Int): String {
            val mName = MARATHI_MONTHS.getOrElse(monthIndex.coerceIn(0, 11)) { "जानेवारी" }
            return "$mName $year"
        }

        fun formatMarathiMonthYearFromKey(yearMonthKey: String): String {
            val parts = yearMonthKey.split("-")
            if (parts.size != 2) return yearMonthKey
            val y = parts[0].toIntOrNull() ?: return yearMonthKey
            val m = (parts[1].toIntOrNull() ?: 1) - 1
            return formatMarathiMonthYear(y, m)
        }

        fun formatDueDateForMonth(year: Int, monthIndex: Int, dueDay: Int): String {
            val safeDay = dueDay.coerceIn(1, 28)
            return String.format(Locale.US, "%02d-%02d-%04d", safeDay, monthIndex + 1, year)
        }

        fun formatRate(rate: Double): String {
            return if (rate % 1.0 == 0.0) "${rate.toInt()}%" else "$rate%"
        }

        fun parseTransactionType(raw: String): TransactionType =
            runCatching { TransactionType.valueOf(raw) }.getOrDefault(TransactionType.MONTHLY_SAVING)

        fun parseMemberRole(raw: String): MemberRole {
            if (raw.equals("TREASURER", ignoreCase = true)) return MemberRole.MEMBER
            return runCatching { MemberRole.valueOf(raw) }.getOrDefault(MemberRole.MEMBER)
        }

        fun memberRolePriority(rawRole: String): Int = when (parseMemberRole(rawRole)) {
            MemberRole.PRESIDENT -> 0
            MemberRole.SECRETARY -> 1
            MemberRole.TREASURER, MemberRole.MEMBER -> 2
        }

        fun sortMembersCanonically(members: List<MemberEntity>): List<MemberEntity> =
            members.sortedWith(
                compareBy<MemberEntity>(
                    { memberRolePriority(it.role) },
                    { it.joinedAt },
                    { it.id }
                )
            )

        fun factory(
            repository: BachatGatRepository,
            preferences: UserPreferencesRepository,
            cloudSync: HostKarleCloudSyncRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return BachatGatViewModel(
                    repository = repository,
                    preferences = preferences,
                    cloudSync = cloudSync
                ) as T
            }
        }
    }
}
