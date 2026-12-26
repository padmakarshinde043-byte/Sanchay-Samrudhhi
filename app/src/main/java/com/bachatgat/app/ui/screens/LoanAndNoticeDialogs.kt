package com.bachatgat.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.bachatgat.app.data.export.ReportGenerator
import com.bachatgat.app.data.local.MemberEntity
import com.bachatgat.app.data.local.SavingGroupEntity
import com.bachatgat.app.data.model.ActiveLoanItem
import com.bachatgat.app.data.model.LoanInterestCalculator
import com.bachatgat.app.data.model.PendingEmiRow
import com.bachatgat.app.data.model.PendingSavingRow
import com.bachatgat.app.ui.components.fintechTextFieldColors
import com.bachatgat.app.ui.i18n.LocalAppStrings
import com.bachatgat.app.ui.theme.FreshBlueDeepText
import com.bachatgat.app.ui.theme.FreshBlueLightContainer
import com.bachatgat.app.ui.theme.FreshBluePrimary
import com.bachatgat.app.ui.theme.FreshGreenAccent
import com.bachatgat.app.ui.theme.FreshGreenContainer
import com.bachatgat.app.ui.theme.FreshGreenDeepText
import com.bachatgat.app.ui.theme.FreshOrangeContainer
import com.bachatgat.app.ui.theme.FreshOrangeDeepText
import com.bachatgat.app.ui.theme.FreshOrangeSecondary
import com.bachatgat.app.ui.theme.FreshSkyContainer
import com.bachatgat.app.ui.theme.PureWhiteSurface
import com.bachatgat.app.ui.theme.SoftGoldBorder
import com.bachatgat.app.ui.viewmodel.BachatGatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DisburseLoanDialog(
    activeGroup: SavingGroupEntity,
    members: List<MemberEntity>,
    availableBalance: Double,
    memberActiveLoanBalances: Map<String, Double> = emptyMap(),
    isDateEditable: (Long) -> Boolean,
    onOpenBorrowFunds: (shortfall: Double) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: (memberId: String, amount: Double, rate: Double, dateMillis: Long, note: String) -> Unit
) {
    val strings = LocalAppStrings.current
    var selectedMemberId by remember { mutableStateOf(members.firstOrNull()?.id.orEmpty()) }
    var memberMenuOpen by remember { mutableStateOf(false) }
    var amountText by remember { mutableStateOf("") }
    var selectedRateText by remember { mutableStateOf(formatNum(activeGroup.interestRatePercent)) }
    var dateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    val selectedMemberName = members.firstOrNull { it.id == selectedMemberId }?.name ?: strings.selectMember
    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0
    val parsedRate = selectedRateText.toDoubleOrNull() ?: activeGroup.interestRatePercent
    val safeAvailable = availableBalance.coerceAtLeast(0.0)
    val maxLimit = activeGroup.maxLoanLimit
    val existingMemberLoan = memberActiveLoanBalances[selectedMemberId] ?: 0.0
    val hasLoanLimit = maxLimit > 0.0
    val remainingEligibleLimit = if (hasLoanLimit) (maxLimit - existingMemberLoan).coerceAtLeast(0.0) else Double.MAX_VALUE
    val exceedsMaxLimit = hasLoanLimit && parsedAmount > remainingEligibleLimit + 0.009
    val isInsufficient = parsedAmount > safeAvailable + 0.009
    val shortfall = (parsedAmount - safeAvailable).coerceAtLeast(0.0)
    val dateLocked = !isDateEditable(dateMillis)
    val disburseDay = LoanInterestCalculator.dayOfMonthFromMillis(dateMillis)
    val isHalfMonthRule = disburseDay >= 16
    val disburseYearMonth = LoanInterestCalculator.yearMonthFromMillis(dateMillis)
    val firstMonthExpectedInterest = LoanInterestCalculator.calculateExpectedInterestForMonth(
        remainingPrincipal = parsedAmount,
        interestRatePercent = parsedRate,
        disbursedAtMillis = dateMillis,
        targetYearMonthKey = disburseYearMonth
    )
    val regularMonthlyInterest = LoanInterestCalculator.calculateFullMonthlyInterest(
        principalOrRemaining = parsedAmount,
        interestRatePercent = parsedRate
    )

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { dateMillis = it }
                    showDatePicker = false
                }) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(strings.cancel) }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = PureWhiteSurface,
        title = { Text(strings.recordLoanTitle, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (safeAvailable > 0.0) FreshGreenContainer else FreshOrangeContainer,
                    border = BorderStroke(
                        1.dp,
                        if (safeAvailable > 0.0) FreshGreenAccent.copy(alpha = 0.4f) else FreshOrangeSecondary.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${strings.availableBalanceLabel} ${ReportGenerator.formatRupees(safeAvailable)}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (safeAvailable > 0.0) FreshGreenDeepText else FreshOrangeDeepText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }

                if (members.isEmpty()) {
                    Text(strings.noMembersYet)
                } else {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = selectedMemberName,
                            onValueChange = {},
                            readOnly = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = fintechTextFieldColors(),
                            label = { Text(strings.selectMember) },
                            trailingIcon = {
                                Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = strings.selectMember)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { memberMenuOpen = true })
                        DropdownMenu(expanded = memberMenuOpen, onDismissRequest = { memberMenuOpen = false }) {
                            members.forEach { m ->
                                DropdownMenuItem(
                                    text = { Text(m.name) },
                                    onClick = {
                                        selectedMemberId = m.id
                                        memberMenuOpen = false
                                    }
                                )
                            }
                        }
                    }

                    if (hasLoanLimit) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (exceedsMaxLimit || remainingEligibleLimit <= 0.0) FreshOrangeContainer else FreshBlueLightContainer,
                            border = BorderStroke(
                                1.dp,
                                if (exceedsMaxLimit || remainingEligibleLimit <= 0.0) FreshOrangeSecondary.copy(alpha = 0.5f) else FreshBluePrimary.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "कमाल कर्ज मर्यादा: ${ReportGenerator.formatRupees(maxLimit)}  •  बाकी कर्ज: ${ReportGenerator.formatRupees(existingMemberLoan)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (exceedsMaxLimit || remainingEligibleLimit <= 0.0) FreshOrangeDeepText else FreshBlueDeepText
                                )
                                Text(
                                    text = "देता येणारी कमाल रक्कम: ${ReportGenerator.formatRupees(remainingEligibleLimit)}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (exceedsMaxLimit || remainingEligibleLimit <= 0.0) FreshOrangeDeepText else FreshGreenDeepText
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = {
                            amountText = it
                            showError = false
                        },
                        label = { Text(strings.colLoanAmount) },
                        shape = RoundedCornerShape(12.dp),
                        colors = fintechTextFieldColors(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        isError = showError || isInsufficient || exceedsMaxLimit,
                        supportingText = when {
                            exceedsMaxLimit -> ({ Text("कर्ज मर्यादेपेक्षा जास्त रक्कम आहे (कमाल: ${ReportGenerator.formatRupees(remainingEligibleLimit)})") })
                            isInsufficient -> ({ Text(strings.insufficientBalanceError) })
                            showError -> ({ Text(strings.invalidAmountError) })
                            else -> null
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("disburse_loan_amount_input")
                    )

                    if (isInsufficient || safeAvailable <= 0.0) {
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onOpenBorrowFunds(shortfall)
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, FreshOrangeSecondary.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = FreshOrangeDeepText),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("disburse_open_borrow_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AccountBalance,
                                contentDescription = strings.borrowFundsAction,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.borrowFundsAction)
                        }
                    }

                    Text(
                        text = strings.selectInterestRateLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            activeGroup.interestRatePercent to strings.regularRateLabel,
                            activeGroup.secondaryInterestRatePercent to strings.extraRateLabel
                        ).distinctBy { it.first }.forEach { (rate, label) ->
                            val rateStr = formatNum(rate)
                            val isRateSelected = selectedRateText == rateStr
                            FilterChip(
                                selected = isRateSelected,
                                onClick = { selectedRateText = rateStr },
                                shape = RoundedCornerShape(12.dp),
                                label = { Text("${BachatGatViewModel.formatRate(rate)} ($label)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FreshBlueLightContainer,
                                    selectedLabelColor = FreshBluePrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isRateSelected,
                                    borderColor = SoftGoldBorder,
                                    selectedBorderColor = FreshBluePrimary
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = selectedRateText,
                        onValueChange = { selectedRateText = it },
                        label = { Text(strings.colInterestRate) },
                        shape = RoundedCornerShape(12.dp),
                        colors = fintechTextFieldColors(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Outlined.CalendarToday, contentDescription = strings.date, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("${strings.date}: ${ReportGenerator.formatDate(dateMillis)}")
                    }

                    val ruleContainerColor = if (isHalfMonthRule) FreshOrangeContainer else FreshBlueLightContainer
                    val ruleBorderColor = if (isHalfMonthRule) FreshOrangeSecondary.copy(alpha = 0.5f) else FreshBluePrimary.copy(alpha = 0.4f)
                    val ruleTextColor = if (isHalfMonthRule) FreshOrangeDeepText else FreshBlueDeepText
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ruleContainerColor,
                        border = BorderStroke(1.dp, ruleBorderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("disburse_interest_rule_badge")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (isHalfMonthRule) strings.halfMonthInterestRuleBadge else strings.fullMonthInterestRuleBadge,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = ruleTextColor
                            )
                            if (parsedAmount > 0.0) {
                                val previewLine = if (isHalfMonthRule) {
                                    "${strings.firstMonthInterestLabel} ${ReportGenerator.formatRupees(firstMonthExpectedInterest)} • ${strings.nextMonthRegularInterestLabel} ${ReportGenerator.formatRupees(regularMonthlyInterest)}"
                                } else {
                                    "${strings.monthlyRegularInterestLabel} ${ReportGenerator.formatRupees(regularMonthlyInterest)}"
                                }
                                Text(
                                    text = previewLine,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = ruleTextColor
                                )
                            }
                        }
                    }

                    if (dateLocked) {
                        Text(
                            text = strings.monthLockedMessage,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = FreshOrangeDeepText
                        )
                    }

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text(strings.note) },
                        shape = RoundedCornerShape(12.dp),
                        colors = fintechTextFieldColors(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = members.isNotEmpty() && !isInsufficient && !exceedsMaxLimit && !dateLocked,
                onClick = {
                    val amt = amountText.toDoubleOrNull()
                    val rate = selectedRateText.toDoubleOrNull() ?: activeGroup.interestRatePercent
                    if (amt == null || amt <= 0.0 || selectedMemberId.isBlank()) {
                        showError = true
                    } else {
                        onConfirm(selectedMemberId, amt, rate, dateMillis, note)
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FreshBluePrimary),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("disburse_loan_save_button")
            ) { Text(strings.save) }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text(strings.cancel) }
        }
    )
}

