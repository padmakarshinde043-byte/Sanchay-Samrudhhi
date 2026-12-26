package com.bachatgat.app.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bachatgat.app.data.export.ReportGenerator
import com.bachatgat.app.data.model.ConsolidatedGroupOpeningInput
import com.bachatgat.app.data.model.ConsolidatedMemberOpeningRow
import com.bachatgat.app.data.model.ConsolidatedOpeningMapper
import com.bachatgat.app.ui.components.fintechTextFieldColors
import com.bachatgat.app.ui.components.pressScaleFeedback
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
import com.bachatgat.app.ui.theme.FreshSkyBlue
import com.bachatgat.app.ui.theme.FreshSkyContainer
import com.bachatgat.app.ui.theme.FreshSkyDeepText
import com.bachatgat.app.ui.theme.PureWhiteSurface
import com.bachatgat.app.ui.theme.SoftGoldBorder
import com.bachatgat.app.ui.theme.SoftGoldChampagne
import com.bachatgat.app.ui.viewmodel.BachatGatUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class EditableMemberOpeningFields(
    val memberId: String,
    val memberName: String,
    val totalSaving: String,
    val extraSaving: String,
    val savingRefund: String,
    val totalLoanTaken: String,
    val totalLoanRepaid: String,
    val loanInterestRate: Double,
    val totalInterestPaid: String,
    val totalFinePaid: String,
    val totalOtherInflow: String
)

