package com.bachatgat.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AddCard
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CreditScore
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MonetizationOn
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PendingActions
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.ContactSupport
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bachatgat.app.data.export.ReportGenerator
import com.bachatgat.app.data.model.BatchMemberEntryInput
import com.bachatgat.app.data.model.DashboardDetailPage
import com.bachatgat.app.data.model.DashboardMode
import com.bachatgat.app.data.model.TransactionType
import com.bachatgat.app.ui.components.pressScaleFeedback
import com.bachatgat.app.ui.i18n.LocalAppStrings
import com.bachatgat.app.ui.theme.CrispInkPrimary
import com.bachatgat.app.ui.theme.CrispInkSecondary
import com.bachatgat.app.ui.theme.FreshBlueDeepText
import com.bachatgat.app.ui.theme.FreshBlueLightContainer
import com.bachatgat.app.ui.theme.FreshBluePrimary
import com.bachatgat.app.ui.theme.FreshGreenAccent
import com.bachatgat.app.ui.theme.FreshGreenContainer
import com.bachatgat.app.ui.theme.FreshGreenDeepText
import com.bachatgat.app.ui.theme.FreshOrangeContainer
import com.bachatgat.app.ui.theme.FreshOrangeDeepText
import com.bachatgat.app.ui.theme.FreshOrangeSecondary
import com.bachatgat.app.ui.theme.FreshSkyBlue
import com.bachatgat.app.ui.theme.FreshSkyContainer
import com.bachatgat.app.ui.theme.FreshSkyDeepText
import com.bachatgat.app.ui.theme.PureWhiteSurface
import com.bachatgat.app.ui.theme.SoftGoldBorder
import com.bachatgat.app.ui.theme.SoftGoldChampagne
import com.bachatgat.app.ui.theme.WarmGoldAccent
import com.bachatgat.app.ui.viewmodel.BachatGatUiState

