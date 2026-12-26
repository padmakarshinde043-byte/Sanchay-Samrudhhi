package com.bachatgat.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TableChart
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bachatgat.app.data.model.MasterRegisterCalculator
import com.bachatgat.app.data.model.MasterRegisterSnapshot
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
import java.util.Calendar
import java.util.Date
import java.util.Locale

private enum class RegisterDateTarget {
    AS_OF,
    MEETING,
    ESTABLISHMENT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MasterRegisterScreen(
    uiState: BachatGatUiState,
    buildSnapshot: (year: Int, monthIndex: Int, asOfMillis: Long, meetingMillis: Long) -> MasterRegisterSnapshot?,
    onUpdateEstablishmentDate: (Long) -> Unit,
    onPrintClick: (MasterRegisterSnapshot) -> Unit,
    onSavePdfClick: (MasterRegisterSnapshot) -> Unit,
    onSharePdfClick: (MasterRegisterSnapshot) -> Unit,
    onSaveExcelClick: (MasterRegisterSnapshot) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val strings = LocalAppStrings.current
    val dash = uiState.monthlyDashboard

    var selectedYear by remember { mutableIntStateOf(dash.year) }
    var selectedMonth by remember { mutableIntStateOf(dash.monthIndex) }
    var asOfDateMillis by remember {
        mutableLongStateOf(MasterRegisterCalculator.defaultAsOfDateForMonth(dash.year, dash.monthIndex))
    }
    var meetingDateMillis by remember { mutableLongStateOf(asOfDateMillis) }
    var activeDatePickerTarget by remember { mutableStateOf<RegisterDateTarget?>(null) }

    val snapshot = remember(
        selectedYear,
        selectedMonth,
        asOfDateMillis,
        meetingDateMillis,
        uiState.activeGroup,
        uiState.members,
        uiState.allGroupTransactions,
        uiState.loanAccounts,
        uiState.establishmentDateMillis
    ) {
        buildSnapshot(selectedYear, selectedMonth, asOfDateMillis, meetingDateMillis)
    }

    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.US) }

    fun shiftMonth(delta: Int) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, selectedYear)
            set(Calendar.MONTH, selectedMonth)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, delta)
        }
        selectedYear = cal.get(Calendar.YEAR)
        selectedMonth = cal.get(Calendar.MONTH)
        val newDefault = MasterRegisterCalculator.defaultAsOfDateForMonth(selectedYear, selectedMonth)
        asOfDateMillis = newDefault
        meetingDateMillis = newDefault
    }

    activeDatePickerTarget?.let { target ->
        val initialMillis = when (target) {
            RegisterDateTarget.AS_OF -> asOfDateMillis
            RegisterDateTarget.MEETING -> meetingDateMillis
            RegisterDateTarget.ESTABLISHMENT -> snapshot?.establishmentDateMillis ?: System.currentTimeMillis()
        }
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { activeDatePickerTarget = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { picked ->
                            when (target) {
                                RegisterDateTarget.AS_OF -> {
                                    asOfDateMillis = picked
                                    val c = Calendar.getInstance().apply { timeInMillis = picked }
                                    selectedYear = c.get(Calendar.YEAR)
                                    selectedMonth = c.get(Calendar.MONTH)
                                }
                                RegisterDateTarget.MEETING -> {
                                    meetingDateMillis = picked
                                }
                                RegisterDateTarget.ESTABLISHMENT -> {
                                    onUpdateEstablishmentDate(picked)
                                }
                            }
                        }
                        activeDatePickerTarget = null
                    }
                ) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { activeDatePickerTarget = null }) { Text(strings.cancel) }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (snapshot == null) return

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            DetailSubScreenTopBar(
                title = strings.masterRegisterTitle,
                subtitle = "${snapshot.marathiMonthLabel} • ${strings.masterRegisterAsOfLabel} ${dateFormat.format(Date(snapshot.asOfDateMillis))}",
                onBack = onBack
            )
        }

        // 1. Month + As-of Date + Meeting/Establishment Date Controls
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, SoftGoldBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Month navigation row
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SoftGoldChampagne.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, SoftGoldBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = { shiftMonth(-1) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("register_prev_month")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                                    contentDescription = "मागील महिना",
                                    tint = FreshBluePrimary
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.CalendarMonth,
                                    contentDescription = strings.colSavingMonth,
                                    tint = FreshBluePrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = snapshot.marathiMonthLabel,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = FreshBlueDeepText
                                )
                            }
                            IconButton(
                                onClick = { shiftMonth(1) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("register_next_month")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                    contentDescription = "पुढील महिना",
                                    tint = FreshBluePrimary
                                )
                            }
                        }
                    }

                    // Date selector chips (As-of date, Meeting date, Establishment date)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DateChipButton(
                            label = "${strings.masterRegisterAsOfLabel} ${dateFormat.format(Date(snapshot.asOfDateMillis))}",
                            bg = FreshBlueLightContainer,
                            fg = FreshBlueDeepText,
                            onClick = { activeDatePickerTarget = RegisterDateTarget.AS_OF },
                            modifier = Modifier.testTag("register_pick_asof_date")
                        )
                        DateChipButton(
                            label = "${strings.masterRegisterMeetingDateLabel} ${dateFormat.format(Date(snapshot.meetingDateMillis))}",
                            bg = FreshSkyContainer,
                            fg = FreshSkyDeepText,
                            onClick = { activeDatePickerTarget = RegisterDateTarget.MEETING },
                            modifier = Modifier.testTag("register_pick_meeting_date")
                        )
                        DateChipButton(
                            label = "${strings.masterRegisterEstDateLabel} ${dateFormat.format(Date(snapshot.establishmentDateMillis))}",
                            bg = SoftGoldChampagne,
                            fg = FreshOrangeDeepText,
                            onClick = {
                                if (uiState.canEdit) {
                                    activeDatePickerTarget = RegisterDateTarget.ESTABLISHMENT
                                }
                            },
                            modifier = Modifier.testTag("register_pick_est_date")
                        )
                    }

                    // 4 Output Actions: Direct Print, Save A4 PDF, Share PDF, Save Excel
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val printInteraction = remember { MutableInteractionSource() }
                        Button(
                            onClick = { onPrintClick(snapshot) },
                            interactionSource = printInteraction,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FreshBluePrimary,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .pressScaleFeedback(printInteraction)
                                .testTag("register_print_button")
                        ) {
                            Icon(Icons.Outlined.Print, contentDescription = strings.printNowAction, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("प्रिंट", maxLines = 1, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        val pdfInteraction = remember { MutableInteractionSource() }
                        Button(
                            onClick = { onSavePdfClick(snapshot) },
                            interactionSource = pdfInteraction,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FreshOrangeSecondary,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .pressScaleFeedback(pdfInteraction)
                                .testTag("register_save_pdf_button")
                        ) {
                            Icon(Icons.Outlined.PictureAsPdf, contentDescription = strings.exportPdf, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("PDF", maxLines = 1, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        val shareInteraction = remember { MutableInteractionSource() }
                        FilledTonalButton(
                            onClick = { onSharePdfClick(snapshot) },
                            interactionSource = shareInteraction,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = FreshSkyContainer,
                                contentColor = FreshSkyDeepText
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(0.95f)
                                .height(48.dp)
                                .pressScaleFeedback(shareInteraction)
                                .testTag("register_share_pdf_button")
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = strings.sharePdf, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("शेअर", maxLines = 1, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        val excelInteraction = remember { MutableInteractionSource() }
                        OutlinedButton(
                            onClick = { onSaveExcelClick(snapshot) },
                            interactionSource = excelInteraction,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, FreshGreenAccent.copy(alpha = 0.65f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = FreshGreenDeepText),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .pressScaleFeedback(excelInteraction)
                                .testTag("register_save_excel_button")
                        ) {
                            Icon(Icons.Outlined.TableChart, contentDescription = strings.exportExcel, tint = FreshGreenAccent, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Excel", maxLines = 1, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // 2. Interactive 23-Column Master Register Table Preview
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, SoftGoldBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${snapshot.groupName} (23 रकाने)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = FreshBlueDeepText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = strings.batchScrollHint,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = FreshOrangeDeepText
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    if (snapshot.rows.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = strings.noMembersYet,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        MasterRegisterTable23Columns(snapshot = snapshot)
                    }
                }
            }
        }

        // 3. Bottom Block 1: Attendance & Arrears Summary
        item {
            val att = snapshot.attendanceArrears
            SummaryLedgerBlockCard(
                title = "सभेची हजेरी व थकबाकी गोषवारा",
                accent = FreshBluePrimary,
                rows = listOf(
                    "हजर सभासद" to "${att.presentMembers}",
                    "गैरहजर सभासद" to "${att.absentMembers}",
                    "गटातील एकूण शिल्लक रुपये" to "₹${MasterRegisterCalculator.formatCompactAmount(att.groupAvailableBalance)}",
                    "थकबाकी - बचत" to "₹${MasterRegisterCalculator.formatCompactAmount(att.arrearsSaving)}",
                    "थकबाकी - व्याज" to "₹${MasterRegisterCalculator.formatCompactAmount(att.arrearsInterest)}",
                    "थकबाकी - दंड" to "₹${MasterRegisterCalculator.formatCompactAmount(att.arrearsFine)}",
                    "एकूण थकबाकी रुपये" to "₹${MasterRegisterCalculator.formatCompactAmount(att.arrearsTotal)}",
                    "चालू महिन्यातील कर्ज परतफेड" to "₹${MasterRegisterCalculator.formatCompactAmount(att.arrearsRepayment)}"
                )
            )
        }

        // 4. Bottom Block 2: Monthly Cashbook (मागील शिल्लक ते अखेर शिल्लक)
        item {
            val cb = snapshot.monthlyCashbook
            SummaryLedgerBlockCard(
                title = "मासिक रोख पुस्तक (मागील शिल्लक ते अखेर शिल्लक)",
                accent = FreshSkyDeepText,
                rows = listOf(
                    "मागील रोख शिल्लक" to "₹${MasterRegisterCalculator.formatCompactAmount(cb.openingCashBalance)}",
                    "बँकेतून काढलेले (+)" to "₹${MasterRegisterCalculator.formatCompactAmount(cb.monthBankWithdrawal)}",
                    "बँक / उसने कर्ज मिळाले (+)" to "₹${MasterRegisterCalculator.formatCompactAmount(cb.monthBankLoanReceived)}",
                    "इतर जमा व बँक व्याज (+)" to "₹${MasterRegisterCalculator.formatCompactAmount(cb.monthGroupOtherIncome + cb.monthBankInterestReceived)}",
                    "सभासद एकूण जमा (9) (+)" to "₹${MasterRegisterCalculator.formatCompactAmount(cb.monthMemberInflowCol9)}",
                    "एकूण जमा बाजू" to "₹${MasterRegisterCalculator.formatCompactAmount(cb.inflowGrandTotal)}",
                    "बँकेत भरलेले (-)" to "₹${MasterRegisterCalculator.formatCompactAmount(cb.monthBankDeposit)}",
                    "बँक कर्ज परतफेड (-)" to "₹${MasterRegisterCalculator.formatCompactAmount(cb.monthBankLoanRepaid)}",
                    "गटाचा खर्च व बँक व्याज (-)" to "₹${MasterRegisterCalculator.formatCompactAmount(cb.monthGroupExpense + cb.monthBankInterestPaid)}",
                    "दिलेले कर्ज व बचत परत (12) (-)" to "₹${MasterRegisterCalculator.formatCompactAmount(cb.monthMemberOutflowCol12)}",
                    "अखेर रोख शिल्लक" to "₹${MasterRegisterCalculator.formatCompactAmount(cb.closingCashBalance)}",
                    "बँक बचत खाते शिल्लक" to "₹${MasterRegisterCalculator.formatCompactAmount(cb.closingBankBalance)}"
                )
            )
        }

        // 5. Bottom Block 3 & 4: Today-as-of Double-Entry Balance Sheet (रुपये | पैसे)
        item {
            val bs = snapshot.balanceSheet
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, SoftGoldBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "आज अखेर संपूर्ण जमा - खर्च ताळेबंद (रुपये | पैसे)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = FreshGreenDeepText
                    )

                    BalanceSheetHalfTable(
                        header = "जमा (आज अखेर)",
                        headerBg = FreshGreenContainer,
                        headerText = FreshGreenDeepText,
                        rows = listOf(
                            "आरंभी शिल्लक" to bs.openingBalance,
                            "सभासद बचत (14)" to bs.cumMemberSaving14,
                            "जास्तीची बचत (15)" to bs.cumMemberExtraSaving15,
                            "सभासद कर्ज परतफेड (18)" to bs.cumMemberLoanRepaid18,
                            "सभासद व्याज (20)" to bs.cumMemberInterest20,
                            "सभासद दंड (21)" to bs.cumMemberFine21,
                            "बँक / उसने कर्ज घेतले" to bs.cumBankLoanTaken,
                            "बँक व्याज मिळाले" to bs.cumBankInterestReceived,
                            "इतर जमा (22)" to (bs.cumMemberOtherInflow22 + bs.cumGroupOtherIncome)
                        ),
                        totalLabel = "एकूण जमा",
                        totalAmount = bs.inflowGrandTotal
                    )

                    BalanceSheetHalfTable(
                        header = "जमा (खर्च तपशील व शिल्लक)",
                        headerBg = FreshOrangeContainer,
                        headerText = FreshOrangeDeepText,
                        rows = listOf(
                            "येणे कर्ज बाकी (माहिती)" to bs.cumReceivableYene,
                            "सभासद बचत परत (16)" to bs.cumMemberSavingRefund16,
                            "गटाचा खर्च" to bs.cumGroupExpense,
                            "सभासद कर्ज दिले (17)" to bs.cumMemberLoanDisbursed17,
                            "बँक बचत खाते शिल्लक" to bs.cumBankAccountBalance,
                            "बँक व्याज (भरलेले)" to bs.cumBankInterestPaid,
                            "बँकेचे कर्ज परतफेड" to bs.cumBankLoanRepaid,
                            "रोख शिल्लक" to bs.cumCashInHand
                        ),
                        totalLabel = "एकूण खर्च व शिल्लक",
                        totalAmount = bs.outflowGrandTotal
                    )
                }
            }
        }
    }
}

@Composable
private fun DateChipButton(
    label: String,
    bg: Color,
    fg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Event,
                contentDescription = label,
                tint = fg,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = fg,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MasterRegisterTable23Columns(snapshot: MasterRegisterSnapshot) {
    val hScroll = rememberScrollState()
    val wSr = 34.dp
    val wName = 112.dp
    val wNum = 62.dp
    val wTotal = 68.dp
    val wRemark = 76.dp
    val wSign = 76.dp
    val borderCol = SoftGoldBorder

    val hRow1 = 28.dp
    val hRow2 = 36.dp
    val hRow3 = 22.dp
    val hData = 32.dp
    val hFooter = 34.dp

    val scrollNumLabels = listOf(
        "3", "4", "5", "6", "7", "8", "9", "10", "11", "12",
        "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23"
    )
    val scrollWidths = listOf(
        wNum, wNum, wNum, wNum, wNum, wNum, wTotal,
        wNum, wNum, wTotal,
        wRemark,
        wTotal, wNum, wNum,
        wTotal, wTotal, wTotal, wNum, wNum, wNum,
        wSign
    )
    val scrollSubHeaders = listOf(
        "मासिक बचत", "जा. बचत", "कर्ज परतफेड", "व्याज", "दंड", "इतर जमा", "एकूण 3ते8",
        "दिलेले कर्ज", "बचतपरत/व्याज", "एकूण 10ते11",
        "शेरा",
        "एकूण बचत", "जा. बचत", "बचत परत",
        "घेतलेले कर्ज", "परतफेड कर्ज", "कर्ज बाकी (17-18)", "व्याज", "दंड", "इतर जमा",
        "सही"
    )
    val t = snapshot.totals
    val scrollTotalVals = listOf(
        MasterRegisterCalculator.formatCompactAmount(t.monthSaving),
        MasterRegisterCalculator.formatCompactAmount(t.monthExtraSaving),
        MasterRegisterCalculator.formatCompactAmount(t.monthLoanRepaid),
        MasterRegisterCalculator.formatCompactAmount(t.monthInterest),
        MasterRegisterCalculator.formatCompactAmount(t.monthFine),
        MasterRegisterCalculator.formatCompactAmount(t.monthOtherInflow),
        MasterRegisterCalculator.formatCompactAmount(t.monthInflowTotal),
        MasterRegisterCalculator.formatCompactAmount(t.monthLoanDisbursed),
        MasterRegisterCalculator.formatCompactAmount(t.monthSavingRefund),
        MasterRegisterCalculator.formatCompactAmount(t.monthOutflowTotal),
        "",
        MasterRegisterCalculator.formatCompactAmount(t.cumTotalSaving),
        MasterRegisterCalculator.formatCompactAmount(t.cumExtraSaving),
        MasterRegisterCalculator.formatCompactAmount(t.cumSavingRefund),
        MasterRegisterCalculator.formatCompactAmount(t.cumLoanTaken),
        MasterRegisterCalculator.formatCompactAmount(t.cumLoanRepaid),
        MasterRegisterCalculator.formatCompactAmount(t.cumLoanBalance),
        MasterRegisterCalculator.formatCompactAmount(t.cumInterest),
        MasterRegisterCalculator.formatCompactAmount(t.cumFine),
        MasterRegisterCalculator.formatCompactAmount(t.cumOtherInflow),
        ""
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .border(1.dp, borderCol, RoundedCornerShape(12.dp))
    ) {
        // Sticky Left Column: Sr.No + Member Name (Cols 1-2)
        Column(modifier = Modifier.width(wSr + wName)) {
            Row {
                TableCellBox("अ.क्र.", wSr, hRow1, FreshBluePrimary, Color.White, borderCol, bold = true)
                TableCellBox("सभासदाचे नांव", wName, hRow1, FreshBluePrimary, Color.White, borderCol, bold = true)
            }
            Row {
                TableCellBox("अ.क्र.", wSr, hRow2, FreshBlueLightContainer, FreshBlueDeepText, borderCol, bold = true, fontSize = 10.sp)
                TableCellBox("सभासदाचे नांव", wName, hRow2, FreshBlueLightContainer, FreshBlueDeepText, borderCol, bold = true, fontSize = 10.sp, align = TextAlign.Start)
            }
            Row {
                TableCellBox("1", wSr, hRow3, SoftGoldChampagne, MaterialTheme.colorScheme.onSurfaceVariant, borderCol, bold = true, fontSize = 10.sp)
                TableCellBox("2", wName, hRow3, SoftGoldChampagne, MaterialTheme.colorScheme.onSurfaceVariant, borderCol, bold = true, fontSize = 10.sp)
            }
            snapshot.rows.forEachIndexed { idx, r ->
                val bg = if (idx % 2 == 0) PureWhiteSurface else SoftGoldChampagne.copy(alpha = 0.6f)
                Row {
                    TableCellBox(
                        text = "${r.srNo}",
                        width = wSr,
                        height = hData,
                        bg = bg,
                        fg = FreshBlueDeepText,
                        borderColor = borderCol,
                        bold = true,
                        align = TextAlign.Center,
                        fontSize = 11.sp
                    )
                    TableCellBox(
                        text = r.memberName,
                        width = wName,
                        height = hData,
                        bg = bg,
                        fg = MaterialTheme.colorScheme.onSurface,
                        borderColor = borderCol,
                        bold = true,
                        align = TextAlign.Start,
                        fontSize = 11.sp
                    )
                }
            }
            Row {
                TableCellBox("", wSr, hFooter, FreshBlueLightContainer, FreshBlueDeepText, borderCol, bold = true, align = TextAlign.Center, fontSize = 11.sp)
                TableCellBox("एकूण :", wName, hFooter, FreshBlueLightContainer, FreshBlueDeepText, borderCol, bold = true, align = TextAlign.End, fontSize = 11.sp)
            }
        }

        // Crisp vertical divider separating sticky member pane from horizontally scrolling data pane
        Box(
            modifier = Modifier
                .width(1.5.dp)
                .fillMaxHeight()
                .background(FreshBluePrimary.copy(alpha = 0.35f))
        )

        // Horizontally Scrollable Columns (Cols 3..23)
        Column(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(hScroll)
        ) {
            // Row 1: Group Headers
            Row {
                TableCellBox("जमा (चालू महिना)", wNum * 6 + wTotal, hRow1, FreshSkyContainer, FreshBlueDeepText, borderCol, bold = true)
                TableCellBox("नावे", wNum * 2 + wTotal, hRow1, FreshOrangeContainer, FreshOrangeDeepText, borderCol, bold = true)
                TableCellBox("शेरा", wRemark, hRow1, SoftGoldChampagne, FreshBlueDeepText, borderCol, bold = true)
                TableCellBox("आज अखेर बचत", wTotal + wNum * 2, hRow1, FreshGreenContainer, FreshGreenDeepText, borderCol, bold = true)
                TableCellBox("आज अखेर अर्थ सहाय्य", wTotal * 3 + wNum * 3, hRow1, FreshOrangeContainer.copy(alpha = 0.85f), FreshOrangeDeepText, borderCol, bold = true)
                TableCellBox("हजर सही", wSign, hRow1, SoftGoldChampagne, FreshBlueDeepText, borderCol, bold = true)
            }

            // Row 2: Sub-Column Titles
            Row {
                scrollSubHeaders.forEachIndexed { idx, title ->
                    TableCellBox(
                        text = title,
                        width = scrollWidths[idx],
                        height = hRow2,
                        bg = FreshBlueLightContainer.copy(alpha = 0.55f),
                        fg = FreshBlueDeepText,
                        borderColor = borderCol,
                        bold = true,
                        fontSize = 10.sp
                    )
                }
            }

            // Row 3: Column Numbers (3..23)
            Row {
                scrollNumLabels.forEachIndexed { idx, num ->
                    TableCellBox(
                        text = num,
                        width = scrollWidths[idx],
                        height = hRow3,
                        bg = SoftGoldChampagne,
                        fg = MaterialTheme.colorScheme.onSurfaceVariant,
                        borderColor = borderCol,
                        bold = true,
                        fontSize = 10.sp
                    )
                }
            }

            // Member Data Rows (Cols 3..23)
            snapshot.rows.forEachIndexed { idx, r ->
                val bg = if (idx % 2 == 0) PureWhiteSurface else SoftGoldChampagne.copy(alpha = 0.6f)
                val values = listOf(
                    MasterRegisterCalculator.formatCompactAmount(r.monthSaving),
                    MasterRegisterCalculator.formatCompactAmount(r.monthExtraSaving),
                    MasterRegisterCalculator.formatCompactAmount(r.monthLoanRepaid),
                    MasterRegisterCalculator.formatCompactAmount(r.monthInterest),
                    MasterRegisterCalculator.formatCompactAmount(r.monthFine),
                    MasterRegisterCalculator.formatCompactAmount(r.monthOtherInflow),
                    MasterRegisterCalculator.formatCompactAmount(r.monthInflowTotal),
                    MasterRegisterCalculator.formatCompactAmount(r.monthLoanDisbursed),
                    MasterRegisterCalculator.formatCompactAmount(r.monthSavingRefund),
                    MasterRegisterCalculator.formatCompactAmount(r.monthOutflowTotal),
                    r.remarks.ifBlank { "-" },
                    MasterRegisterCalculator.formatCompactAmount(r.cumTotalSaving),
                    MasterRegisterCalculator.formatCompactAmount(r.cumExtraSaving),
                    MasterRegisterCalculator.formatCompactAmount(r.cumSavingRefund),
                    MasterRegisterCalculator.formatCompactAmount(r.cumLoanTaken),
                    MasterRegisterCalculator.formatCompactAmount(r.cumLoanRepaid),
                    MasterRegisterCalculator.formatCompactAmount(r.cumLoanBalance),
                    MasterRegisterCalculator.formatCompactAmount(r.cumInterest),
                    MasterRegisterCalculator.formatCompactAmount(r.cumFine),
                    MasterRegisterCalculator.formatCompactAmount(r.cumOtherInflow),
                    ""
                )
                Row {
                    values.forEachIndexed { colOffset, text ->
                        val actualColIdx = colOffset + 2
                        val highlight = actualColIdx in listOf(8, 11, 18)
                        val align = when (actualColIdx) {
                            22 -> TextAlign.Center
                            12 -> TextAlign.Start
                            else -> TextAlign.End
                        }
                        val fg = when {
                            actualColIdx == 8 -> FreshGreenDeepText
                            actualColIdx == 11 || actualColIdx == 18 -> FreshOrangeDeepText
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        TableCellBox(
                            text = text,
                            width = scrollWidths[colOffset],
                            height = hData,
                            bg = bg,
                            fg = fg,
                            borderColor = borderCol,
                            bold = highlight,
                            align = align,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Grand Total Footer Row (Cols 3..23)
            Row {
                scrollTotalVals.forEachIndexed { colOffset, text ->
                    TableCellBox(
                        text = text,
                        width = scrollWidths[colOffset],
                        height = hFooter,
                        bg = FreshBlueLightContainer,
                        fg = FreshBlueDeepText,
                        borderColor = borderCol,
                        bold = true,
                        align = TextAlign.End,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun TableCellBox(
    text: String,
    width: Dp,
    height: Dp,
    bg: Color,
    fg: Color,
    borderColor: Color,
    bold: Boolean = false,
    align: TextAlign = TextAlign.Center,
    fontSize: androidx.compose.ui.unit.TextUnit = 11.sp
) {
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .background(bg)
            .border(0.5.dp, borderColor)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        contentAlignment = when (align) {
            TextAlign.Start -> Alignment.CenterStart
            TextAlign.End -> Alignment.CenterEnd
            else -> Alignment.Center
        }
    ) {
        Text(
            text = text,
            color = fg,
            fontSize = fontSize,
            lineHeight = (fontSize.value + 2f).sp,
            fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.Bold,
            textAlign = align,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SummaryLedgerBlockCard(
    title: String,
    accent: Color,
    rows: List<Pair<String, String>>
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
        border = BorderStroke(1.dp, SoftGoldBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = accent
            )
            Spacer(modifier = Modifier.height(6.dp))
            rows.forEachIndexed { idx, (label, value) ->
                val isHighlight = label.startsWith("एकूण") || label.startsWith("अखेर") || label.startsWith("गटातील")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isHighlight) SoftGoldChampagne.copy(alpha = 0.55f) else Color.Transparent,
                            RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = if (isHighlight) FontWeight.ExtraBold else FontWeight.Bold
                        ),
                        color = if (isHighlight) FreshBlueDeepText else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (isHighlight) accent else MaterialTheme.colorScheme.onSurface
                    )
                }
                if (idx < rows.lastIndex) {
                    HorizontalDivider(color = SoftGoldBorder.copy(alpha = 0.45f))
                }
            }
        }
    }
}

@Composable
private fun BalanceSheetHalfTable(
    header: String,
    headerBg: Color,
    headerText: Color,
    rows: List<Pair<String, Double>>,
    totalLabel: String,
    totalAmount: Double
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SoftGoldBorder, RoundedCornerShape(10.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerBg)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = header,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = headerText,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "रुपये",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = headerText,
                textAlign = TextAlign.End,
                modifier = Modifier.width(80.dp)
            )
            Text(
                text = "पैसे",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = headerText,
                textAlign = TextAlign.End,
                modifier = Modifier.width(34.dp)
            )
        }
        rows.forEach { (label, amount) ->
            val (rs, ps) = MasterRegisterCalculator.splitRupeesAndPaise(amount)
            HorizontalDivider(color = SoftGoldBorder.copy(alpha = 0.5f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = rs,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(80.dp)
                )
                Text(
                    text = ps,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(34.dp)
                )
            }
        }
        val (totRs, totPs) = MasterRegisterCalculator.splitRupeesAndPaise(totalAmount)
        HorizontalDivider(color = SoftGoldBorder)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SoftGoldChampagne)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = totalLabel,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = FreshBlueDeepText,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = totRs,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = FreshBlueDeepText,
                textAlign = TextAlign.End,
                modifier = Modifier.width(80.dp)
            )
            Text(
                text = totPs,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = FreshBlueDeepText,
                textAlign = TextAlign.End,
                modifier = Modifier.width(34.dp)
            )
        }
    }
}