private enum class OpeningDatePickerTarget {
    ESTABLISHMENT,
    CUTOFF
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConsolidatedOpeningScreen(
    uiState: BachatGatUiState,
    initialInput: ConsolidatedGroupOpeningInput,
    onQuickAddMember: () -> Unit,
    onSaveConsolidated: (ConsolidatedGroupOpeningInput) -> Unit,
    onFinalizeConsolidated: (ConsolidatedGroupOpeningInput) -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val activeGroup = uiState.activeGroup ?: return
    val isFinalized = activeGroup.openingFinalized
    val regularRate = activeGroup.interestRatePercent.takeIf { it > 0.0 } ?: 1.0
    val secondaryRate = activeGroup.secondaryInterestRatePercent.takeIf { it > 0.0 } ?: 2.0

    var currentStep by remember { mutableIntStateOf(1) }

    BackHandler {
        if (currentStep > 1) {
            currentStep--
        } else {
            onBack()
        }
    }

    var establishmentDateMillis by remember(initialInput) {
        mutableLongStateOf(initialInput.establishmentDateMillis)
    }
    var cutoffDateMillis by remember(initialInput) {
        mutableLongStateOf(initialInput.cutoffDateMillis)
    }

    val initialRecon = remember(initialInput) {
        ConsolidatedOpeningMapper.computeReconciliation(initialInput)
    }

    var bankBalanceText by remember(initialInput) { mutableStateOf(formatInputNumber(initialInput.bankBalance)) }
    var simpleCashInHandText by remember(initialInput) {
        val initCash = if (initialInput.hasExistingOpeningData) {
            initialRecon.calculatedCashInHand.coerceAtLeast(0.0)
        } else {
            0.0
        }
        mutableStateOf(formatInputNumber(initCash))
    }
    var bankLoanTakenText by remember(initialInput) { mutableStateOf(formatInputNumber(initialInput.bankLoanTaken)) }
    var bankLoanRepaidText by remember(initialInput) { mutableStateOf(formatInputNumber(initialInput.bankLoanRepaid)) }
    var bankIntRecText by remember(initialInput) { mutableStateOf(formatInputNumber(initialInput.bankInterestReceived)) }
    var bankIntPaidText by remember(initialInput) { mutableStateOf(formatInputNumber(initialInput.bankInterestPaid)) }
    var groupExpenseText by remember(initialInput) { mutableStateOf(formatInputNumber(initialInput.totalGroupExpense)) }
    var groupOtherIncomeText by remember(initialInput) { mutableStateOf(formatInputNumber(initialInput.totalGroupOtherIncome)) }

    var showExtraSavingFields by remember(initialInput) {
        mutableStateOf(initialInput.memberRows.any { it.extraSaving > 0.0 || it.savingRefund > 0.0 })
    }
    var showDetailedLoanFields by remember(initialInput) {
        mutableStateOf(
            initialInput.memberRows.any {
                it.totalLoanRepaid > 0.0 || it.totalInterestPaid > 0.0 || it.totalFinePaid > 0.0 || it.totalOtherInflow > 0.0
            }
        )
    }
    var showAdvancedGroupFields by remember(initialInput) {
        mutableStateOf(
            initialInput.bankLoanRepaid > 0.0 ||
                initialInput.bankInterestReceived > 0.0 ||
                initialInput.bankInterestPaid > 0.0
        )
    }

    val memberFields = remember(initialInput) {
        mutableStateMapOf<String, EditableMemberOpeningFields>().apply {
            initialInput.memberRows.forEach { row ->
                put(row.memberId, row.toEditableFields())
            }
        }
    }

    LaunchedEffect(uiState.members) {
        uiState.members.forEach { m ->
            val existing = memberFields[m.id]
            if (existing == null) {
                memberFields[m.id] = EditableMemberOpeningFields(
                    memberId = m.id,
                    memberName = m.name,
                    totalSaving = "",
                    extraSaving = "",
                    savingRefund = "",
                    totalLoanTaken = "",
                    totalLoanRepaid = "",
                    loanInterestRate = regularRate,
                    totalInterestPaid = "",
                    totalFinePaid = "",
                    totalOtherInflow = ""
                )
            } else if (existing.memberName != m.name) {
                memberFields[m.id] = existing.copy(memberName = m.name)
            }
        }
    }

    var activeDatePicker by remember { mutableStateOf<OpeningDatePickerTarget?>(null) }
    var showQuickFillDialog by remember { mutableStateOf(false) }
    var showConfirmSaveDialog by remember { mutableStateOf(false) }
    var showConfirmFinalizeDialog by remember { mutableStateOf(false) }

    val currentInput = remember(
        establishmentDateMillis,
        cutoffDateMillis,
        bankBalanceText,
        simpleCashInHandText,
        bankLoanTakenText,
        bankLoanRepaidText,
        bankIntRecText,
        bankIntPaidText,
        groupExpenseText,
        groupOtherIncomeText,
        showAdvancedGroupFields,
        uiState.members,
        memberFields.toMap()
    ) {
        val orderedRows = uiState.members.map { m ->
            val f = memberFields[m.id]
            ConsolidatedMemberOpeningRow(
                memberId = m.id,
                memberName = m.name,
                totalSaving = parseNonNegDouble(f?.totalSaving),
                extraSaving = parseNonNegDouble(f?.extraSaving),
                savingRefund = parseNonNegDouble(f?.savingRefund),
                totalLoanTaken = parseNonNegDouble(f?.totalLoanTaken),
                totalLoanRepaid = parseNonNegDouble(f?.totalLoanRepaid),
                loanInterestRate = f?.loanInterestRate ?: regularRate,
                totalInterestPaid = parseNonNegDouble(f?.totalInterestPaid),
                totalFinePaid = parseNonNegDouble(f?.totalFinePaid),
                totalOtherInflow = parseNonNegDouble(f?.totalOtherInflow)
            )
        }

        val bankBal = parseNonNegDouble(bankBalanceText)
        val bTaken = parseNonNegDouble(bankLoanTakenText)
        val bRepaid = parseNonNegDouble(bankLoanRepaidText)
        val bIntRec = parseNonNegDouble(bankIntRecText)
        val bIntPaid = parseNonNegDouble(bankIntPaidText)

        val (resolvedExpense, resolvedOtherIncome) = if (showAdvancedGroupFields) {
            parseNonNegDouble(groupExpenseText) to parseNonNegDouble(groupOtherIncomeText)
        } else {
            val desiredCash = parseNonNegDouble(simpleCashInHandText)
            val mInflows = orderedRows.sumOf {
                it.totalSaving.coerceAtLeast(0.0) +
                    it.extraSaving.coerceAtLeast(0.0) +
                    it.totalLoanRepaid.coerceAtLeast(0.0) +
                    it.totalInterestPaid.coerceAtLeast(0.0) +
                    it.totalFinePaid.coerceAtLeast(0.0) +
                    it.totalOtherInflow.coerceAtLeast(0.0)
            }
            val mOutflows = orderedRows.sumOf {
                it.totalLoanTaken.coerceAtLeast(0.0) + it.savingRefund.coerceAtLeast(0.0)
            }
            val baseInflows = mInflows + bTaken + bIntRec
            val baseOutflows = mOutflows + bRepaid + bIntPaid
            val netSurplus = (bankBal + desiredCash) - (baseInflows - baseOutflows)
            if (netSurplus >= 0.0) {
                0.0 to netSurplus
            } else {
                (-netSurplus) to 0.0
            }
        }

        ConsolidatedGroupOpeningInput(
            establishmentDateMillis = establishmentDateMillis,
            cutoffDateMillis = cutoffDateMillis,
            bankBalance = bankBal,
            bankLoanTaken = bTaken,
            bankLoanRepaid = bRepaid,
            bankInterestReceived = bIntRec,
            bankInterestPaid = bIntPaid,
            totalGroupExpense = resolvedExpense,
            totalGroupOtherIncome = resolvedOtherIncome,
            memberRows = orderedRows,
            hasExistingOpeningData = initialInput.hasExistingOpeningData
        )
    }

    val recon = remember(currentInput) {
        ConsolidatedOpeningMapper.computeReconciliation(currentInput)
    }
    val hasLoanRepaidError = remember(currentInput) {
        currentInput.memberRows.any { it.totalLoanRepaid > it.totalLoanTaken + 0.009 }
    }

    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.US) }
    val stepTitles = remember {
        listOf(
            "१. तारखा व सभासद",
            "२. आजपर्यंतची बचत",
            "३. बाकी असलेले कर्ज",
            "४. बँक व हाती रोख"
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header + 4-Step Progress Bar
            item(key = "wizard_header") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PureWhiteSurface,
                    border = BorderStroke(1.dp, SoftGoldBorder),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    if (currentStep > 1) currentStep-- else onBack()
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("consolidated_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                    contentDescription = strings.backAction,
                                    tint = FreshBluePrimary
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.consolidatedOpeningTitle,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = FreshBlueDeepText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "प्रश्न $currentStep / 4 • ${stepTitles[currentStep - 1]}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = FreshGreenDeepText
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isFinalized) FreshGreenContainer else FreshBlueLightContainer
                            ) {
                                Text(
                                    text = if (isFinalized) "अंतिम" else "$currentStep / 4",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (isFinalized) FreshGreenDeepText else FreshBlueDeepText,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { currentStep / 4f },
                            color = FreshGreenAccent,
                            trackColor = SoftGoldChampagne,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            stepTitles.forEachIndexed { idx, title ->
                                val stepNum = idx + 1
                                val isSelected = currentStep == stepNum
                                val isDone = stepNum < currentStep
                                Surface(
                                    onClick = { currentStep = stepNum },
                                    shape = RoundedCornerShape(8.dp),
                                    color = when {
                                        isSelected -> FreshBluePrimary
                                        isDone -> FreshGreenContainer
                                        else -> SoftGoldChampagne.copy(alpha = 0.65f)
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = title.substringBefore(".") + ".",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = when {
                                            isSelected -> Color.White
                                            isDone -> FreshGreenDeepText
                                            else -> FreshBlueDeepText
                                        },
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (isFinalized) {
                item(key = "finalized_banner") {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = FreshOrangeContainer,
                        border = BorderStroke(1.dp, FreshOrangeSecondary.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WarningAmber,
                                contentDescription = "फायनलाईज झाले",
                                tint = FreshOrangeDeepText,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "वन-टाइम सेटअप फायनलाईज झालेला आहे. यामध्ये आता बदल करता येणार नाहीत. चुकीने फायनलाईज झाले असल्यास सुपर अ‍ॅडमिनकडून रिसेट करून घ्या.",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = FreshOrangeDeepText
                            )
                        }
                    }
                }
            } else if (initialInput.hasExistingOpeningData && currentStep == 1) {
                item(key = "draft_notice") {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = FreshSkyContainer,
                        border = BorderStroke(1.dp, FreshSkyBlue.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = FreshBluePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.consolidatedExistingNotice,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = FreshSkyDeepText
                            )
                        }
                    }
                }
            }

            when (currentStep) {
                // QUESTION 1: Group Start Date, Cut-off Date & Members List
                1 -> {
                    item(key = "q1_dates") {
                        QuestionCard(
                            questionNumber = "प्रश्न १",
                            questionTitle = "तुमचा बचत गट कधी सुरू झाला आणि कोणत्या तारखेपर्यंतचा जुना हिशोब भरायचा आहे?",
                            helperText = "येथे मागील महिन्याची शेवटची तारीख निवडा, म्हणजे चालू महिन्यापासून नियमित नोंदी करता येतील."
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OpeningDateChip(
                                    label = strings.masterRegisterEstDateLabel,
                                    dateText = dateFormatter.format(Date(establishmentDateMillis)),
                                    bgColor = SoftGoldChampagne.copy(alpha = 0.75f),
                                    borderColor = SoftGoldBorder,
                                    textColor = FreshOrangeDeepText,
                                    enabled = !isFinalized,
                                    onClick = { activeDatePicker = OpeningDatePickerTarget.ESTABLISHMENT },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("consolidated_pick_est_date")
                                )
                                OpeningDateChip(
                                    label = strings.consolidatedCutoffDateLabel,
                                    dateText = dateFormatter.format(Date(cutoffDateMillis)),
                                    bgColor = FreshBlueLightContainer.copy(alpha = 0.75f),
                                    borderColor = FreshBluePrimary.copy(alpha = 0.45f),
                                    textColor = FreshBlueDeepText,
                                    enabled = !isFinalized,
                                    onClick = { activeDatePicker = OpeningDatePickerTarget.CUTOFF },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("consolidated_pick_cutoff_date")
                                )
                            }
                        }
                    }

                    item(key = "q1_members") {
                        QuestionCard(
                            questionNumber = "सभासद यादी",
                            questionTitle = "सध्या गटात कोण कोण सभासद आहेत?",
                            helperText = "जर काही सभासद जोडायचे राहिले असतील, तर खालील बटनावर दाबून जोडा."
                        ) {
                            val addMemberInteraction = remember { MutableInteractionSource() }
                            FilledTonalButton(
                                onClick = onQuickAddMember,
                                enabled = !isFinalized,
                                interactionSource = addMemberInteraction,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = FreshBlueLightContainer,
                                    contentColor = FreshBlueDeepText
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .pressScaleFeedback(addMemberInteraction, enabled = !isFinalized)
                                    .testTag("consolidated_add_member_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.GroupAdd,
                                    contentDescription = strings.addMember,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${strings.addMember} (एकूण: ${uiState.members.size})",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                                )
                            }

                            if (uiState.members.isEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = SoftGoldChampagne.copy(alpha = 0.6f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = strings.noMembersYet,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = FreshOrangeDeepText,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    uiState.members.forEachIndexed { idx, member ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    if (idx % 2 == 0) PureWhiteSurface else SoftGoldChampagne.copy(alpha = 0.45f),
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${idx + 1}.",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = FreshBluePrimary,
                                                modifier = Modifier.width(28.dp)
                                            )
                                            Text(
                                                text = member.name,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // QUESTION 2: Member Savings So Far
                2 -> {
                    item(key = "q2_intro") {
                        QuestionCard(
                            questionNumber = "प्रश्न २",
                            questionTitle = "निवडलेल्या तारखेपर्यंत प्रत्येक सभासदाची एकूण बचत किती जमा झाली आहे?",
                            helperText = "जर सर्व सभासदांची बचत सारखी असेल, तर खालील हिरवे बटण दाबून एका क्लिकमध्ये सर्वांची बचत भरा."
                        ) {
                            val quickFillInteraction = remember { MutableInteractionSource() }
                            Button(
                                onClick = { showQuickFillDialog = true },
                                enabled = !isFinalized && uiState.members.isNotEmpty(),
                                interactionSource = quickFillInteraction,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FreshGreenAccent,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .pressScaleFeedback(quickFillInteraction, enabled = !isFinalized && uiState.members.isNotEmpty())
                                    .testTag("consolidated_quick_fill_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoFixHigh,
                                    contentDescription = strings.consolidatedQuickFillButton,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.consolidatedQuickFillButton,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
                                )
                            }

                            Surface(
                                onClick = { showExtraSavingFields = !showExtraSavingFields },
                                shape = RoundedCornerShape(10.dp),
                                color = SoftGoldChampagne.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, SoftGoldBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "जास्तीची बचत किंवा परत दिलेली बचत भरायची आहे का? (ऐच्छिक)",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = FreshBlueDeepText,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = if (showExtraSavingFields) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                        contentDescription = null,
                                        tint = FreshBlueDeepText
                                    )
                                }
                            }
                        }
                    }

                    itemsIndexed(uiState.members, key = { _, m -> "q2_${m.id}" }) { idx, member ->
                        val f = memberFields[member.id] ?: emptyEditableMember(member.id, member.name, regularRate)
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                            border = BorderStroke(1.dp, SoftGoldBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "${idx + 1}. ${member.name}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = FreshBlueDeepText,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    NumericOpeningField(
                                        label = "एकूण बचत (₹)",
                                        value = f.totalSaving,
                                        enabled = !isFinalized,
                                        onValueChange = { memberFields[member.id] = f.copy(totalSaving = filterDecimal(it)) },
                                        modifier = Modifier.width(142.dp)
                                    )
                                }

                                if (showExtraSavingFields) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        NumericOpeningField(
                                            label = "जास्तीची बचत (₹)",
                                            value = f.extraSaving,
                                            enabled = !isFinalized,
                                            onValueChange = { memberFields[member.id] = f.copy(extraSaving = filterDecimal(it)) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        NumericOpeningField(
                                            label = "बचत परत दिली (₹)",
                                            value = f.savingRefund,
                                            enabled = !isFinalized,
                                            onValueChange = { memberFields[member.id] = f.copy(savingRefund = filterDecimal(it)) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "q2_total") {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = FreshGreenContainer,
                            border = BorderStroke(1.dp, FreshGreenAccent.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ReconLineRow(
                                label = "गटाची एकूण जमा बचत:",
                                value = ReportGenerator.formatRupees(recon.netSavings),
                                valueColor = FreshGreenDeepText
                            )
                        }
                    }
                }

                // QUESTION 3: Remaining Member Loans
                3 -> {
                    item(key = "q3_intro") {
                        QuestionCard(
                            questionNumber = "प्रश्न ३",
                            questionTitle = "सध्या कोणत्या सभासदाकडे गटाचे कर्ज बाकी आहे का?",
                            helperText = "फक्त आज येणे असलेले बाकी कर्ज व त्याचा व्याजदर (1% किंवा 2%) निवडा. ज्यांच्याकडे कर्ज नाही त्यांचे रकाने रिकामे सोडा."
                        ) {
                            Surface(
                                onClick = { showDetailedLoanFields = !showDetailedLoanFields },
                                shape = RoundedCornerShape(10.dp),
                                color = SoftGoldChampagne.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, SoftGoldBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "मागील घेतलेले/परतफेड कर्ज, व्याज व दंड सविस्तर भरायचे आहे का? (ऐच्छिक)",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = FreshBlueDeepText,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = if (showDetailedLoanFields) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                        contentDescription = null,
                                        tint = FreshBlueDeepText
                                    )
                                }
                            }
                        }
                    }

                    itemsIndexed(uiState.members, key = { _, m -> "q3_${m.id}" }) { idx, member ->
                        val f = memberFields[member.id] ?: emptyEditableMember(member.id, member.name, regularRate)
                        val taken = parseNonNegDouble(f.totalLoanTaken)
                        val repaid = parseNonNegDouble(f.totalLoanRepaid)
                        val remLoan = (taken - repaid).coerceAtLeast(0.0)
                        val isLoanErr = repaid > taken + 0.009

                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                            border = BorderStroke(1.dp, if (isLoanErr) FreshOrangeSecondary else SoftGoldBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${idx + 1}. ${member.name}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = FreshBlueDeepText,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val rateLabel = if (f.loanInterestRate % 1.0 == 0.0) {
                                            "व्याजदर: ${f.loanInterestRate.toInt()}%"
                                        } else {
                                            "व्याजदर: ${f.loanInterestRate}%"
                                        }
                                        Surface(
                                            onClick = {
                                                if (!isFinalized) {
                                                    val nextRate = if (kotlin.math.abs(f.loanInterestRate - regularRate) < 0.05) {
                                                        secondaryRate
                                                    } else {
                                                        regularRate
                                                    }
                                                    memberFields[member.id] = f.copy(loanInterestRate = nextRate)
                                                }
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            color = FreshBlueLightContainer,
                                            modifier = Modifier.padding(top = 4.dp)
                                        ) {
                                            Text(
                                                text = "$rateLabel (बदला)",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                color = FreshBlueDeepText,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    if (!showDetailedLoanFields) {
                                        NumericOpeningField(
                                            label = "बाकी कर्ज (₹)",
                                            value = formatInputNumber(remLoan),
                                            enabled = !isFinalized,
                                            onValueChange = { raw ->
                                                val newRem = parseNonNegDouble(filterDecimal(raw))
                                                val updatedTaken = newRem + repaid
                                                memberFields[member.id] = f.copy(
                                                    totalLoanTaken = formatInputNumber(updatedTaken)
                                                )
                                            },
                                            modifier = Modifier.width(142.dp)
                                        )
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (remLoan > 0.0) FreshOrangeContainer else FreshGreenContainer
                                        ) {
                                            Text(
                                                text = "बाकी: ${ReportGenerator.formatRupees(remLoan)}",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = if (remLoan > 0.0) FreshOrangeDeepText else FreshGreenDeepText,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                if (showDetailedLoanFields) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        NumericOpeningField(
                                            label = "घेतलेले कर्ज (₹)",
                                            value = f.totalLoanTaken,
                                            enabled = !isFinalized,
                                            onValueChange = { memberFields[member.id] = f.copy(totalLoanTaken = filterDecimal(it)) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        NumericOpeningField(
                                            label = "परतफेड कर्ज (₹)",
                                            value = f.totalLoanRepaid,
                                            enabled = !isFinalized,
                                            isError = isLoanErr,
                                            onValueChange = { memberFields[member.id] = f.copy(totalLoanRepaid = filterDecimal(it)) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        NumericOpeningField(
                                            label = "भरलेले व्याज (₹)",
                                            value = f.totalInterestPaid,
                                            enabled = !isFinalized,
                                            onValueChange = { memberFields[member.id] = f.copy(totalInterestPaid = filterDecimal(it)) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        NumericOpeningField(
                                            label = "दंड (₹)",
                                            value = f.totalFinePaid,
                                            enabled = !isFinalized,
                                            onValueChange = { memberFields[member.id] = f.copy(totalFinePaid = filterDecimal(it)) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        NumericOpeningField(
                                            label = "इतर जमा (₹)",
                                            value = f.totalOtherInflow,
                                            enabled = !isFinalized,
                                            onValueChange = { memberFields[member.id] = f.copy(totalOtherInflow = filterDecimal(it)) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (isLoanErr) {
                                        Text(
                                            text = strings.consolidatedLoanRepaidExceedsError,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = FreshOrangeDeepText
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "q3_total") {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = FreshBlueLightContainer,
                            border = BorderStroke(1.dp, FreshBluePrimary.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ReconLineRow(
                                label = "एकूण सभासद येणे कर्ज बाकी:",
                                value = ReportGenerator.formatRupees(recon.totalOutstandingLoans),
                                valueColor = FreshBlueDeepText
                            )
                        }
                    }
                }

                // QUESTION 4: Bank Balance, Cash in Hand, External Debt & Final Check
                4 -> {
                    item(key = "q4_bank_cash") {
                        QuestionCard(
                            questionNumber = "प्रश्न ४",
                            questionTitle = "निवडलेल्या तारखेला गटाकडे बँकेत किती पैसे आहेत आणि हातात रोख किती आहे?",
                            helperText = "खाली बँकेची शिल्लक आणि हातातील रोख टाका; गटाचा आतापर्यंतचा नफा व ताळेबंद आपोआप जुळवला जाईल."
                        ) {
                            NumericOpeningField(
                                label = strings.consolidatedBankBalanceLabel,
                                value = bankBalanceText,
                                enabled = !isFinalized,
                                onValueChange = { bankBalanceText = filterDecimal(it) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("consolidated_bank_balance_input")
                            )

                            if (!showAdvancedGroupFields) {
                                NumericOpeningField(
                                    label = "हातातील रोख शिल्लक (₹)",
                                    value = simpleCashInHandText,
                                    enabled = !isFinalized,
                                    onValueChange = { simpleCashInHandText = filterDecimal(it) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("consolidated_cash_in_hand_input")
                                )

                                val repaidBank = parseNonNegDouble(bankLoanRepaidText)
                                val currentRemExtDebt = (parseNonNegDouble(bankLoanTakenText) - repaidBank).coerceAtLeast(0.0)
                                NumericOpeningField(
                                    label = "बँक / बाह्य बाकी कर्ज (नसल्यास 0 सोडा) (₹)",
                                    value = formatInputNumber(currentRemExtDebt),
                                    enabled = !isFinalized,
                                    onValueChange = { raw ->
                                        val remDebt = parseNonNegDouble(filterDecimal(raw))
                                        bankLoanTakenText = formatInputNumber(remDebt + repaidBank)
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Surface(
                                onClick = {
                                    if (!showAdvancedGroupFields) {
                                        // Sync auto-calculated values into manual text boxes when opening advanced details
                                        groupExpenseText = formatInputNumber(currentInput.totalGroupExpense)
                                        groupOtherIncomeText = formatInputNumber(currentInput.totalGroupOtherIncome)
                                    }
                                    showAdvancedGroupFields = !showAdvancedGroupFields
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = SoftGoldChampagne.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, SoftGoldBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "सविस्तर बँक व्याज व गट खर्च तपशील स्वतः भरायचा आहे का? (ऐच्छिक)",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = FreshBlueDeepText,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = if (showAdvancedGroupFields) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                        contentDescription = null,
                                        tint = FreshBlueDeepText
                                    )
                                }
                            }

                            if (showAdvancedGroupFields) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    NumericOpeningField(
                                        label = strings.consolidatedBankLoanTakenLabel,
                                        value = bankLoanTakenText,
                                        enabled = !isFinalized,
                                        onValueChange = { bankLoanTakenText = filterDecimal(it) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    NumericOpeningField(
                                        label = strings.consolidatedBankLoanRepaidLabel,
                                        value = bankLoanRepaidText,
                                        enabled = !isFinalized,
                                        onValueChange = { bankLoanRepaidText = filterDecimal(it) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    NumericOpeningField(
                                        label = strings.consolidatedBankIntRecLabel,
                                        value = bankIntRecText,
                                        enabled = !isFinalized,
                                        onValueChange = { bankIntRecText = filterDecimal(it) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    NumericOpeningField(
                                        label = strings.consolidatedBankIntPaidLabel,
                                        value = bankIntPaidText,
                                        enabled = !isFinalized,
                                        onValueChange = { bankIntPaidText = filterDecimal(it) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    NumericOpeningField(
                                        label = strings.consolidatedGroupExpenseLabel,
                                        value = groupExpenseText,
                                        enabled = !isFinalized,
                                        onValueChange = { groupExpenseText = filterDecimal(it) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    NumericOpeningField(
                                        label = strings.consolidatedGroupOtherIncLabel,
                                        value = groupOtherIncomeText,
                                        enabled = !isFinalized,
                                        onValueChange = { groupOtherIncomeText = filterDecimal(it) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    item(key = "q4_recon") {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                            border = BorderStroke(
                                1.2.dp,
                                if (recon.isBalanced) FreshGreenAccent.copy(alpha = 0.55f) else FreshOrangeSecondary.copy(alpha = 0.7f)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.AccountBalance,
                                            contentDescription = null,
                                            tint = FreshBluePrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = strings.consolidatedReconTitle,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = FreshBlueDeepText
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (recon.isBalanced) FreshGreenContainer else FreshOrangeContainer
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (recon.isBalanced) Icons.Outlined.CheckCircle else Icons.Outlined.WarningAmber,
                                                contentDescription = null,
                                                tint = if (recon.isBalanced) FreshGreenAccent else FreshOrangeSecondary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (recon.isBalanced) strings.consolidatedReconOkBadge else strings.consolidatedReconWarnBadge,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                color = if (recon.isBalanced) FreshGreenDeepText else FreshOrangeDeepText
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(color = SoftGoldBorder.copy(alpha = 0.6f))

                                ReconLineRow(
                                    label = "एकूण जमा बचत",
                                    value = ReportGenerator.formatRupees(recon.netSavings),
                                    valueColor = FreshGreenDeepText
                                )
                                ReconLineRow(
                                    label = "सभासदांकडे बाकी कर्ज",
                                    value = ReportGenerator.formatRupees(recon.totalOutstandingLoans),
                                    valueColor = FreshBlueDeepText
                                )
                                ReconLineRow(
                                    label = "बँक खात्यातील शिल्लक",
                                    value = ReportGenerator.formatRupees(recon.bankBalance),
                                    valueColor = FreshSkyDeepText
                                )
                                ReconLineRow(
                                    label = strings.consolidatedCashAutoLabel,
                                    value = ReportGenerator.formatRupees(recon.calculatedCashInHand),
                                    valueColor = if (recon.isBalanced) FreshGreenDeepText else FreshOrangeDeepText,
                                    highlightBg = if (recon.isBalanced) FreshGreenContainer.copy(alpha = 0.6f) else FreshOrangeContainer.copy(alpha = 0.75f)
                                )
                                HorizontalDivider(color = SoftGoldBorder.copy(alpha = 0.6f))
                                ReconLineRow(
                                    label = strings.groupTotalCorpusStrip,
                                    value = ReportGenerator.formatRupees(recon.totalCorpus),
                                    valueColor = FreshBlueDeepText
                                )
                                ReconLineRow(
                                    label = strings.perMemberShareStrip,
                                    value = ReportGenerator.formatRupees(recon.perMemberShare),
                                    valueColor = FreshOrangeDeepText
                                )

                                if (!recon.isBalanced) {
                                    Text(
                                        text = strings.consolidatedReconWarnBody,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = FreshOrangeDeepText
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val saveConsolidatedInteraction = remember { MutableInteractionSource() }
                                    OutlinedButton(
                                        onClick = { showConfirmSaveDialog = true },
                                        interactionSource = saveConsolidatedInteraction,
                                        enabled = !isFinalized && !hasLoanRepaidError && uiState.members.isNotEmpty(),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.2.dp, if (isFinalized) SoftGoldBorder else FreshBluePrimary),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(50.dp)
                                            .pressScaleFeedback(
                                                saveConsolidatedInteraction,
                                                enabled = !isFinalized && !hasLoanRepaidError && uiState.members.isNotEmpty()
                                            )
                                            .testTag("consolidated_save_all_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Save,
                                            contentDescription = "सेव (ड्राफ्ट)",
                                            tint = if (isFinalized) Color.Gray else FreshBluePrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "सेव (ड्राफ्ट)",
                                            color = if (isFinalized) Color.Gray else FreshBluePrimary,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            maxLines = 1
                                        )
                                    }

                                    Button(
                                        onClick = { showConfirmFinalizeDialog = true },
                                        enabled = !isFinalized && !hasLoanRepaidError && uiState.members.isNotEmpty(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = FreshGreenAccent,
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(50.dp)
                                            .testTag("consolidated_finalize_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CheckCircle,
                                            contentDescription = "फायनलाईज",
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = if (isFinalized) "फायनलाईज झाले" else "फायनलाईज",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Fixed Bottom Wizard Navigation Bar
        Surface(
            color = PureWhiteSurface,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, SoftGoldBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentStep > 1) {
                    OutlinedButton(
                        onClick = { currentStep-- },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, FreshBluePrimary.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("consolidated_prev_step_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                            contentDescription = "मागील प्रश्न",
                            tint = FreshBluePrimary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("मागील प्रश्न", color = FreshBluePrimary, fontWeight = FontWeight.Bold)
                    }
                } else {
                    OutlinedButton(
                        onClick = onBack,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SoftGoldBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(strings.backAction, color = FreshBlueDeepText, fontWeight = FontWeight.Bold)
                    }
                }

                if (currentStep < 4) {
                    Button(
                        onClick = { currentStep++ },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FreshBluePrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("consolidated_next_step_button")
                    ) {
                        Text("पुढील प्रश्न (${currentStep + 1}/4)", fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                            contentDescription = "पुढील प्रश्न"
                        )
                    }
                }
            }
        }
    }

    // DatePicker Modal
    activeDatePicker?.let { target ->
        val initialMillis = when (target) {
            OpeningDatePickerTarget.ESTABLISHMENT -> establishmentDateMillis
            OpeningDatePickerTarget.CUTOFF -> cutoffDateMillis
        }
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { activeDatePicker = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { chosen ->
                            when (target) {
                                OpeningDatePickerTarget.ESTABLISHMENT -> establishmentDateMillis = chosen
                                OpeningDatePickerTarget.CUTOFF -> cutoffDateMillis = chosen
                            }
                        }
                        activeDatePicker = null
                    }
                ) {
                    Text(strings.save, fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { activeDatePicker = null }) {
                    Text(strings.cancel, fontWeight = FontWeight.Bold)
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    // Quick-Fill Savings Dialog
    if (showQuickFillDialog) {
        var monthsText by remember { mutableStateOf("") }
        var directAmountText by remember { mutableStateOf("") }
        val parsedMonths = monthsText.toIntOrNull()?.coerceIn(1, 360)
        val computedFromMonths = parsedMonths?.let { it * activeGroup.monthlySavingAmount }
        val finalAmount = parseNonNegDouble(directAmountText).takeIf { it > 0.0 } ?: (computedFromMonths ?: 0.0)

        AlertDialog(
            onDismissRequest = { showQuickFillDialog = false },
            title = {
                Text(
                    text = strings.consolidatedQuickFillTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${strings.monthlySavingDefault}: ${ReportGenerator.formatRupees(activeGroup.monthlySavingAmount)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = FreshBlueDeepText
                    )
                    OutlinedTextField(
                        value = monthsText,
                        onValueChange = { raw ->
                            monthsText = raw.filter { it.isDigit() }.take(3)
                            val m = monthsText.toIntOrNull()
                            if (m != null && m > 0) {
                                directAmountText = formatInputNumber(m * activeGroup.monthlySavingAmount)
                            }
                        },
                        label = { Text(strings.consolidatedQuickFillMonthsLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = directAmountText,
                        onValueChange = { directAmountText = filterDecimal(it) },
                        label = { Text(strings.consolidatedQuickFillAmountLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (finalAmount > 0.0) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = FreshGreenContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "प्रत्येक सभासदाची एकूण बचत: ${ReportGenerator.formatRupees(finalAmount)}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = FreshGreenDeepText,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (finalAmount > 0.0) {
                            val formatted = formatInputNumber(finalAmount)
                            uiState.members.forEach { m ->
                                val cur = memberFields[m.id] ?: emptyEditableMember(m.id, m.name, regularRate)
                                memberFields[m.id] = cur.copy(totalSaving = formatted)
                            }
                        }
                        showQuickFillDialog = false
                    },
                    enabled = finalAmount > 0.0,
                    colors = ButtonDefaults.buttonColors(containerColor = FreshGreenAccent)
                ) {
                    Text(strings.consolidatedQuickFillApply, fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuickFillDialog = false }) {
                    Text(strings.cancel, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Confirm Draft Save Dialog
    if (showConfirmSaveDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmSaveDialog = false },
            title = {
                Text(
                    text = strings.consolidatedConfirmSaveTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = strings.consolidatedConfirmSaveBody,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SoftGoldChampagne.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "अखेर दिनांक: ${dateFormatter.format(Date(cutoffDateMillis))}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = FreshBlueDeepText
                            )
                            Text(
                                text = "एकूण बचत: ${ReportGenerator.formatRupees(recon.netSavings)} • बाकी कर्ज: ${ReportGenerator.formatRupees(recon.totalOutstandingLoans)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = FreshGreenDeepText
                            )
                            Text(
                                text = "बँक शिल्लक: ${ReportGenerator.formatRupees(recon.bankBalance)} • हाती रोख: ${ReportGenerator.formatRupees(recon.calculatedCashInHand)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (recon.isBalanced) FreshSkyDeepText else FreshOrangeDeepText
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmSaveDialog = false
                        onSaveConsolidated(currentInput)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FreshGreenAccent)
                ) {
                    Text(strings.save, fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmSaveDialog = false }) {
                    Text(strings.cancel, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Confirm Finalize (Permanent Lock) Dialog
    if (showConfirmFinalizeDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmFinalizeDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.WarningAmber,
                    contentDescription = "महत्वाची सूचना",
                    tint = FreshOrangeDeepText,
                    modifier = Modifier.size(30.dp)
                )
            },
            title = {
                Text(
                    text = "माहिती फायनलाईज करायची का?",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = FreshOrangeDeepText
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "एकदा वन-टाइम सेटअप फायनलाईज केला की त्यामध्ये परत कोणताही बदल करता येणार नाही!",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = FreshOrangeDeepText
                    )
                    Text(
                        text = "कृपया सर्व सभासदांची बचत, कर्ज, व्याज आणि बँक शिल्लक अचूक असल्याची खात्री करा. चुका असल्यास आत्ता फक्त 'सेव (ड्राफ्ट)' वापरा.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmFinalizeDialog = false
                        onFinalizeConsolidated(currentInput)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FreshOrangeDeepText),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("confirm_finalize_opening_button")
                ) {
                    Text("होय, फायनलाईज करा", fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmFinalizeDialog = false }) {
                    Text(strings.cancel, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun QuestionCard(
    questionNumber: String,
    questionTitle: String,
    helperText: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
        border = BorderStroke(1.dp, SoftGoldBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = FreshBlueLightContainer
            ) {
                Text(
                    text = questionNumber,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = FreshBlueDeepText,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Text(
                text = questionTitle,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = FreshBlueDeepText
            )
            Text(
                text = helperText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            content()
        }
    }
}

@Composable
private fun OpeningDateChip(
    label: String,
    dateText: String,
    bgColor: Color,
    borderColor: Color,
    textColor: Color,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.CalendarMonth,
                    contentDescription = label,
                    tint = textColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = textColor.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = dateText,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = textColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun NumericOpeningField(
    label: String,
    value: String,
    enabled: Boolean = true,
    isError: Boolean = false,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        isError = isError,
        shape = RoundedCornerShape(12.dp),
        colors = fintechTextFieldColors(),
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        placeholder = { Text("0") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        textStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold),
        modifier = modifier
    )
}

@Composable
private fun ReconLineRow(
    label: String,
    value: String,
    valueColor: Color,
    highlightBg: Color = Color.Transparent
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(highlightBg, RoundedCornerShape(8.dp))
            .padding(horizontal = if (highlightBg == Color.Transparent) 4.dp else 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = valueColor
        )
    }
}

private fun emptyEditableMember(
    memberId: String,
    memberName: String,
    regularRate: Double
) = EditableMemberOpeningFields(
    memberId = memberId,
    memberName = memberName,
    totalSaving = "",
    extraSaving = "",
    savingRefund = "",
    totalLoanTaken = "",
    totalLoanRepaid = "",
    loanInterestRate = regularRate,
    totalInterestPaid = "",
    totalFinePaid = "",
    totalOtherInflow = ""
)

private fun ConsolidatedMemberOpeningRow.toEditableFields() = EditableMemberOpeningFields(
    memberId = memberId,
    memberName = memberName,
    totalSaving = formatInputNumber(totalSaving),
    extraSaving = formatInputNumber(extraSaving),
    savingRefund = formatInputNumber(savingRefund),
    totalLoanTaken = formatInputNumber(totalLoanTaken),
    totalLoanRepaid = formatInputNumber(totalLoanRepaid),
    loanInterestRate = loanInterestRate,
    totalInterestPaid = formatInputNumber(totalInterestPaid),
    totalFinePaid = formatInputNumber(totalFinePaid),
    totalOtherInflow = formatInputNumber(totalOtherInflow)
)

private fun filterDecimal(raw: String): String {
    var dotSeen = false
    return buildString {
        raw.forEach { ch ->
            when {
                ch.isDigit() -> append(ch)
                ch == '.' && !dotSeen -> {
                    dotSeen = true
                    append(ch)
                }
            }
        }
    }.take(11)
}

private fun parseNonNegDouble(raw: String?): Double =
    raw?.trim()?.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0

private fun formatInputNumber(amount: Double): String {
    if (amount <= 0.005) return ""
    return if (amount % 1.0 == 0.0) {
        amount.toLong().toString()
    } else {
        String.format(Locale.US, "%.2f", amount)
    }
}
