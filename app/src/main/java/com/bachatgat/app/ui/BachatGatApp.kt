package com.bachatgat.app.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bachatgat.app.BuildConfig
import com.bachatgat.app.R
import com.bachatgat.app.update.PlayUpdateUiState
import kotlinx.coroutines.launch
import com.bachatgat.app.data.local.TransactionEntity
import com.bachatgat.app.data.model.DashboardDetailPage
import com.bachatgat.app.data.model.DashboardMode
import com.bachatgat.app.data.model.MasterRegisterSnapshot
import com.bachatgat.app.data.model.MemberFinancials
import com.bachatgat.app.data.model.MemberRole
import com.bachatgat.app.data.model.OfficerRole
import com.bachatgat.app.data.model.PendingEmiRow
import com.bachatgat.app.data.model.PendingSavingRow
import com.bachatgat.app.ui.components.BrandTopHeader
import com.bachatgat.app.ui.components.GoldenGlowLogoBadge
import com.bachatgat.app.ui.components.OfficerPinUnlockDialog
import com.bachatgat.app.ui.components.OfficerSetPinDialog
import com.bachatgat.app.ui.i18n.LocalAppStrings
import com.bachatgat.app.ui.i18n.MarathiBankingStrings
import com.bachatgat.app.ui.screens.AboutUsScreen
import com.bachatgat.app.ui.screens.AddNoticeDialog
import com.bachatgat.app.ui.screens.AllActiveLoansScreen
import com.bachatgat.app.ui.screens.BorrowFundsDialog
import com.bachatgat.app.ui.screens.ChangePasswordDialog
import com.bachatgat.app.ui.screens.CollectEmiDialog
import com.bachatgat.app.ui.screens.CollectSavingDialog
import com.bachatgat.app.ui.screens.ConfirmDeleteDialog
import com.bachatgat.app.ui.screens.ConsolidatedOpeningScreen
import com.bachatgat.app.ui.screens.ContactUsScreen
import com.bachatgat.app.ui.screens.DeleteMemberWithReasonDialog
import com.bachatgat.app.ui.screens.DisburseLoanDialog
import com.bachatgat.app.ui.screens.ExternalBorrowingsScreen
import com.bachatgat.app.ui.screens.ExternalInvestmentsScreen
import com.bachatgat.app.ui.screens.GovtSchemesScreen
import com.bachatgat.app.ui.screens.GroupFormDialog
import com.bachatgat.app.ui.screens.GroupLoginScreen
import com.bachatgat.app.ui.screens.GroupRulesNoticesScreen
import com.bachatgat.app.ui.screens.GroupsToolsScreen
import com.bachatgat.app.ui.screens.LoanRequestRiskScreen
import com.bachatgat.app.ui.screens.MasterRegisterScreen
import com.bachatgat.app.ui.screens.MemberFormDialog
import com.bachatgat.app.ui.screens.MemberLoanDetailScreen
import com.bachatgat.app.ui.screens.MemberPassbookSheet
import com.bachatgat.app.data.export.MonthlyWhatsAppFormatter
import com.bachatgat.app.ui.screens.MembersScreen
import com.bachatgat.app.ui.screens.MonthlyDisbursementsScreen
import com.bachatgat.app.ui.screens.MonthlyOtherLedgerScreen
import com.bachatgat.app.ui.screens.MonthlyReportScreen
import com.bachatgat.app.ui.screens.OfficerAccountDialog
import com.bachatgat.app.ui.screens.OfficerAuthDialog
import com.bachatgat.app.ui.screens.PendingEmiScreen
import com.bachatgat.app.ui.screens.PendingSavingsScreen
import com.bachatgat.app.ui.screens.SummaryScreen
import com.bachatgat.app.ui.screens.SuperAdminScreen
import com.bachatgat.app.ui.screens.TransactionFormDialog
import com.bachatgat.app.ui.screens.TransactionsScreen
import com.bachatgat.app.ui.theme.FreshBlueLightContainer
import com.bachatgat.app.ui.theme.FreshBluePrimary
import com.bachatgat.app.ui.theme.FreshGreenAccent
import com.bachatgat.app.ui.theme.FreshOrangeSecondary
import com.bachatgat.app.ui.theme.FreshSkyBlue
import com.bachatgat.app.ui.theme.FreshSkyContainer
import com.bachatgat.app.ui.theme.GoldenGlowCore
import com.bachatgat.app.ui.theme.PureWhiteSurface
import com.bachatgat.app.ui.theme.RoyalMaroonAccent
import com.bachatgat.app.ui.theme.SoftGoldBorder
import com.bachatgat.app.ui.theme.SoftGoldChampagne
import com.bachatgat.app.ui.theme.WarmGoldAccent
import com.bachatgat.app.ui.theme.WarmWhiteGoldenBg
import com.bachatgat.app.ui.viewmodel.BachatGatViewModel
import com.bachatgat.app.ui.viewmodel.OfficerAuthResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class MainTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    SUMMARY(Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    MEMBERS(Icons.Filled.Groups, Icons.Outlined.Groups),
    TRANSACTIONS(Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    REGISTER(Icons.Filled.TableChart, Icons.Outlined.TableChart),
    TOOLS(Icons.Filled.Tune, Icons.Outlined.Tune)
}

@Composable
fun BachatGatApp(
    viewModel: BachatGatViewModel,
    playUpdateState: PlayUpdateUiState = PlayUpdateUiState(),
    onTriggerInAppUpdate: () -> Unit = {},
    onCheckForUpdateClick: ((String) -> Unit) -> Unit = {},
    onCompleteFlexibleUpdate: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isSavingBatch by viewModel.isSavingBatch.collectAsStateWithLifecycle()
    val remoteAppConfig by viewModel.remoteAppConfig.collectAsStateWithLifecycle()
    val dismissedAnnouncementTs by viewModel.dismissedAnnouncementTs.collectAsStateWithLifecycle()
    val strings = MarathiBankingStrings
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val appScope = rememberCoroutineScope()

    var currentTab by remember { mutableStateOf(MainTab.SUMMARY) }
    var dashboardMode by remember { mutableStateOf(DashboardMode.VIEW_INFO) }
    var activeDetailPage by remember { mutableStateOf<DashboardDetailPage?>(null) }
    var pendingEnterModeAfterLogin by remember { mutableStateOf(false) }

    // Modal states
    var showOfficerAuthDialog by remember { mutableStateOf(false) }
    var showOfficerPinUnlockDialog by remember { mutableStateOf(false) }
    var showSetPinDialog by remember { mutableStateOf(false) }
    var pinUnlockBiometricEnabled by remember { mutableStateOf(false) }
    var setPinInitialBiometric by remember { mutableStateOf(false) }
    var authDialogInitialRole by remember { mutableStateOf(OfficerRole.PRESIDENT) }
    var showOfficerAccountDialog by remember { mutableStateOf(false) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }

    var showGroupSettingsDialog by remember { mutableStateOf(false) }

    var showMemberDialog by remember { mutableStateOf(false) }
    var editingMember by remember { mutableStateOf<MemberFinancials?>(null) }
    var deletingMember by remember { mutableStateOf<MemberFinancials?>(null) }
    var inspectingMemberId by remember { mutableStateOf<String?>(null) }

    var showTransactionDialog by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var preselectedMemberId by remember { mutableStateOf<String?>(null) }
    var deletingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }

    // Specialized Dialogs
    var showDisburseLoanDialog by remember { mutableStateOf(false) }
    var showBorrowFundsDialog by remember { mutableStateOf(false) }
    var borrowPrefillAmount by remember { mutableStateOf(0.0) }
    var showCollectSavingDialog by remember { mutableStateOf(false) }
    var preselectedPendingSaving by remember { mutableStateOf<PendingSavingRow?>(null) }
    var showCollectEmiDialog by remember { mutableStateOf(false) }
    var preselectedPendingEmi by remember { mutableStateOf<PendingEmiRow?>(null) }
    var showAddNoticeDialog by remember { mutableStateOf(false) }

    fun openOfficerAuth(role: OfficerRole = OfficerRole.PRESIDENT, switchToEnterMode: Boolean = false) {
        authDialogInitialRole = role
        pendingEnterModeAfterLogin = switchToEnterMode
        val groupId = uiState.activeGroup?.id
        if (!groupId.isNullOrBlank()) {
            appScope.launch {
                val hasPin = viewModel.hasOfficerQuickPin(groupId, role)
                if (hasPin) {
                    pinUnlockBiometricEnabled = viewModel.isOfficerBiometricEnabled(groupId, role)
                    showOfficerPinUnlockDialog = true
                } else {
                    showOfficerAuthDialog = true
                }
            }
        } else {
            showOfficerAuthDialog = true
        }
    }

    // Reset officer-only tabs/screens automatically if officer logs out
    LaunchedEffect(uiState.canEdit) {
        if (!uiState.canEdit) {
            if (dashboardMode == DashboardMode.ENTER_DATA) {
                dashboardMode = DashboardMode.VIEW_INFO
            }
            if (currentTab == MainTab.TOOLS) {
                currentTab = MainTab.SUMMARY
            }
            if (activeDetailPage == DashboardDetailPage.CONSOLIDATED_OPENING) {
                activeDetailPage = null
            }
        }
    }

    var pendingMasterExportSnapshot by remember { mutableStateOf<MasterRegisterSnapshot?>(null) }

    // File launchers (SAF - zero storage permissions required)
    val exportPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) viewModel.exportPdfToUri(context, uri)
    }

    val exportMasterPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val snap = pendingMasterExportSnapshot
        if (uri != null && snap != null) {
            viewModel.exportMasterRegisterPdfToUri(context, uri, snap)
        }
        pendingMasterExportSnapshot = null
    }

    val exportMasterExcelLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.ms-excel")
    ) { uri ->
        val snap = pendingMasterExportSnapshot
        if (uri != null && snap != null) {
            viewModel.exportMasterRegisterExcelToUri(context, uri, snap)
        }
        pendingMasterExportSnapshot = null
    }

    val exportExcelLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.ms-excel")
    ) { uri ->
        if (uri != null) viewModel.exportExcelToUri(context, uri)
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportBackupToUri(context, uri)
    }

    val restoreBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.restoreBackupFromUri(context, uri)
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(playUpdateState.isUpdateDownloaded) {
        if (playUpdateState.isUpdateDownloaded) {
            val result = snackbarHostState.showSnackbar(
                message = "नवीन अपडेट डाउनलोड झाले आहे.",
                actionLabel = "रीस्टार्ट करा",
                duration = SnackbarDuration.Indefinite
            )
            if (result == SnackbarResult.ActionPerformed) {
                onCompleteFlexibleUpdate()
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) {
                viewModel.syncOnAppOpen()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    BackHandler(enabled = activeDetailPage == null && currentTab != MainTab.SUMMARY) {
        currentTab = MainTab.SUMMARY
    }

    fun suggestedFileBase(): String {
        val stamp = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
        val code = uiState.activeGroupCode.ifBlank { "group" }
        return "smartbachat_${code}_$stamp"
    }

    fun shareSmartBachatApp() {
        val groupCodePart = uiState.activeGroupCode.takeIf { it.isNotBlank() }?.let {
            "\nबचतगट कोड: $it"
        }.orEmpty()
        val msg = "*संचय समृद्धी* — बचत गटाच्या संपूर्ण डिजिटल हिशोबाचे अ‍ॅप!$groupCodePart\nसंपर्क व नवीन गट नोंदणीसाठी: padmakarshinde043@gmail.com"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, msg)
        }
        context.startActivity(Intent.createChooser(intent, strings.shareAppTitle))
    }

    fun triggerSharePdf() {
        viewModel.generateShareablePdf(context) { file ->
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, strings.sharePdf))
        }
    }

    fun triggerShareMasterRegisterPdf(snapshot: MasterRegisterSnapshot) {
        viewModel.generateShareableMasterRegisterPdf(context, snapshot) { file ->
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, strings.sharePdf))
        }
    }

    CompositionLocalProvider(LocalAppStrings provides strings) {
        Box(modifier = Modifier.fillMaxSize()) {
            val activeGroup = uiState.activeGroup
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = FreshBluePrimary)
                    }
                }

                uiState.isSuperAdminUnlocked -> {
                    BackHandler { viewModel.lockSuperAdminPanel() }
                    SuperAdminScreen(
                        uiState = uiState,
                        snackbarHostState = snackbarHostState,
                        onRefreshGroups = viewModel::loadAdminRegisteredGroups,
                        onRegisterGroup = { groupName, groupCode, startMonth, startYear, monthlySaving, regularRate, extraRate, presName, presPhone, presPwd, secName, secPhone, secPwd, onDone ->
                            viewModel.registerGroupAsSuperAdmin(
                                groupName = groupName,
                                groupCodeInput = groupCode,
                                startMonth = startMonth,
                                startYear = startYear,
                                monthlySaving = monthlySaving,
                                regularRate = regularRate,
                                extraRate = extraRate,
                                presidentName = presName,
                                presidentPhone = presPhone,
                                presidentCustomPassword = presPwd,
                                secretaryName = secName,
                                secretaryPhone = secPhone,
                                secretaryCustomPassword = secPwd,
                                onRegistered = onDone
                            )
                        },
                        onOpenGroup = viewModel::openGroupFromSuperAdmin,
                        onDeleteGroup = viewModel::deleteGroupFromSuperAdmin,
                        onResetGroupOpening = viewModel::resetGroupOpeningAsSuperAdmin,
                        onBackAndLock = viewModel::lockSuperAdminPanel,
                        remoteAppConfig = remoteAppConfig,
                        onSaveRemoteAppConfig = { cfg -> viewModel.saveRemoteAppConfig(cfg) }
                    )
                }

                activeGroup == null -> {
                    GroupLoginScreen(
                        uiState = uiState,
                        snackbarHostState = snackbarHostState,
                        onSearchGroup = { rawCode, onFound ->
                            viewModel.searchGroupByCode(rawCode) { _ -> onFound() }
                        },
                        onLoginMember = viewModel::loginAsMember,
                        onOpenSuperAdminDialog = viewModel::refreshAdminStatus,
                        onUnlockSuperAdminPin = viewModel::unlockOrCreateSuperAdminPin,
                        onShareApp = ::shareSmartBachatApp
                    )
                }

                else -> {
                val tabLabels = mapOf(
                    MainTab.SUMMARY to strings.summaryTab,
                    MainTab.MEMBERS to strings.membersNavLabel,
                    MainTab.TRANSACTIONS to strings.transactionsTab,
                    MainTab.REGISTER to strings.registerNavLabel,
                    MainTab.TOOLS to strings.toolsNavLabel
                )

                val visibleTabs = remember(uiState.canEdit) {
                    if (uiState.canEdit) {
                        MainTab.entries
                    } else {
                        MainTab.entries.filter { it != MainTab.TOOLS }
                    }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useNavRail = maxWidth >= 600.dp

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        if (useNavRail) {
                            NavigationRail(
                                containerColor = PureWhiteSurface,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .windowInsetsPadding(WindowInsets.safeDrawing)
                            ) {
                                Spacer(modifier = Modifier.height(16.dp))
                                visibleTabs.forEach { tab ->
                                    val selected = currentTab == tab && activeDetailPage == null
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = {
                                            activeDetailPage = null
                                            currentTab = tab
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tabLabels[tab]
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tabLabels[tab].orEmpty(),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = FreshBluePrimary,
                                            selectedTextColor = FreshBluePrimary,
                                            indicatorColor = FreshBlueLightContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }

                        Scaffold(
                            modifier = Modifier.weight(1f),
                            containerColor = MaterialTheme.colorScheme.background,
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            bottomBar = {
                                if (!useNavRail) {
                                    Surface(
                                        color = PureWhiteSurface,
                                        shadowElevation = 6.dp
                                    ) {
                                        Column {
                                            HorizontalDivider(color = SoftGoldBorder, thickness = 1.dp)
                                            NavigationBar(
                                                windowInsets = WindowInsets.navigationBars,
                                                containerColor = PureWhiteSurface,
                                                tonalElevation = 0.dp
                                            ) {
                                                visibleTabs.forEach { tab ->
                                                    val selected = currentTab == tab && activeDetailPage == null
                                                    NavigationBarItem(
                                                        selected = selected,
                                                        onClick = {
                                                            activeDetailPage = null
                                                            currentTab = tab
                                                        },
                                                        icon = {
                                                            Icon(
                                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                                contentDescription = tabLabels[tab],
                                                                modifier = Modifier.size(22.dp)
                                                            )
                                                        },
                                                        label = {
                                                            Text(
                                                                text = tabLabels[tab].orEmpty(),
                                                                fontSize = 10.5.sp,
                                                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                                                                maxLines = 1,
                                                                softWrap = false,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        },
                                                        colors = NavigationBarItemDefaults.colors(
                                                            selectedIconColor = FreshBluePrimary,
                                                            selectedTextColor = FreshBluePrimary,
                                                            indicatorColor = FreshBlueLightContainer,
                                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                                        ),
                                                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            },
                            floatingActionButton = {
                                if (uiState.canEdit && activeDetailPage == null && currentTab == MainTab.TRANSACTIONS) {
                                    ExtendedFloatingActionButton(
                                        onClick = {
                                            editingTransaction = null
                                            preselectedMemberId = null
                                            showTransactionDialog = true
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        icon = {
                                            Icon(
                                                imageVector = Icons.Outlined.Add,
                                                contentDescription = strings.addTransaction
                                            )
                                        },
                                        text = {
                                            Text(
                                                text = strings.addTransaction,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        },
                                        containerColor = FreshBluePrimary,
                                        contentColor = Color.White,
                                        modifier = Modifier.testTag("fab_add_transaction")
                                    )
                                }
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .widthIn(max = 840.dp)
                                        .statusBarsPadding()
                                ) {
                                    val memberHeaderLabel = uiState.loggedInMember?.let { m ->
                                        val roleEnum = runCatching { MemberRole.valueOf(m.role) }
                                            .getOrDefault(MemberRole.MEMBER)
                                        "${m.name} (${strings.roleLabel(roleEnum)})"
                                    } ?: uiState.loggedInOfficer?.let { off ->
                                        strings.officerRoleLabel(off)
                                    }
                                    BrandTopHeader(
                                        activeGroup = activeGroup,
                                        groupCode = activeGroup.id,
                                        loggedInMemberLabel = memberHeaderLabel,
                                        onLogoutClick = if (!uiState.canEdit) viewModel::switchGroupSession else null
                                    )

                                    when {
                                        activeDetailPage == DashboardDetailPage.MASTER_REGISTER -> MasterRegisterScreen(
                                            uiState = uiState,
                                            buildSnapshot = viewModel::buildMasterRegisterSnapshot,
                                            onUpdateEstablishmentDate = viewModel::updateEstablishmentDate,
                                            onPrintClick = { snap ->
                                                viewModel.printMasterRegister(context, snap)
                                            },
                                            onSavePdfClick = { snap ->
                                                pendingMasterExportSnapshot = snap
                                                exportMasterPdfLauncher.launch("jama_kharch_register_${snap.yearMonthKey}.pdf")
                                            },
                                            onSharePdfClick = ::triggerShareMasterRegisterPdf,
                                            onSaveExcelClick = { snap ->
                                                pendingMasterExportSnapshot = snap
                                                exportMasterExcelLauncher.launch("jama_kharch_register_${snap.yearMonthKey}.xls")
                                            },
                                            onBack = { activeDetailPage = null }
                                        )

                                        activeDetailPage == DashboardDetailPage.GROUP_RULES_NOTICES -> GroupRulesNoticesScreen(
                                            uiState = uiState,
                                            onEditGroupSettings = {
                                                if (uiState.canEdit) {
                                                    showGroupSettingsDialog = true
                                                } else {
                                                    openOfficerAuth(OfficerRole.PRESIDENT)
                                                }
                                            },
                                            onAddNoticeClick = {
                                                if (uiState.canEdit) {
                                                    showAddNoticeDialog = true
                                                } else {
                                                    openOfficerAuth(OfficerRole.PRESIDENT)
                                                }
                                            },
                                            onDeleteNotice = viewModel::deleteGroupNotice,
                                            onBack = { activeDetailPage = null }
                                        )

                                        activeDetailPage == DashboardDetailPage.CONSOLIDATED_OPENING && uiState.canEdit -> {
                                            val initialOpening = remember(activeGroup.id, uiState.allGroupTransactions.size, uiState.loanAccounts.size) {
                                                viewModel.loadConsolidatedOpeningInput()
                                            }
                                            if (initialOpening != null) {
                                                ConsolidatedOpeningScreen(
                                                    uiState = uiState,
                                                    initialInput = initialOpening,
                                                    onQuickAddMember = {
                                                        editingMember = null
                                                        showMemberDialog = true
                                                    },
                                                    onSaveConsolidated = { input ->
                                                        viewModel.saveConsolidatedOpeningData(
                                                            input = input,
                                                            finalizeAfterSave = false
                                                        ) {
                                                            activeDetailPage = null
                                                        }
                                                    },
                                                    onFinalizeConsolidated = { input ->
                                                        viewModel.saveConsolidatedOpeningData(
                                                            input = input,
                                                            finalizeAfterSave = true
                                                        ) {
                                                            activeDetailPage = null
                                                        }
                                                    },
                                                    onBack = { activeDetailPage = null }
                                                )
                                            }
                                        }

                                        currentTab == MainTab.SUMMARY && activeDetailPage != null -> {
                                            when (activeDetailPage!!) {
                                                DashboardDetailPage.PENDING_SAVINGS -> PendingSavingsScreen(
                                                    uiState = uiState,
                                                    onPreviousMonth = viewModel::selectPreviousMonth,
                                                    onNextMonth = viewModel::selectNextMonth,
                                                    onQuickCollectPendingSaving = { row ->
                                                        if (uiState.canEdit && uiState.isSelectedMonthEditable) {
                                                            preselectedPendingSaving = row
                                                            showCollectSavingDialog = true
                                                        } else if (!uiState.canEdit) {
                                                            openOfficerAuth(OfficerRole.PRESIDENT)
                                                        }
                                                    },
                                                    onBack = { activeDetailPage = null }
                                                )

                                                DashboardDetailPage.PENDING_EMI -> PendingEmiScreen(
                                                    uiState = uiState,
                                                    onPreviousMonth = viewModel::selectPreviousMonth,
                                                    onNextMonth = viewModel::selectNextMonth,
                                                    onQuickCollectPendingEmi = { row ->
                                                        if (uiState.canEdit && uiState.isSelectedMonthEditable) {
                                                            preselectedPendingEmi = row
                                                            showCollectEmiDialog = true
                                                        } else if (!uiState.canEdit) {
                                                            openOfficerAuth(OfficerRole.PRESIDENT)
                                                        }
                                                    },
                                                    onBack = { activeDetailPage = null }
                                                )

                                                DashboardDetailPage.ALL_ACTIVE_LOANS -> AllActiveLoansScreen(
                                                    uiState = uiState,
                                                    onBack = { activeDetailPage = null }
                                                )

                                                DashboardDetailPage.MEMBER_LOANS -> {
                                                    val memberId = uiState.selectedMemberForLoanViewId.orEmpty()
                                                    val history = remember(memberId, uiState.allGroupTransactions, uiState.loanAccounts) {
                                                        if (memberId.isNotBlank()) viewModel.buildMemberLoanHistory(memberId) else emptyList()
                                                    }
                                                    MemberLoanDetailScreen(
                                                        uiState = uiState,
                                                        memberLoanHistory = history,
                                                        onSelectMember = viewModel::selectMemberForLoanInspection,
                                                        onPreviousMonth = viewModel::selectPreviousMonth,
                                                        onNextMonth = viewModel::selectNextMonth,
                                                        onBack = { activeDetailPage = null }
                                                    )
                                                }

                                                DashboardDetailPage.LOAN_REQUEST_RISK -> LoanRequestRiskScreen(
                                                    uiState = uiState,
                                                    onSubmitLoanRequest = viewModel::submitLoanRequest,
                                                    onApproveRequest = viewModel::approveLoanRequest,
                                                    onRejectRequest = viewModel::rejectLoanRequest,
                                                    onOfficerLoginClick = { openOfficerAuth(OfficerRole.PRESIDENT) },
                                                    onBack = { activeDetailPage = null }
                                                )

                                                DashboardDetailPage.GROUP_RULES_NOTICES -> GroupRulesNoticesScreen(
                                                    uiState = uiState,
                                                    onEditGroupSettings = {
                                                        if (uiState.canEdit) {
                                                            showGroupSettingsDialog = true
                                                        } else {
                                                            openOfficerAuth(OfficerRole.PRESIDENT)
                                                        }
                                                    },
                                                    onAddNoticeClick = {
                                                        if (uiState.canEdit) {
                                                            showAddNoticeDialog = true
                                                        } else {
                                                            openOfficerAuth(OfficerRole.PRESIDENT)
                                                        }
                                                    },
                                                    onDeleteNotice = viewModel::deleteGroupNotice,
                                                    onBack = { activeDetailPage = null }
                                                )

                                                DashboardDetailPage.MONTHLY_REPORT -> MonthlyReportScreen(
                                                    uiState = uiState,
                                                    onPreviousMonth = viewModel::selectPreviousMonth,
                                                    onNextMonth = viewModel::selectNextMonth,
                                                    onExportPdf = {
                                                        exportPdfLauncher.launch("${suggestedFileBase()}_report.pdf")
                                                    },
                                                    onShareWhatsApp = {
                                                        val text = MonthlyWhatsAppFormatter.buildMonthlySummaryText(
                                                            group = activeGroup,
                                                            snapshot = uiState.monthlyDashboard,
                                                            strings = strings
                                                        )
                                                        MonthlyWhatsAppFormatter.shareSummaryText(
                                                            context = context,
                                                            message = text,
                                                            chooserTitle = strings.shareWhatsAppChooserTitle
                                                        )
                                                    },
                                                    onBack = { activeDetailPage = null }
                                                )

                                                DashboardDetailPage.MONTHLY_DISBURSEMENTS -> MonthlyDisbursementsScreen(
                                                    uiState = uiState,
                                                    onPreviousMonth = viewModel::selectPreviousMonth,
                                                    onNextMonth = viewModel::selectNextMonth,
                                                    onBack = { activeDetailPage = null }
                                                )

                                                DashboardDetailPage.MONTHLY_OTHER_EXPENSES -> MonthlyOtherLedgerScreen(
                                                    title = strings.tileMonthlyOtherExpense,
                                                    emptyMessage = strings.monthlyExpenseEmpty,
                                                    monthLabel = uiState.monthlyDashboard.marathiMonthYearLabel,
                                                    items = uiState.monthlyDashboard.monthlyExpenseItems,
                                                    isIncome = false,
                                                    onPreviousMonth = viewModel::selectPreviousMonth,
                                                    onNextMonth = viewModel::selectNextMonth,
                                                    onBack = { activeDetailPage = null }
                                                )

                                                DashboardDetailPage.MONTHLY_OTHER_INCOME -> MonthlyOtherLedgerScreen(
                                                    title = strings.tileMonthlyOtherIncome,
                                                    emptyMessage = strings.monthlyIncomeEmpty,
                                                    monthLabel = uiState.monthlyDashboard.marathiMonthYearLabel,
                                                    items = uiState.monthlyDashboard.monthlyIncomeItems,
                                                    isIncome = true,
                                                    onPreviousMonth = viewModel::selectPreviousMonth,
                                                    onNextMonth = viewModel::selectNextMonth,
                                                    onBack = { activeDetailPage = null }
                                                )

                                                DashboardDetailPage.EXTERNAL_BORROWINGS -> ExternalBorrowingsScreen(
                                                    uiState = uiState,
                                                    onBack = { activeDetailPage = null },
                                                    onAddBorrowing = viewModel::addExternalBorrowing,
                                                    onRecordInterest = viewModel::recordExternalBorrowingInterest,
                                                    onRecordRepayment = viewModel::recordExternalBorrowingRepayment,
                                                    onDeleteBorrowing = viewModel::deleteExternalBorrowing,
                                                    onRequestOfficerLogin = { openOfficerAuth(OfficerRole.PRESIDENT) }
                                                )

                                                DashboardDetailPage.EXTERNAL_INVESTMENTS -> ExternalInvestmentsScreen(
                                                    uiState = uiState,
                                                    onBack = { activeDetailPage = null },
                                                    onAddInvestment = viewModel::addExternalInvestment,
                                                    onRecordInterest = viewModel::recordExternalInvestmentInterest,
                                                    onRecordReturn = viewModel::recordExternalInvestmentReturn,
                                                    onDeleteInvestment = viewModel::deleteExternalInvestment,
                                                    onRequestOfficerLogin = { openOfficerAuth(OfficerRole.PRESIDENT) }
                                                )

                                                DashboardDetailPage.GOVT_SCHEMES -> GovtSchemesScreen(
                                                    onBack = { activeDetailPage = null }
                                                )

                                                DashboardDetailPage.ABOUT_US -> AboutUsScreen(
                                                    onBack = { activeDetailPage = null }
                                                )

                                                DashboardDetailPage.CONTACT_US -> ContactUsScreen(
                                                    onShareApp = ::shareSmartBachatApp,
                                                    onBack = { activeDetailPage = null }
                                                )

                                                DashboardDetailPage.MASTER_REGISTER,
                                                DashboardDetailPage.CONSOLIDATED_OPENING -> Unit
                                            }
                                        }

                                        currentTab == MainTab.SUMMARY -> {
                                            val showAnnouncement = remoteAppConfig.announcementEnabled &&
                                                remoteAppConfig.announcementMessage.isNotBlank() &&
                                                (remoteAppConfig.updatedAtMillis == 0L || remoteAppConfig.updatedAtMillis > dismissedAnnouncementTs)
                                            val serverHasNewer = remoteAppConfig.latestVersionCode > BuildConfig.VERSION_CODE
                                            val showUpdateBanner = playUpdateState.isUpdateDownloaded ||
                                                playUpdateState.isPlayUpdateAvailable ||
                                                serverHasNewer
                                            SummaryScreen(
                                                uiState = uiState,
                                                dashboardMode = dashboardMode,
                                                announcementTitle = if (showAnnouncement) remoteAppConfig.announcementTitle else "",
                                                announcementMessage = if (showAnnouncement) remoteAppConfig.announcementMessage else "",
                                                onDismissAnnouncement = viewModel::dismissCurrentAnnouncement,
                                                showUpdateBanner = showUpdateBanner,
                                                updateBannerText = remoteAppConfig.updateMessage,
                                                updateActionLabel = if (playUpdateState.isUpdateDownloaded) "रीस्टार्ट करा" else "अपडेट करा",
                                                onUpdateActionClick = {
                                                    if (playUpdateState.isUpdateDownloaded) {
                                                        onCompleteFlexibleUpdate()
                                                    } else {
                                                        onTriggerInAppUpdate()
                                                    }
                                                },
                                                onSelectDashboardMode = { targetMode ->
                                                if (targetMode == DashboardMode.ENTER_DATA && !uiState.canEdit) {
                                                    openOfficerAuth(OfficerRole.PRESIDENT, switchToEnterMode = true)
                                                } else {
                                                    dashboardMode = targetMode
                                                }
                                            },
                                            onPreviousMonth = viewModel::selectPreviousMonth,
                                            onNextMonth = viewModel::selectNextMonth,
                                            onOpenDetailPage = { page -> activeDetailPage = page },
                                            onOpenLedgerFiltered = { category ->
                                                viewModel.selectCategoryFilter(category)
                                                currentTab = MainTab.TRANSACTIONS
                                            },
                                            onOpenMembersTab = { currentTab = MainTab.MEMBERS },
                                            onExportPdf = {
                                                exportPdfLauncher.launch("${suggestedFileBase()}_report.pdf")
                                            },
                                            onSaveMonthlyBatch = { entries ->
                                                viewModel.saveMonthlyBatchEntries(
                                                    billingYearMonth = uiState.monthlyDashboard.yearMonthKey,
                                                    entries = entries
                                                )
                                            },
                                            isSavingBatch = isSavingBatch,
                                            onQuickBorrowFunds = {
                                                currentTab = MainTab.SUMMARY
                                                activeDetailPage = DashboardDetailPage.EXTERNAL_BORROWINGS
                                            },
                                            onQuickCollectSaving = {
                                                preselectedPendingSaving = uiState.monthlyDashboard.pendingSavings.firstOrNull()
                                                showCollectSavingDialog = true
                                            },
                                            onQuickDisburseLoan = { showDisburseLoanDialog = true },
                                            onQuickCollectEmi = {
                                                preselectedPendingEmi = uiState.monthlyDashboard.pendingEmis.firstOrNull()
                                                showCollectEmiDialog = true
                                            },
                                            onQuickOtherTransaction = {
                                                editingTransaction = null
                                                preselectedMemberId = null
                                                showTransactionDialog = true
                                            },
                                            onQuickAddMember = {
                                                editingMember = null
                                                showMemberDialog = true
                                            },
                                            onQuickAddNotice = { showAddNoticeDialog = true },
                                            onShareApp = ::shareSmartBachatApp
                                        )
                                        }

                                        currentTab == MainTab.TRANSACTIONS -> TransactionsScreen(
                                            uiState = uiState,
                                            onSelectPeriod = viewModel::selectPeriod,
                                            onSelectCategory = viewModel::selectCategoryFilter,
                                            onSearchQueryChange = viewModel::updateSearchQuery,
                                            onEditTransaction = { tx ->
                                                if (uiState.canEditTransaction(tx)) {
                                                    editingTransaction = tx
                                                    preselectedMemberId = tx.memberId
                                                    showTransactionDialog = true
                                                }
                                            },
                                            onDeleteTransaction = { tx ->
                                                if (uiState.canEditTransaction(tx)) {
                                                    deletingTransaction = tx
                                                }
                                            }
                                        )

                                        currentTab == MainTab.MEMBERS -> MembersScreen(
                                            uiState = uiState,
                                            onAddMemberClick = {
                                                if (uiState.canEdit) {
                                                    editingMember = null
                                                    showMemberDialog = true
                                                } else {
                                                    openOfficerAuth(OfficerRole.PRESIDENT)
                                                }
                                            },
                                            onMemberClick = { member ->
                                                inspectingMemberId = member.memberId
                                            },
                                            onEditMemberClick = { member ->
                                                if (uiState.canEditExistingMembers) {
                                                    editingMember = member
                                                    showMemberDialog = true
                                                }
                                            },
                                            onDeleteMemberClick = { member ->
                                                if (uiState.canEdit) {
                                                    deletingMember = member
                                                }
                                            },
                                            onQuickTransactionForMember = { memberId ->
                                                if (uiState.canEdit) {
                                                    editingTransaction = null
                                                    preselectedMemberId = memberId
                                                    showTransactionDialog = true
                                                } else {
                                                    openOfficerAuth(OfficerRole.PRESIDENT)
                                                }
                                            }
                                        )

                                        currentTab == MainTab.REGISTER -> MasterRegisterScreen(
                                            uiState = uiState,
                                            buildSnapshot = viewModel::buildMasterRegisterSnapshot,
                                            onUpdateEstablishmentDate = viewModel::updateEstablishmentDate,
                                            onPrintClick = { snap ->
                                                viewModel.printMasterRegister(context, snap)
                                            },
                                            onSavePdfClick = { snap ->
                                                pendingMasterExportSnapshot = snap
                                                exportMasterPdfLauncher.launch("jama_kharch_register_${snap.yearMonthKey}.pdf")
                                            },
                                            onSharePdfClick = ::triggerShareMasterRegisterPdf,
                                            onSaveExcelClick = { snap ->
                                                pendingMasterExportSnapshot = snap
                                                exportMasterExcelLauncher.launch("jama_kharch_register_${snap.yearMonthKey}.xls")
                                            },
                                            onBack = { currentTab = MainTab.SUMMARY }
                                        )

                                        currentTab == MainTab.TOOLS && uiState.canEdit -> GroupsToolsScreen(
                                            activeGroup = activeGroup,
                                            members = uiState.members,
                                            loggedInOfficer = uiState.loggedInOfficer,
                                            hasPresidentPassword = uiState.hasPresidentPassword,
                                            hasSecretaryPassword = uiState.hasSecretaryPassword,
                                            isCloudSyncing = uiState.isCloudSyncing,
                                            hasPendingLocalSync = uiState.hasPendingLocalSync,
                                            cloudSyncVersion = uiState.cloudSyncVersion,
                                            cloudSyncError = uiState.cloudSyncError,
                                            onManualCloudSyncClick = viewModel::triggerManualCloudSync,
                                            onLogoutClick = viewModel::logoutOfficer,
                                            onEditGroupSettingsClick = {
                                                if (uiState.canEdit) {
                                                    showGroupSettingsDialog = true
                                                }
                                            },
                                            isOpeningFinalized = activeGroup.openingFinalized,
                                            onOpenConsolidatedOpening = {
                                                activeDetailPage = DashboardDetailPage.CONSOLIDATED_OPENING
                                            },
                                            noticesCount = uiState.groupNotices.size,
                                            onOpenRulesAndNoticesClick = {
                                                activeDetailPage = DashboardDetailPage.GROUP_RULES_NOTICES
                                            },
                                            onBackupClick = {
                                                val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                                                exportBackupLauncher.launch("smartbachat_${activeGroup.id}_backup_$stamp.json")
                                            },
                                            onRestoreClick = {
                                                if (uiState.canEdit) {
                                                    restoreBackupLauncher.launch(arrayOf("application/json", "*/*"))
                                                }
                                            },
                                            appVersionName = BuildConfig.VERSION_NAME,
                                            isUpdateAvailable = playUpdateState.isPlayUpdateAvailable ||
                                                remoteAppConfig.latestVersionCode > BuildConfig.VERSION_CODE,
                                            isUpdateDownloaded = playUpdateState.isUpdateDownloaded,
                                            isCheckingUpdate = playUpdateState.isChecking,
                                            onCheckForUpdateClick = {
                                                viewModel.refreshRemoteAppConfig()
                                                onCheckForUpdateClick { msg ->
                                                    appScope.launch { snackbarHostState.showSnackbar(msg) }
                                                }
                                            },
                                            onStartUpdateClick = onTriggerInAppUpdate,
                                            onCompleteUpdateClick = onCompleteFlexibleUpdate
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Officer Login & Password Setup Dialog
                if (showOfficerAuthDialog) {
                    OfficerAuthDialog(
                        initialRole = authDialogInitialRole,
                        hasPresidentPassword = uiState.hasPresidentPassword,
                        hasSecretaryPassword = uiState.hasSecretaryPassword,
                        onSetupPassword = { role, pwd, confirm ->
                            val result = viewModel.setupOfficerPassword(role, pwd, confirm)
                            if (result is OfficerAuthResult.Success && pendingEnterModeAfterLogin) {
                                dashboardMode = DashboardMode.ENTER_DATA
                                pendingEnterModeAfterLogin = false
                            }
                            result
                        },
                        onLogin = { role, pwd ->
                            val result = viewModel.loginOfficer(role, pwd)
                            if (result is OfficerAuthResult.Success) {
                                if (pendingEnterModeAfterLogin) {
                                    dashboardMode = DashboardMode.ENTER_DATA
                                    pendingEnterModeAfterLogin = false
                                }
                                if (!viewModel.hasOfficerQuickPin(activeGroup.id, role)) {
                                    setPinInitialBiometric = false
                                    showSetPinDialog = true
                                }
                            }
                            result
                        },
                        onDismiss = {
                            pendingEnterModeAfterLogin = false
                            showOfficerAuthDialog = false
                        }
                    )
                }

                if (showOfficerPinUnlockDialog) {
                    OfficerPinUnlockDialog(
                        officerRole = authDialogInitialRole,
                        biometricEnabled = pinUnlockBiometricEnabled,
                        onVerifyPin = { pin ->
                            val ok = viewModel.verifyOfficerQuickPin(activeGroup.id, authDialogInitialRole, pin)
                            if (ok) {
                                showOfficerPinUnlockDialog = false
                                if (pendingEnterModeAfterLogin) {
                                    dashboardMode = DashboardMode.ENTER_DATA
                                    pendingEnterModeAfterLogin = false
                                }
                            }
                            ok
                        },
                        onBiometricSuccess = {
                            viewModel.unlockOfficerWithBiometric(authDialogInitialRole)
                            showOfficerPinUnlockDialog = false
                            if (pendingEnterModeAfterLogin) {
                                dashboardMode = DashboardMode.ENTER_DATA
                                pendingEnterModeAfterLogin = false
                            }
                        },
                        onUsePasswordInstead = {
                            showOfficerPinUnlockDialog = false
                            showOfficerAuthDialog = true
                        },
                        onDismiss = {
                            pendingEnterModeAfterLogin = false
                            showOfficerPinUnlockDialog = false
                        }
                    )
                }

                val currentOfficer = uiState.loggedInOfficer
                if (showSetPinDialog && currentOfficer != null) {
                    OfficerSetPinDialog(
                        officerRole = currentOfficer,
                        initialBiometricEnabled = setPinInitialBiometric,
                        onSavePin = { pin, biometricEnabled ->
                            viewModel.saveOfficerQuickPin(pin, biometricEnabled)
                            showSetPinDialog = false
                        },
                        onDismiss = { showSetPinDialog = false }
                    )
                }
                if (showOfficerAccountDialog && currentOfficer != null) {
                    OfficerAccountDialog(
                        loggedInOfficer = currentOfficer,
                        onChangePasswordClick = { showChangePasswordDialog = true },
                        onLogoutClick = viewModel::logoutOfficer,
                        onDismiss = { showOfficerAccountDialog = false }
                    )
                }

                if (showChangePasswordDialog && currentOfficer != null) {
                    ChangePasswordDialog(
                        officerRole = currentOfficer,
                        onChangePassword = viewModel::changeOfficerPassword,
                        onDismiss = { showChangePasswordDialog = false }
                    )
                }

                // Single-group Settings Dialog
                if (showGroupSettingsDialog) {
                    GroupFormDialog(
                        initialGroup = activeGroup,
                        onDismiss = { showGroupSettingsDialog = false },
                        onSave = { name, monthlySaving, interestRate, secondaryInterestRate, dueDay, dailyFine, lateFee, bankName, maxLoanLimit ->
                            viewModel.updateGroupSettings(
                                name = name,
                                monthlySaving = monthlySaving,
                                interestRate = interestRate,
                                secondaryInterestRate = secondaryInterestRate,
                                dueDayOfMonth = dueDay,
                                dailyFineAmount = dailyFine,
                                lateFee = lateFee,
                                bankName = bankName,
                                maxLoanLimit = maxLoanLimit
                            )
                            showGroupSettingsDialog = false
                        }
                    )
                }

                if (showDisburseLoanDialog) {
                    val memberActiveLoanBalances = remember(uiState.monthlyDashboard.allActiveLoans) {
                        uiState.monthlyDashboard.allActiveLoans
                            .groupBy { it.memberId }
                            .mapValues { (_, list) -> list.sumOf { it.remainingPrincipal } }
                    }
                    DisburseLoanDialog(
                        activeGroup = activeGroup,
                        members = uiState.members,
                        availableBalance = uiState.monthlyDashboard.availableBalance,
                        memberActiveLoanBalances = memberActiveLoanBalances,
                        isDateEditable = { millis ->
                            uiState.isYearMonthEditable(BachatGatViewModel.yearMonthFromMillis(millis))
                        },
                        onOpenBorrowFunds = { _ ->
                            showDisburseLoanDialog = false
                            currentTab = MainTab.SUMMARY
                            activeDetailPage = DashboardDetailPage.EXTERNAL_BORROWINGS
                        },
                        onDismiss = { showDisburseLoanDialog = false },
                        onConfirm = { memberId, amount, rate, dateMillis, note ->
                            viewModel.disburseNewLoan(memberId, amount, rate, dateMillis, note)
                            showDisburseLoanDialog = false
                        }
                    )
                }

                if (showBorrowFundsDialog) {
                    BorrowFundsDialog(
                        initialAmount = borrowPrefillAmount,
                        isDateEditable = { millis ->
                            uiState.isYearMonthEditable(BachatGatViewModel.yearMonthFromMillis(millis))
                        },
                        onDismiss = { showBorrowFundsDialog = false },
                        onConfirm = { sourceLabel, lenderName, contactInfo, amount, rate, dueNote, dateMillis, extraNote ->
                            viewModel.recordExternalBorrowing(
                                sourceLabel = sourceLabel,
                                lenderName = lenderName,
                                contactInfo = contactInfo,
                                amount = amount,
                                interestRatePercent = rate,
                                repaymentDueNote = dueNote,
                                dateMillis = dateMillis,
                                extraNote = extraNote
                            )
                            showBorrowFundsDialog = false
                        }
                    )
                }

                if (showCollectSavingDialog) {
                    CollectSavingDialog(
                        activeGroup = activeGroup,
                        members = uiState.members,
                        monthLabel = uiState.monthlyDashboard.marathiMonthYearLabel,
                        preselectedRow = preselectedPendingSaving,
                        onDismiss = {
                            showCollectSavingDialog = false
                            preselectedPendingSaving = null
                        },
                        onConfirm = { memberId, savingAmt, fineAmt, note ->
                            viewModel.recordMonthlySaving(
                                memberId = memberId,
                                savingAmount = savingAmt,
                                fineAmount = fineAmt,
                                billingYearMonth = uiState.monthlyDashboard.yearMonthKey,
                                note = note
                            )
                            showCollectSavingDialog = false
                            preselectedPendingSaving = null
                        }
                    )
                }

                if (showCollectEmiDialog) {
                    CollectEmiDialog(
                        activeLoans = uiState.monthlyDashboard.allActiveLoans,
                        monthLabel = uiState.monthlyDashboard.marathiMonthYearLabel,
                        preselectedRow = preselectedPendingEmi,
                        onDismiss = {
                            showCollectEmiDialog = false
                            preselectedPendingEmi = null
                        },
                        onConfirm = { loanId, principal, interest, fine, note ->
                            viewModel.recordLoanEmiPayment(
                                loanId = loanId,
                                principalPaid = principal,
                                interestPaid = interest,
                                finePaid = fine,
                                billingYearMonth = uiState.monthlyDashboard.yearMonthKey,
                                note = note
                            )
                            showCollectEmiDialog = false
                            preselectedPendingEmi = null
                        }
                    )
                }

                if (showAddNoticeDialog) {
                    AddNoticeDialog(
                        onDismiss = { showAddNoticeDialog = false },
                        onSave = { title, content ->
                            viewModel.saveGroupNotice(title, content)
                            showAddNoticeDialog = false
                        }
                    )
                }

                if (showMemberDialog) {
                    MemberFormDialog(
                        initialMember = editingMember,
                        onDismiss = { showMemberDialog = false },
                        onSave = { name, phone, email, role ->
                            viewModel.saveMember(editingMember?.memberId, name, phone, email, role)
                            showMemberDialog = false
                        },
                        onDelete = if (uiState.canEdit) {
                            editingMember?.let { target ->
                                {
                                    showMemberDialog = false
                                    deletingMember = target
                                }
                            }
                        } else {
                            null
                        }
                    )
                }

                if (showTransactionDialog) {
                    TransactionFormDialog(
                        activeGroup = activeGroup,
                        members = uiState.members,
                        initialTransaction = editingTransaction,
                        preselectedMemberId = preselectedMemberId,
                        availableBalance = uiState.monthlyDashboard.availableBalance,
                        isDateEditable = { millis ->
                            editingTransaction != null || uiState.isYearMonthEditable(BachatGatViewModel.yearMonthFromMillis(millis))
                        },
                        onOpenBorrowFunds = { _ ->
                            showTransactionDialog = false
                            currentTab = MainTab.SUMMARY
                            activeDetailPage = DashboardDetailPage.EXTERNAL_BORROWINGS
                        },
                        onDismiss = { showTransactionDialog = false },
                        onSave = { memberId, type, amount, dateMillis, note ->
                            viewModel.saveTransaction(
                                existingId = editingTransaction?.id,
                                memberId = memberId,
                                type = type,
                                amount = amount,
                                dateMillis = dateMillis,
                                note = note
                            )
                            showTransactionDialog = false
                        }
                    )
                }

                val inspectedMember = inspectingMemberId?.let { id ->
                    uiState.memberFinancials.firstOrNull { it.memberId == id }
                }
                if (inspectedMember != null) {
                    MemberPassbookSheet(
                        member = inspectedMember,
                        memberTransactions = uiState.allGroupTransactions.filter { it.memberId == inspectedMember.memberId },
                        canEdit = uiState.canEdit,
                        canEditTransaction = uiState::canEditTransaction,
                        onDismiss = { inspectingMemberId = null },
                        onAddTransactionClick = {
                            val mId = inspectedMember.memberId
                            inspectingMemberId = null
                            editingTransaction = null
                            preselectedMemberId = mId
                            showTransactionDialog = true
                        },
                        onEditTransactionClick = { tx ->
                            if (uiState.canEditTransaction(tx)) {
                                inspectingMemberId = null
                                editingTransaction = tx
                                preselectedMemberId = tx.memberId
                                showTransactionDialog = true
                            }
                        }
                    )
                }

                deletingMember?.let { member ->
                    DeleteMemberWithReasonDialog(
                        memberName = member.name,
                        onConfirmDelete = { reason ->
                            viewModel.deleteMember(member.memberId, reason)
                            deletingMember = null
                        },
                        onDismiss = { deletingMember = null }
                    )
                }

                deletingTransaction?.let { tx ->
                    ConfirmDeleteDialog(
                        message = strings.confirmDeleteTransactionMessage,
                        onConfirm = {
                            viewModel.deleteTransaction(tx.id)
                            deletingTransaction = null
                        },
                        onDismiss = { deletingTransaction = null }
                    )
                }
                }
            }
        }
    }
}

@Composable
internal fun AppLaunchSplashOverlay(
    onAnimationComplete: () -> Unit
) {
    val strings = LocalAppStrings.current
    val logoScale = remember { Animatable(0.55f) }
    val logoAlpha = remember { Animatable(0f) }
    val ringExpand = remember { Animatable(0.4f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(28f) }
    val barProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, animationSpec = tween(380))
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            ringExpand.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
            )
        }
        delay(260)
        launch {
            textAlpha.animateTo(1f, animationSpec = tween(450))
        }
        launch {
            textOffsetY.animateTo(
                targetValue = 0f,
                animationSpec = tween(480, easing = FastOutSlowInEasing)
            )
        }
        delay(180)
        barProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing)
        )
        delay(260)
        onAnimationComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        PureWhiteSurface,
                        WarmWhiteGoldenBg,
                        SoftGoldChampagne
                    )
                )
            )
            .testTag("app_launch_splash"),
        contentAlignment = Alignment.Center
    ) {
        // Soft expanding golden & sky decorative aura rings
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.44f)
            val maxRadius = size.minDimension * 0.48f
            val r1 = maxRadius * 0.62f * ringExpand.value
            val r2 = maxRadius * 0.92f * ringExpand.value

            drawCircle(
                color = WarmGoldAccent.copy(alpha = 0.14f * (1.1f - ringExpand.value * 0.4f)),
                radius = r1,
                center = center,
                style = Stroke(width = 3.dp.toPx())
            )
            drawCircle(
                color = FreshSkyBlue.copy(alpha = 0.12f * (1.1f - ringExpand.value * 0.4f)),
                radius = r2,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SoftGoldChampagne.copy(alpha = 0.7f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = r2.coerceAtLeast(1f)
                ),
                radius = r2,
                center = center
            )
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .widthIn(max = 380.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GoldenGlowLogoBadge(
                contentDescription = strings.appDisplayName,
                size = 156.dp,
                cornerRadius = 32.dp,
                borderWidth = 3.2.dp,
                glowPadding = 22.dp,
                isIntense = true,
                modifier = Modifier
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value)
            )

            Spacer(modifier = Modifier.height(28.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .graphicsLayer {
                        alpha = textAlpha.value
                        translationY = textOffsetY.value
                    }
            ) {
                Text(
                    text = strings.appDisplayName,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = FreshBluePrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SoftGoldChampagne,
                    border = BorderStroke(1.dp, GoldenGlowCore.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = strings.splashMotto,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = RoyalMaroonAccent,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(34.dp))

            // Sleek animated 4-color संचय समृद्धी ribbon (Emerald, Leaf Green, Gold, Saffron/Maroon)
            Row(
                modifier = Modifier
                    .width(192.dp)
                    .height(7.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(SoftGoldChampagne),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val p = barProgress.value
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .alpha((p * 4f).coerceIn(0f, 1f))
                        .background(FreshBluePrimary)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .alpha(((p - 0.2f) * 4f).coerceIn(0f, 1f))
                        .background(FreshGreenAccent)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .alpha(((p - 0.4f) * 4f).coerceIn(0f, 1f))
                        .background(GoldenGlowCore)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .alpha(((p - 0.6f) * 4f).coerceIn(0f, 1f))
                        .background(RoyalMaroonAccent)
                )
            }
        }
    }
}