@Composable
fun CollectSavingDialog(
    activeGroup: SavingGroupEntity,
    members: List<MemberEntity>,
    monthLabel: String,
    preselectedRow: PendingSavingRow?,
    onDismiss: () -> Unit,
    onConfirm: (memberId: String, savingAmount: Double, fineAmount: Double, note: String) -> Unit
) {
    val strings = LocalAppStrings.current
    var selectedMemberId by remember {
        mutableStateOf(preselectedRow?.memberId ?: members.firstOrNull()?.id.orEmpty())
    }
    var memberMenuOpen by remember { mutableStateOf(false) }
    var savingText by remember {
        mutableStateOf(formatNum(preselectedRow?.expectedAmount ?: activeGroup.monthlySavingAmount))
    }
    var fineText by remember {
        val f = preselectedRow?.calculatedFine ?: 0.0
        mutableStateOf(if (f > 0.0) formatNum(f) else "")
    }
    var note by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    val selectedMemberName = members.firstOrNull { it.id == selectedMemberId }?.name ?: strings.selectMember

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = PureWhiteSurface,
        title = { Text("${strings.quickCollectSaving} ($monthLabel)", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (members.isEmpty()) {
                    Text(strings.noMembersYet)
                } else {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = selectedMemberName,
                            onValueChange = {},
                            readOnly = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = fintechTextFieldColors(),
                            label = { Text(strings.selectMember) },
                            trailingIcon = {
                                Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = strings.selectMember)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { memberMenuOpen = true })
                        DropdownMenu(expanded = memberMenuOpen, onDismissRequest = { memberMenuOpen = false }) {
                            members.forEach { m ->
                                DropdownMenuItem(
                                    text = { Text(m.name) },
                                    onClick = {
                                        selectedMemberId = m.id
                                        memberMenuOpen = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = savingText,
                        onValueChange = {
                            savingText = it
                            showError = false
                        },
                        label = { Text(strings.monthlySavingDefault) },
                        shape = RoundedCornerShape(12.dp),
                        colors = fintechTextFieldColors(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        isError = showError,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("collect_saving_amount_input")
                    )

                    OutlinedTextField(
                        value = fineText,
                        onValueChange = { fineText = it },
                        label = { Text(strings.fineAmountLabel) },
                        placeholder = { Text("0") },
                        shape = RoundedCornerShape(12.dp),
                        colors = fintechTextFieldColors(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text(strings.note) },
                        shape = RoundedCornerShape(12.dp),
                        colors = fintechTextFieldColors(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = members.isNotEmpty(),
                onClick = {
                    val sav = savingText.toDoubleOrNull()
                    val fine = fineText.toDoubleOrNull() ?: 0.0
                    if (sav == null || sav <= 0.0 || selectedMemberId.isBlank()) {
                        showError = true
                    } else {
                        onConfirm(selectedMemberId, sav, fine.coerceAtLeast(0.0), note)
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FreshBluePrimary),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("collect_saving_save_button")
            ) { Text(strings.save) }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text(strings.cancel) }
        }
    )
}

@Composable
fun CollectEmiDialog(
    activeLoans: List<ActiveLoanItem>,
    monthLabel: String,
    preselectedRow: PendingEmiRow?,
    onDismiss: () -> Unit,
    onConfirm: (loanId: String, principalPaid: Double, interestPaid: Double, finePaid: Double, note: String) -> Unit
) {
    val strings = LocalAppStrings.current
    val initialLoan = preselectedRow?.let { row -> activeLoans.firstOrNull { it.loanId == row.loanId } }
        ?: activeLoans.firstOrNull()

    var selectedLoanId by remember { mutableStateOf(initialLoan?.loanId.orEmpty()) }
    var loanMenuOpen by remember { mutableStateOf(false) }
    var principalText by remember { mutableStateOf("") }
    var interestText by remember {
        mutableStateOf(
            formatNum(preselectedRow?.expectedInterest ?: initialLoan?.expectedMonthlyInterest ?: 0.0)
        )
    }
    var fineText by remember {
        val f = preselectedRow?.calculatedFine ?: 0.0
        mutableStateOf(if (f > 0.0) formatNum(f) else "")
    }
    var note by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    val selectedLoan = activeLoans.firstOrNull { it.loanId == selectedLoanId }
    val isHalfMonthApplied = selectedLoan?.isHalfMonthInterestApplied
        ?: preselectedRow?.takeIf { it.loanId == selectedLoanId }?.isHalfMonthInterestApplied
        ?: false

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = PureWhiteSurface,
        title = { Text("${strings.recordEmiTitle} ($monthLabel)", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (activeLoans.isEmpty()) {
                    Text(strings.noActiveLoansEmpty)
                } else {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = selectedLoan?.let {
                                "${it.memberName} • ${ReportGenerator.formatRupees(it.remainingPrincipal)} (${BachatGatViewModel.formatRate(it.interestRatePercent)})"
                            } ?: strings.noActiveLoansEmpty,
                            onValueChange = {},
                            readOnly = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = fintechTextFieldColors(),
                            label = { Text(strings.colLoan) },
                            trailingIcon = {
                                Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = strings.colLoan)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { loanMenuOpen = true })
                        DropdownMenu(expanded = loanMenuOpen, onDismissRequest = { loanMenuOpen = false }) {
                            activeLoans.forEach { loan ->
                                DropdownMenuItem(
                                    text = {
                                        Text("${loan.memberName} — ${ReportGenerator.formatRupees(loan.remainingPrincipal)} (${BachatGatViewModel.formatRate(loan.interestRatePercent)})")
                                    },
                                    onClick = {
                                        selectedLoanId = loan.loanId
                                        interestText = formatNum(loan.expectedMonthlyInterest)
                                        loanMenuOpen = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = principalText,
                        onValueChange = {
                            principalText = it
                            showError = false
                        },
                        label = { Text(strings.principalRepayLabel) },
                        placeholder = { Text("उदा. 1000") },
                        supportingText = {
                            Text(
                                text = strings.interestOnlyHelperHint,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = fintechTextFieldColors(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("collect_emi_principal_input")
                    )

                    OutlinedTextField(
                        value = interestText,
                        onValueChange = {
                            interestText = it
                            showError = false
                        },
                        label = { Text(strings.interestAmountLabel) },
                        shape = RoundedCornerShape(12.dp),
                        colors = fintechTextFieldColors(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("collect_emi_interest_input")
                    )

                    if (isHalfMonthApplied) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = FreshOrangeContainer,
                            border = BorderStroke(1.dp, FreshOrangeSecondary.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("collect_emi_half_month_notice")
                        ) {
                            Text(
                                text = strings.halfMonthEmiNotice,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = FreshOrangeDeepText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = fineText,
                        onValueChange = { fineText = it },
                        label = { Text(strings.fineAmountLabel) },
                        shape = RoundedCornerShape(12.dp),
                        colors = fintechTextFieldColors(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (showError) {
                        Text(
                            text = strings.invalidAmountError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text(strings.note) },
                        shape = RoundedCornerShape(12.dp),
                        colors = fintechTextFieldColors(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = activeLoans.isNotEmpty(),
                onClick = {
                    val principal = principalText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                    val interest = interestText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                    val fine = fineText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                    if (selectedLoanId.isBlank() || (principal + interest + fine <= 0.0)) {
                        showError = true
                    } else {
                        onConfirm(selectedLoanId, principal, interest, fine, note)
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FreshBluePrimary),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("collect_emi_save_button")
            ) { Text(strings.save) }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text(strings.cancel) }
        }
    )
}

@Composable
fun AddNoticeDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, content: String) -> Unit
) {
    val strings = LocalAppStrings.current
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = PureWhiteSurface,
        title = { Text(strings.addNoticeAction, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        showError = false
                    },
                    label = { Text(strings.noticeTitleLabel) },
                    shape = RoundedCornerShape(12.dp),
                    colors = fintechTextFieldColors(),
                    isError = showError && title.isBlank(),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("notice_title_input")
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = {
                        content = it
                        showError = false
                    },
                    label = { Text(strings.noticeContentLabel) },
                    shape = RoundedCornerShape(12.dp),
                    colors = fintechTextFieldColors(),
                    isError = showError && content.isBlank(),
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("notice_content_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank() || content.isBlank()) {
                        showError = true
                    } else {
                        onSave(title, content)
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FreshBluePrimary),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("notice_save_button")
            ) { Text(strings.save) }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text(strings.cancel) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BorrowFundsDialog(
    initialAmount: Double = 0.0,
    isDateEditable: (Long) -> Boolean,
    onDismiss: () -> Unit,
    onConfirm: (
        sourceLabel: String,
        lenderName: String,
        contactInfo: String,
        amount: Double,
        interestRatePercent: Double?,
        repaymentDueNote: String,
        dateMillis: Long,
        extraNote: String
    ) -> Unit
) {
    val strings = LocalAppStrings.current
    val sourceOptions = listOf(
        strings.borrowSourceGroup,
        strings.borrowSourceBank,
        strings.borrowSourceOther
    )
    var selectedSource by remember { mutableStateOf(sourceOptions.first()) }
    var lenderName by remember { mutableStateOf("") }
    var contactInfo by remember { mutableStateOf("") }
    var amountText by remember(initialAmount) {
        mutableStateOf(if (initialAmount > 0.0) formatNum(initialAmount) else "")
    }
    var interestRateText by remember { mutableStateOf("") }
    var repaymentDueNote by remember { mutableStateOf("") }
    var extraNote by remember { mutableStateOf("") }
    var dateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }

    val dateLocked = !isDateEditable(dateMillis)

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { dateMillis = it }
                    showDatePicker = false
                }) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(strings.cancel) }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = PureWhiteSurface,
        title = { Text(strings.borrowFundsTitle, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = strings.borrowSourceLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    sourceOptions.forEach { src ->
                        val isSrcSelected = selectedSource == src
                        FilterChip(
                            selected = isSrcSelected,
                            onClick = { selectedSource = src },
                            shape = RoundedCornerShape(12.dp),
                            label = { Text(src) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FreshBlueLightContainer,
                                selectedLabelColor = FreshBluePrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSrcSelected,
                                borderColor = SoftGoldBorder,
                                selectedBorderColor = FreshBluePrimary
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = lenderName,
                    onValueChange = {
                        lenderName = it
                        showError = false
                    },
                    label = { Text(strings.borrowLenderNameLabel) },
                    shape = RoundedCornerShape(12.dp),
                    colors = fintechTextFieldColors(),
                    isError = showError && lenderName.isBlank(),
                    supportingText = if (showError && lenderName.isBlank()) {
                        { Text(strings.requiredFieldError) }
                    } else null,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("borrow_lender_input")
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        showError = false
                    },
                    label = { Text(strings.amount) },
                    shape = RoundedCornerShape(12.dp),
                    colors = fintechTextFieldColors(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = showError && (amountText.toDoubleOrNull() ?: 0.0) <= 0.0,
                    supportingText = if (showError && (amountText.toDoubleOrNull() ?: 0.0) <= 0.0) {
                        { Text(strings.invalidAmountError) }
                    } else null,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("borrow_amount_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = interestRateText,
                        onValueChange = { interestRateText = it },
                        label = { Text(strings.borrowInterestRateLabel) },
                        shape = RoundedCornerShape(12.dp),
                        colors = fintechTextFieldColors(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = repaymentDueNote,
                        onValueChange = { repaymentDueNote = it },
                        label = { Text(strings.borrowDueNoteLabel) },
                        shape = RoundedCornerShape(12.dp),
                        colors = fintechTextFieldColors(),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = contactInfo,
                    onValueChange = { contactInfo = it },
                    label = { Text(strings.borrowContactLabel) },
                    shape = RoundedCornerShape(12.dp),
                    colors = fintechTextFieldColors(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Outlined.CalendarToday, contentDescription = strings.date, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${strings.date}: ${ReportGenerator.formatDate(dateMillis)}")
                }

                if (dateLocked) {
                    Text(
                        text = strings.monthLockedMessage,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = FreshOrangeDeepText
                    )
                }

                OutlinedTextField(
                    value = extraNote,
                    onValueChange = { extraNote = it },
                    label = { Text(strings.note) },
                    shape = RoundedCornerShape(12.dp),
                    colors = fintechTextFieldColors(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = !dateLocked,
                onClick = {
                    val amt = amountText.toDoubleOrNull()
                    if (lenderName.isBlank() || amt == null || amt <= 0.0) {
                        showError = true
                    } else {
                        onConfirm(
                            selectedSource,
                            lenderName,
                            contactInfo,
                            amt,
                            interestRateText.toDoubleOrNull(),
                            repaymentDueNote,
                            dateMillis,
                            extraNote
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = FreshGreenAccent,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("borrow_funds_save_button")
            ) { Text(strings.save) }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text(strings.cancel) }
        }
    )
}

private fun formatNum(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()