@Composable
fun SummaryScreen(
    uiState: BachatGatUiState,
    dashboardMode: DashboardMode,
    onSelectDashboardMode: (DashboardMode) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onOpenDetailPage: (DashboardDetailPage) -> Unit,
    onOpenLedgerFiltered: (TransactionType?) -> Unit,
    onOpenMembersTab: () -> Unit,
    onExportPdf: () -> Unit,
    onSaveMonthlyBatch: (List<BatchMemberEntryInput>) -> Unit,
    isSavingBatch: Boolean = false,
    onQuickBorrowFunds: () -> Unit,
    onQuickCollectSaving: () -> Unit,
    onQuickDisburseLoan: () -> Unit,
    onQuickCollectEmi: () -> Unit,
    onQuickOtherTransaction: () -> Unit,
    onQuickAddMember: () -> Unit,
    onQuickAddNotice: () -> Unit,
    onShareApp: () -> Unit = {},
    announcementTitle: String = "",
    announcementMessage: String = "",
    onDismissAnnouncement: () -> Unit = {},
    showUpdateBanner: Boolean = false,
    updateBannerText: String = "",
    updateActionLabel: String = "अपडेट करा",
    onUpdateActionClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val dash = uiState.monthlyDashboard

    val inspectedMemberId = uiState.loggedInMemberId ?: uiState.selectedMemberForLoanViewId
    val selectedMemberLoan = remember(inspectedMemberId, dash.allActiveLoans, uiState.memberFinancials) {
        if (inspectedMemberId != null) {
            val fromLoans = dash.allActiveLoans
                .filter { it.memberId == inspectedMemberId }
                .sumOf { it.remainingPrincipal }
            if (fromLoans > 0.0) {
                fromLoans
            } else {
                uiState.memberFinancials.firstOrNull { it.memberId == inspectedMemberId }?.activeLoanBalance ?: 0.0
            }
        } else {
            0.0
        }
    }
    val selectedMemberName = remember(inspectedMemberId, uiState.members) {
        uiState.members.firstOrNull { it.id == inspectedMemberId }?.name
    }
    val heroBrush = remember {
        Brush.linearGradient(
            colors = listOf(FreshBlueDeepText, FreshBluePrimary, FreshGreenAccent)
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 0. Server-controlled Update or Announcement Banner (updates without Play Store release)
        if (showUpdateBanner) {
            item(key = "remote_update_banner") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = FreshBlueLightContainer,
                    border = BorderStroke(1.dp, FreshBluePrimary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "नवीन अपडेट उपलब्ध आहे",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = FreshBlueDeepText
                            )
                            Text(
                                text = updateBannerText.ifBlank { "सुरक्षिततेसाठी व नवीन सुधारणांसाठी अ‍ॅप अपडेट करा." },
                                style = MaterialTheme.typography.bodySmall,
                                color = FreshBlueDeepText.copy(alpha = 0.9f)
                            )
                        }
                        androidx.compose.material3.Button(
                            onClick = onUpdateActionClick,
                            shape = RoundedCornerShape(10.dp),
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = FreshBluePrimary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("summary_update_button")
                        ) {
                            Text(updateActionLabel, maxLines = 1)
                        }
                    }
                }
            }
        }

        if (announcementMessage.isNotBlank()) {
            item(key = "remote_announcement_banner") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SoftGoldChampagne,
                    border = BorderStroke(1.dp, SoftGoldBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            if (announcementTitle.isNotBlank()) {
                                Text(
                                    text = announcementTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = FreshBlueDeepText
                                )
                            }
                            Text(
                                text = announcementMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        androidx.compose.material3.TextButton(
                            onClick = onDismissAnnouncement,
                            modifier = Modifier.testTag("dismiss_announcement_button")
                        ) {
                            Text("बंद", color = FreshBlueDeepText)
                        }
                    }
                }
            }
        }

        // 1. View Info / Enter Data Mode Switcher — ONLY visible after President/Secretary logs in!
        if (uiState.canEdit) {
            item(key = "mode_switcher") {
                DashboardModeSwitcher(
                    currentMode = dashboardMode,
                    canEdit = uiState.canEdit,
                    onSelectMode = onSelectDashboardMode
                )
            }
        }

        // 2. Saving Month Selector (बचत महिना: महिना वर्ष)
        item(key = "month_selector") {
            SavingMonthSelectorBar(
                monthYearLabel = dash.marathiMonthYearLabel,
                onPreviousMonth = onPreviousMonth,
                onNextMonth = onNextMonth
            )
        }

        if (dashboardMode == DashboardMode.ENTER_DATA && uiState.canEdit) {
            // Officer Data Entry Mode: Horizontally scrollable Batch Member Entry Table + Quick Actions
            item {
                MonthlyBatchEntryTable(
                    yearMonthKey = dash.yearMonthKey,
                    monthLabel = dash.marathiMonthYearLabel,
                    rows = uiState.batchEntryRows,
                    isMonthEditable = uiState.isSelectedMonthEditable,
                    isSaving = isSavingBatch,
                    onSaveBatch = onSaveMonthlyBatch
                )
            }
            item {
                OfficerEnterDataPanel(
                    monthLabel = dash.marathiMonthYearLabel,
                    availableBalance = dash.availableBalance,
                    pendingSavingsCount = dash.pendingSavings.size,
                    pendingEmiCount = dash.pendingEmis.size,
                    pendingLoanRequestsCount = dash.pendingLoanRequests.size,
                    onQuickBorrowFunds = onQuickBorrowFunds,
                    onQuickCollectSaving = onQuickCollectSaving,
                    onQuickDisburseLoan = onQuickDisburseLoan,
                    onQuickCollectEmi = onQuickCollectEmi,
                    onQuickOtherTransaction = onQuickOtherTransaction,
                    onQuickAddMember = onQuickAddMember,
                    onQuickAddNotice = onQuickAddNotice,
                    onReviewLoanRequests = { onOpenDetailPage(DashboardDetailPage.LOAN_REQUEST_RISK) }
                )
            }
        } else {
            // 3. Modern Fintech Hero & Summary Cards (keyed LazyColumn items for smooth scrolling)
            item(key = "hero_card") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = FreshBluePrimary),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("strip_total_corpus")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(heroBrush)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.groupTotalCorpusStrip,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = ReportGenerator.formatRupees(dash.totalGroupCorpus),
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 26.sp
                                    ),
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = WarmGoldAccent.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, WarmGoldAccent.copy(alpha = 0.65f)),
                                modifier = Modifier.testTag("strip_per_member_share")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text(
                                        text = strings.yourShareStrip,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFFFEF3C7),
                                        maxLines = 1
                                    )
                                    Text(
                                        text = ReportGenerator.formatRupees(dash.perMemberShare),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        // 2-Column Highlight Metrics: Available Balance & Total Loans
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = PureWhiteSurface,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("strip_available_balance")
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.AccountBalanceWallet,
                                            contentDescription = strings.groupBalanceStrip,
                                            tint = FreshGreenAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = strings.groupBalanceStrip,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = CrispInkSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = ReportGenerator.formatRupees(dash.availableBalance),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = FreshGreenDeepText,
                                        maxLines = 1
                                    )
                                }
                            }

                            Surface(
                                onClick = { onOpenDetailPage(DashboardDetailPage.ALL_ACTIVE_LOANS) },
                                shape = RoundedCornerShape(12.dp),
                                color = PureWhiteSurface,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("strip_total_loans")
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.CreditScore,
                                            contentDescription = strings.groupTotalLoansStrip,
                                            tint = FreshOrangeSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = strings.groupTotalLoansStrip,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = CrispInkSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = ReportGenerator.formatRupees(dash.totalActiveLoansAmount),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = FreshOrangeDeepText,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Row 1: Your Loan Details | Total Members (X / 24)
            item(key = "tile_row_1") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    DashboardFeatureTile(
                        title = strings.tileYourLoan,
                        primaryValue = ReportGenerator.formatRupees(selectedMemberLoan),
                        badgeText = null,
                        icon = Icons.Outlined.CreditScore,
                        accentColor = FreshBluePrimary,
                        badgeContainer = FreshBlueLightContainer,
                        badgeContent = FreshBlueDeepText,
                        onClick = { onOpenDetailPage(DashboardDetailPage.MEMBER_LOANS) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_member_loans")
                    )
                    DashboardFeatureTile(
                        title = strings.tileTotalMembers,
                        primaryValue = "${uiState.members.size} / 24 ${strings.membersCountSuffix}",
                        badgeText = "खाते",
                        icon = Icons.Outlined.GroupAdd,
                        accentColor = FreshSkyBlue,
                        badgeContainer = FreshSkyContainer,
                        badgeContent = FreshSkyDeepText,
                        onClick = onOpenMembersTab,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_total_members_banner")
                    )
                }
            }

            // Row 2: Monthly Loan Disbursement | Pending Savings
            item(key = "tile_row_2") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    DashboardFeatureTile(
                        title = strings.tileMonthlyLoanDisbursement,
                        primaryValue = ReportGenerator.formatRupees(dash.monthlyDisbursedAmount),
                        badgeText = "(${dash.monthlyDisbursedCount})",
                        icon = Icons.Outlined.Payments,
                        accentColor = FreshSkyBlue,
                        badgeContainer = FreshSkyContainer,
                        badgeContent = FreshSkyDeepText,
                        onClick = { onOpenDetailPage(DashboardDetailPage.MONTHLY_DISBURSEMENTS) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_monthly_disbursed")
                    )
                    DashboardFeatureTile(
                        title = strings.tilePendingSavings,
                        primaryValue = "(${dash.pendingSavings.size})",
                        badgeText = if (dash.pendingSavings.isEmpty()) "पूर्ण" else "बाकी",
                        icon = Icons.Outlined.Savings,
                        accentColor = if (dash.pendingSavings.isEmpty()) FreshGreenAccent else FreshOrangeSecondary,
                        badgeContainer = if (dash.pendingSavings.isEmpty()) FreshGreenContainer else FreshOrangeContainer,
                        badgeContent = if (dash.pendingSavings.isEmpty()) FreshGreenDeepText else FreshOrangeDeepText,
                        onClick = { onOpenDetailPage(DashboardDetailPage.PENDING_SAVINGS) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_pending_savings")
                    )
                }
            }

            // Row 3: Pending Loan EMI | Monthly Other Expense
            item(key = "tile_row_3") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    DashboardFeatureTile(
                        title = strings.tilePendingEmi,
                        primaryValue = "(${dash.pendingEmis.size})",
                        badgeText = if (dash.pendingEmis.isEmpty()) "पूर्ण" else "बाकी",
                        icon = Icons.Outlined.PendingActions,
                        accentColor = if (dash.pendingEmis.isEmpty()) FreshGreenAccent else FreshOrangeSecondary,
                        badgeContainer = if (dash.pendingEmis.isEmpty()) FreshGreenContainer else FreshOrangeContainer,
                        badgeContent = if (dash.pendingEmis.isEmpty()) FreshGreenDeepText else FreshOrangeDeepText,
                        onClick = { onOpenDetailPage(DashboardDetailPage.PENDING_EMI) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_pending_emi")
                    )
                    DashboardFeatureTile(
                        title = strings.tileMonthlyOtherExpense,
                        primaryValue = ReportGenerator.formatRupees(dash.monthlyExpenseAmount),
                        badgeText = "(${dash.monthlyExpenseCount})",
                        icon = Icons.Outlined.TrendingDown,
                        accentColor = FreshOrangeSecondary,
                        badgeContainer = FreshOrangeContainer,
                        badgeContent = FreshOrangeDeepText,
                        onClick = { onOpenDetailPage(DashboardDetailPage.MONTHLY_OTHER_EXPENSES) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_monthly_expense")
                    )
                }
            }

            // Row 4: Monthly Other Income | Loan Request & Risk
            item(key = "tile_row_4") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    DashboardFeatureTile(
                        title = strings.tileMonthlyOtherIncome,
                        primaryValue = ReportGenerator.formatRupees(dash.monthlyIncomeAmount),
                        badgeText = "(${dash.monthlyIncomeCount})",
                        icon = Icons.Outlined.TrendingUp,
                        accentColor = FreshGreenAccent,
                        badgeContainer = FreshGreenContainer,
                        badgeContent = FreshGreenDeepText,
                        onClick = { onOpenDetailPage(DashboardDetailPage.MONTHLY_OTHER_INCOME) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_monthly_income")
                    )
                    DashboardFeatureTile(
                        title = strings.tileLoanRequestAndRisk,
                        primaryValue = "(${dash.pendingLoanRequests.size})",
                        badgeText = "जोखीम तक्ता",
                        icon = Icons.Outlined.Assessment,
                        accentColor = FreshOrangeSecondary,
                        badgeContainer = FreshOrangeContainer,
                        badgeContent = FreshOrangeDeepText,
                        onClick = { onOpenDetailPage(DashboardDetailPage.LOAN_REQUEST_RISK) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_loan_request_risk")
                    )
                }
            }

            // Row 5: Group Rules & Notices | Monthly Report & Share
            item(key = "tile_row_5") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    DashboardFeatureTile(
                        title = strings.tileGroupRulesNotices,
                        primaryValue = "${uiState.groupNotices.size} सूचना",
                        badgeText = "नियम",
                        icon = Icons.Outlined.Gavel,
                        accentColor = FreshBluePrimary,
                        badgeContainer = FreshBlueLightContainer,
                        badgeContent = FreshBlueDeepText,
                        onClick = { onOpenDetailPage(DashboardDetailPage.GROUP_RULES_NOTICES) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_group_rules_notices")
                    )
                    DashboardFeatureTile(
                        title = strings.tileMonthlyReportView,
                        primaryValue = strings.exportPdfShort,
                        badgeText = "WhatsApp",
                        icon = Icons.Outlined.PictureAsPdf,
                        accentColor = FreshGreenAccent,
                        badgeContainer = FreshGreenContainer,
                        badgeContent = FreshGreenDeepText,
                        onClick = { onOpenDetailPage(DashboardDetailPage.MONTHLY_REPORT) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_monthly_report")
                    )
                }
            }

            // Row 6: External Borrowings | External Investments (side-by-side)
            item(key = "tile_row_6") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    DashboardFeatureTile(
                        title = strings.tileExternalBorrowings,
                        primaryValue = ReportGenerator.formatRupees(dash.totalExternalBorrowingBalance),
                        badgeText = "${dash.activeExternalBorrowingsCount} सक्रिय",
                        icon = Icons.Outlined.AccountBalance,
                        accentColor = FreshOrangeSecondary,
                        badgeContainer = FreshOrangeContainer,
                        badgeContent = FreshOrangeDeepText,
                        onClick = { onOpenDetailPage(DashboardDetailPage.EXTERNAL_BORROWINGS) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_external_borrowings")
                    )
                    DashboardFeatureTile(
                        title = strings.tileExternalInvestments,
                        primaryValue = ReportGenerator.formatRupees(dash.totalExternalInvestmentBalance),
                        badgeText = "${dash.activeExternalInvestmentsCount} सक्रिय",
                        icon = Icons.Outlined.TrendingUp,
                        accentColor = FreshGreenAccent,
                        badgeContainer = FreshGreenContainer,
                        badgeContent = FreshGreenDeepText,
                        onClick = { onOpenDetailPage(DashboardDetailPage.EXTERNAL_INVESTMENTS) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_external_investments")
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardModeSwitcher(
    currentMode: DashboardMode,
    canEdit: Boolean,
    onSelectMode: (DashboardMode) -> Unit
) {
    val strings = LocalAppStrings.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SoftGoldChampagne.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, SoftGoldBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val viewSelected = currentMode == DashboardMode.VIEW_INFO
            Surface(
                onClick = { onSelectMode(DashboardMode.VIEW_INFO) },
                shape = RoundedCornerShape(12.dp),
                color = if (viewSelected) FreshBluePrimary else Color.Transparent,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("mode_view_info")
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Visibility,
                        contentDescription = strings.viewInfoMode,
                        tint = if (viewSelected) Color.White else FreshBlueDeepText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.viewInfoMode,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (viewSelected) Color.White else FreshBlueDeepText
                    )
                }
            }

            val enterSelected = currentMode == DashboardMode.ENTER_DATA && canEdit
            Surface(
                onClick = { onSelectMode(DashboardMode.ENTER_DATA) },
                shape = RoundedCornerShape(12.dp),
                color = if (enterSelected) FreshGreenAccent else PureWhiteSurface.copy(alpha = 0.7f),
                border = if (!enterSelected) BorderStroke(1.dp, SoftGoldBorder) else null,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("mode_enter_data")
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (canEdit) Icons.Outlined.EditNote else Icons.Outlined.Lock,
                        contentDescription = strings.enterDataMode,
                        tint = if (enterSelected) Color.White else FreshOrangeDeepText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.enterDataMode,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (enterSelected) Color.White else FreshOrangeDeepText
                    )
                }
            }
        }
    }
}

@Composable
fun SavingMonthSelectorBar(
    monthYearLabel: String,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = PureWhiteSurface,
        border = BorderStroke(1.dp, FreshSkyBlue.copy(alpha = 0.45f)),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onPreviousMonth,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("month_prev_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                    contentDescription = strings.backAction,
                    tint = FreshBluePrimary
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.CalendarMonth,
                    contentDescription = strings.savingMonthPrefix,
                    tint = FreshSkyBlue,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${strings.savingMonthPrefix} $monthYearLabel",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = FreshBlueDeepText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onNextMonth,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("month_next_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = strings.savingMonthPrefix,
                    tint = FreshBluePrimary
                )
            }
        }
    }
}

@Composable
private fun FinancialSummaryStripRow(
    icon: ImageVector,
    label: String,
    value: String,
    accentColor: Color,
    containerColor: Color,
    valueColor: Color,
    testTag: String,
    onClick: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, SoftGoldBorder),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .pressScaleFeedback(interactionSource)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = androidx.compose.material3.ripple(),
                            onClick = onClick
                        )
                } else {
                    Modifier
                }
            )
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(FreshOrangeContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = CrispInkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                ),
                color = valueColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DashboardFeatureTile(
    title: String,
    primaryValue: String,
    badgeText: String?,
    icon: ImageVector,
    accentColor: Color,
    badgeContainer: Color,
    badgeContent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tileInteraction = remember { MutableInteractionSource() }
    Card(
        onClick = onClick,
        interactionSource = tileInteraction,
        modifier = modifier.pressScaleFeedback(tileInteraction),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
        border = BorderStroke(1.dp, SoftGoldBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(badgeContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(19.dp)
                    )
                }
                if (badgeText != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = badgeContainer
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = badgeContent,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            maxLines = 1
                        )
                    }
                }
            }

            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = primaryValue,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp
                ),
                color = accentColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun OfficerEnterDataPanel(
    monthLabel: String,
    availableBalance: Double,
    pendingSavingsCount: Int,
    pendingEmiCount: Int,
    pendingLoanRequestsCount: Int,
    onQuickBorrowFunds: () -> Unit,
    onQuickCollectSaving: () -> Unit,
    onQuickDisburseLoan: () -> Unit,
    onQuickCollectEmi: () -> Unit,
    onQuickOtherTransaction: () -> Unit,
    onQuickAddMember: () -> Unit,
    onQuickAddNotice: () -> Unit,
    onReviewLoanRequests: () -> Unit
) {
    val strings = LocalAppStrings.current
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = FreshGreenContainer.copy(alpha = 0.75f)),
            border = BorderStroke(1.dp, FreshGreenAccent.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${strings.enterDataPanelTitle} ($monthLabel)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = FreshGreenDeepText
                    )
                    Text(
                        text = "${strings.availableBalanceLabel} ${ReportGenerator.formatRupees(availableBalance)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = FreshBlueDeepText
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            DashboardFeatureTile(
                title = strings.quickDisburseLoan,
                primaryValue = "नवीन कर्ज",
                badgeText = "1% / 2%",
                icon = Icons.Outlined.AddCard,
                accentColor = FreshBluePrimary,
                badgeContainer = FreshBlueLightContainer,
                badgeContent = FreshBlueDeepText,
                onClick = onQuickDisburseLoan,
                modifier = Modifier
                    .weight(1f)
                    .testTag("enter_disburse_loan")
            )
            DashboardFeatureTile(
                title = strings.quickBorrowFunds,
                primaryValue = "उसने घ्या",
                badgeText = "बाह्य निधी",
                icon = Icons.Outlined.AccountBalance,
                accentColor = FreshGreenAccent,
                badgeContainer = FreshGreenContainer,
                badgeContent = FreshGreenDeepText,
                onClick = onQuickBorrowFunds,
                modifier = Modifier
                    .weight(1f)
                    .testTag("enter_borrow_funds")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            DashboardFeatureTile(
                title = strings.quickCollectSaving,
                primaryValue = "बाकी: $pendingSavingsCount",
                badgeText = "जमा",
                icon = Icons.Outlined.Savings,
                accentColor = FreshGreenAccent,
                badgeContainer = FreshGreenContainer,
                badgeContent = FreshGreenDeepText,
                onClick = onQuickCollectSaving,
                modifier = Modifier
                    .weight(1f)
                    .testTag("enter_collect_saving")
            )
            DashboardFeatureTile(
                title = strings.quickCollectEmi,
                primaryValue = "बाकी: $pendingEmiCount",
                badgeText = "हप्ता+व्याज",
                icon = Icons.Outlined.Payments,
                accentColor = FreshSkyBlue,
                badgeContainer = FreshSkyContainer,
                badgeContent = FreshSkyDeepText,
                onClick = onQuickCollectEmi,
                modifier = Modifier
                    .weight(1f)
                    .testTag("enter_collect_emi")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            DashboardFeatureTile(
                title = strings.addMember,
                primaryValue = "सभासद नोंद",
                badgeText = "+",
                icon = Icons.Outlined.GroupAdd,
                accentColor = FreshBluePrimary,
                badgeContainer = FreshBlueLightContainer,
                badgeContent = FreshBlueDeepText,
                onClick = onQuickAddMember,
                modifier = Modifier
                    .weight(1f)
                    .testTag("enter_add_member")
            )
            DashboardFeatureTile(
                title = strings.quickOtherEntry,
                primaryValue = "रोजकीर्द",
                badgeText = "जमा/नावे",
                icon = Icons.Outlined.AccountBalanceWallet,
                accentColor = WarmGoldAccent,
                badgeContainer = SoftGoldChampagne,
                badgeContent = FreshOrangeDeepText,
                onClick = onQuickOtherTransaction,
                modifier = Modifier
                    .weight(1f)
                    .testTag("enter_other_tx")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            DashboardFeatureTile(
                title = strings.tileLoanRequestAndRisk,
                primaryValue = "मागणी: $pendingLoanRequestsCount",
                badgeText = "मंजुरी",
                icon = Icons.Outlined.Assessment,
                accentColor = FreshOrangeSecondary,
                badgeContainer = FreshOrangeContainer,
                badgeContent = FreshOrangeDeepText,
                onClick = onReviewLoanRequests,
                modifier = Modifier
                    .weight(1f)
                    .testTag("enter_review_requests")
            )
            DashboardFeatureTile(
                title = strings.quickAddNotice,
                primaryValue = "सूचना फलक",
                badgeText = "नियम",
                icon = Icons.Outlined.Campaign,
                accentColor = FreshSkyBlue,
                badgeContainer = FreshSkyContainer,
                badgeContent = FreshSkyDeepText,
                onClick = onQuickAddNotice,
                modifier = Modifier
                    .weight(1f)
                    .testTag("enter_add_notice")
            )
        }
    }
}
