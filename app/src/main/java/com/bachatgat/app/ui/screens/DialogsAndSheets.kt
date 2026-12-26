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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.bachatgat.app.data.export.ReportGenerator
import com.bachatgat.app.data.local.MemberEntity
import com.bachatgat.app.data.local.SavingGroupEntity
import com.bachatgat.app.data.local.TransactionEntity
import com.bachatgat.app.data.model.MemberFinancials
import com.bachatgat.app.data.model.MemberRole
import com.bachatgat.app.data.model.TransactionType
import com.bachatgat.app.ui.components.TransactionRowCard
import com.bachatgat.app.ui.components.fintechTextFieldColors
import com.bachatgat.app.ui.i18n.LocalAppStrings
import com.bachatgat.app.ui.theme.FreshBlueLightContainer
import com.bachatgat.app.ui.theme.FreshBluePrimary
import com.bachatgat.app.ui.theme.FreshGreenAccent
import com.bachatgat.app.ui.theme.FreshGreenContainer
import com.bachatgat.app.ui.theme.FreshGreenDeepText
import com.bachatgat.app.ui.theme.FreshOrangeContainer
import com.bachatgat.app.ui.theme.FreshOrangeDeepText
import com.bachatgat.app.ui.theme.FreshOrangeSecondary
import com.bachatgat.app.ui.theme.FreshSkyBlue
import com.bachatgat.app.ui.theme.PureWhiteSurface
import com.bachatgat.app.ui.theme.SoftGoldBorder
import com.bachatgat.app.ui.viewmodel.BachatGatViewModel

@Composable
fun GroupFormDialog(
    initialGroup: SavingGroupEntity?,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        monthlySaving: Double,
        interestRate: Double,
        secondaryInterestRate: Double,
        dueDayOfMonth: Int,
        dailyFineAmount: Double,
        lateFee: Double,
        bankName: String,
        maxLoanLimit: Double
    ) -> Unit
) {
    val strings = LocalAppStrings.current
    var name by remember(initialGroup) {
        mutableStateOf(initialGroup?.name ?: strings.defaultGroupName)
    }
    var monthlySaving by remember(initialGroup) {
        mutableStateOf((initialGroup?.monthlySavingAmount ?: 1000.0).let {
            if (it % 1.0 == 0.0) it.toInt().toString() else it.toString()
        })
    }
    var interestRate by remember(initialGroup) {
        mutableStateOf((initialGroup?.interestRatePercent ?: 1.0).let {
            if (it % 1.0 == 0.0) it.toInt().toString() else it.toString()
        })
    }
    var secondaryInterestRate by remember(initialGroup) {
        mutableStateOf((initialGroup?.secondaryInterestRatePercent ?: 2.0).let {
            if (it % 1.0 == 0.0) it.toInt().toString() else it.toString()
        })
    }
    var dueDay by remember(initialGroup) {
        mutableStateOf((initialGroup?.dueDayOfMonth ?: 3).toString())
    }
    var dailyFine by remember(initialGroup) {
        mutableStateOf((initialGroup?.dailyFineAmount ?: 5.0).let {
            if (it % 1.0 == 0.0) it.toInt().toString() else it.toString()
        })
    }
    var bankName by remember(initialGroup) { mutableStateOf(initialGroup?.bankName.orEmpty()) }
    var maxLoanLimit by remember(initialGroup) {
        val v = initialGroup?.maxLoanLimit ?: 0.0
        mutableStateOf(if (v <= 0.0) "" else if (v % 1.0 == 0.0) v.toLong().toString() else v.toString())
    }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = PureWhiteSurface,
        title = {
            Text(
                text = strings.editGroupSettings,
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        showError = false
                    },
                    label = { Text(strings.groupName) },
                    shape = RoundedCornerShape(12.dp),
                    colors = fintechTextFieldColors(),
                    isError = showError && name.isBlank(),
                    supportingText = if (showError && name.isBlank()) {
                        { Text(strings.requiredFieldError) }
                    } else null,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("group_name_input")
                )

                OutlinedTextField(
                    value = monthlySaving,
                    onValueChange = { monthlySaving = it },
                    label = { Text(strings.monthlySavingDefault) },
                    shape = RoundedCornerShape(12.dp),
                    colors = fintechTextFieldColors(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("group_monthly_saving_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = interestRate,
                        onValueChange = { interestRate = it },
                        label = { Text(strings.interestRateDefault) },
                        shape = RoundedCornerShape(12.dp),
                        colors = fintechTextFieldColors(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("group_interest_rate_input")
                    )
                    OutlinedTextField(
                        value = secondaryInterestRate,
                        onValueChange = { secondaryInterestRate = it },
                        label = { Text(strings.secondaryInterestRateDefault) },
                        shape = RoundedCornerShape(12.dp),
                        colors = fintechTextFieldColors(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("group_secondary_interest_rate_input")
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dueDay,
                        onValueChange = { dueDay = it },
                        label = { Text(strings.dueDayOfMonthLabel) },
                        shape = RoundedCornerShape(12.dp),
                        colors = fintechTextFieldColors(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("group_due_day_input")
                    )
                    OutlinedTextField(
                        value = dailyFine,
                        onValueChange = { dailyFine = it },
                        label = { Text(strings.dailyFineLabel) },
                        shape = RoundedCornerShape(12.dp),
                        colors = fintechTextFieldColors(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("group_daily_fine_input")
                    )
                }

                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text(strings.bankNameOptional) },
                    shape = RoundedCornerShape(12.dp),
                    colors = fintechTextFieldColors(),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("group_bank_name_input")
                )

                OutlinedTextField(
                    value = maxLoanLimit,
                    onValueChange = { raw ->
                        maxLoanLimit = raw.filter { it.isDigit() || it == '.' }.take(10)
                    },
                    label = { Text("कमाल कर्ज मर्यादा (₹) (० = अमर्यादित)") },
                    supportingText = { Text("सदस्याचे सध्याचे बाकी कर्ज या मर्यादेतून वजा करून उर्वरित कर्ज देता येईल.") },
                    shape = RoundedCornerShape(12.dp),
                    colors = fintechTextFieldColors(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("group_max_loan_limit_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) {
                        showError = true
                    } else {
                        val parsedDailyFine = dailyFine.toDoubleOrNull() ?: 5.0
                        onSave(
                            name,
                            monthlySaving.toDoubleOrNull() ?: 0.0,
                            interestRate.toDoubleOrNull() ?: 1.0,
                            secondaryInterestRate.toDoubleOrNull() ?: 2.0,
                            (dueDay.toIntOrNull() ?: 3).coerceIn(1, 28),
                            parsedDailyFine,
                            initialGroup?.lateFeeAmount ?: parsedDailyFine,
                            bankName,
                            (maxLoanLimit.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FreshBluePrimary),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("group_save_button")
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("group_cancel_button")
            ) {
                Text(strings.cancel)
            }
        }
    )
}

@Composable
fun MemberFormDialog(
    initialMember: MemberFinancials?,
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, email: String, role: MemberRole) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val strings = LocalAppStrings.current
    var name by remember(initialMember) { mutableStateOf(initialMember?.name.orEmpty()) }
    var phone by remember(initialMember) { mutableStateOf(initialMember?.phone.orEmpty()) }
    var email by remember(initialMember) { mutableStateOf(initialMember?.email.orEmpty()) }
    var role by remember(initialMember) {
        val initRole = initialMember?.role ?: MemberRole.MEMBER
        mutableStateOf(if (initRole == MemberRole.TREASURER) MemberRole.MEMBER else initRole)
    }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = PureWhiteSurface,
        title = {
            Text(
                text = if (initialMember == null) strings.addMember else strings.editMember,
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        showError = false
                    },
                    label = { Text(strings.memberName) },
                    shape = RoundedCornerShape(12.dp),
                    colors = fintechTextFieldColors(),
                    isError = showError && name.isBlank(),
                    supportingText = if (showError && name.isBlank()) {
                        { Text(strings.requiredFieldError) }
                    } else null,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("member_name_input")
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(strings.phone) },
                    shape = RoundedCornerShape(12.dp),
                    colors = fintechTextFieldColors(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("member_phone_input")
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text(strings.memberEmail) },
                    shape = RoundedCornerShape(12.dp),
                    colors = fintechTextFieldColors(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("member_email_input")
                )

                Text(
                    text = strings.role,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MemberRole.entries.filter { it != MemberRole.TREASURER }.forEach { item ->
                        val isRoleSelected = role == item
                        FilterChip(
                            selected = isRoleSelected,
                            onClick = { role = item },
                            shape = RoundedCornerShape(12.dp),
                            label = { Text(strings.roleLabel(item)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FreshBlueLightContainer,
                                selectedLabelColor = FreshBluePrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isRoleSelected,
                                borderColor = SoftGoldBorder,
                                selectedBorderColor = FreshBluePrimary
                            )
                        )
                    }
                }

                if (onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("member_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = strings.delete,
                            tint = FreshOrangeDeepText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.delete,
                            color = FreshOrangeDeepText
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) {
                        showError = true
                    } else {
                        onSave(name, phone, email, role)
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FreshBluePrimary),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("member_save_button")
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(strings.cancel)
            }
        }
    )
}

@Composable
fun DeleteMemberWithReasonDialog(
    memberName: String,
    onConfirmDelete: (reason: String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    var reason by remember { mutableStateOf("") }
    var permissionChecked by remember { mutableStateOf(false) }
    val canDelete = reason.trim().length >= 3 && permissionChecked

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = PureWhiteSurface,
        icon = {
            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = strings.delete,
                tint = FreshOrangeDeepText,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = "सदस्य डिलीट करायचा का?",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = FreshOrangeDeepText
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "'$memberName' या सदस्याला गटातून काढून टाकण्यापूर्वी कृपया लेखी कारण नोंदवा व खालील संमती द्या.",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it.take(240) },
                    label = { Text("डिलीट करण्याचे कारण (अनिवार्य) *") },
                    placeholder = { Text("उदा. स्वेच्छेने गट सोडला / बदली झाली") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    colors = fintechTextFieldColors(),
                    isError = reason.isNotEmpty() && reason.trim().length < 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("delete_member_reason_input")
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = FreshOrangeContainer.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, FreshOrangeSecondary.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { permissionChecked = !permissionChecked }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = permissionChecked,
                            onCheckedChange = { permissionChecked = it },
                            modifier = Modifier.testTag("delete_member_permission_checkbox")
                        )
                        Text(
                            text = "होय, मी जबाबदारीने या सदस्याला डिलीट करण्याची परवानगी देत आहे.",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = FreshOrangeDeepText
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = canDelete,
                onClick = { onConfirmDelete(reason.trim()) },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FreshOrangeDeepText),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_delete_member_button")
            ) {
                Text("डिलीट करा", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(strings.cancel)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionFormDialog(
    activeGroup: SavingGroupEntity,
    members: List<MemberEntity>,
    initialTransaction: TransactionEntity?,
    preselectedMemberId: String?,
    availableBalance: Double,
    isDateEditable: (Long) -> Boolean,
    onOpenBorrowFunds: (shortfall: Double) -> Unit,
    onDismiss: () -> Unit,
    onSave: (memberId: String?, type: TransactionType, amount: Double, dateMillis: Long, note: String) -> Unit
) {
    val strings = LocalAppStrings.current
    val availableTypes = remember(initialTransaction) {
        if (initialTransaction != null) {
            TransactionType.entries
        } else {
            listOf(
                TransactionType.OTHER_INCOME,
                TransactionType.OTHER_EXPENSE,
                TransactionType.EXTRA_SAVING,
                TransactionType.SAVING_REFUND,
                TransactionType.LATE_FEE,
                TransactionType.BANK_INTEREST_RECEIVED,
                TransactionType.BANK_INTEREST_PAID,
                TransactionType.BANK_DEPOSIT,
                TransactionType.BANK_WITHDRAWAL
            )
        }
    }
    val initialType = initialTransaction?.let { BachatGatViewModel.parseTransactionType(it.type) }
        ?: TransactionType.OTHER_EXPENSE

    var selectedType by remember(initialTransaction) { mutableStateOf(initialType) }
    var selectedMemberId by remember(initialTransaction, preselectedMemberId) {
        mutableStateOf(
            initialTransaction?.memberId
                ?: preselectedMemberId
                ?: if (initialType.requiresMember) members.firstOrNull()?.id else null
        )
    }
    var amountText by remember(initialTransaction) {
        val initialAmt = initialTransaction?.amount
            ?: if (initialType == TransactionType.MONTHLY_SAVING && activeGroup.monthlySavingAmount > 0) {
                activeGroup.monthlySavingAmount
            } else null
        mutableStateOf(
            initialAmt?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() }.orEmpty()
        )
    }
    var dateMillis by remember(initialTransaction) {
        mutableLongStateOf(initialTransaction?.dateMillis ?: System.currentTimeMillis())
    }
    var note by remember(initialTransaction) { mutableStateOf(initialTransaction?.note.orEmpty()) }
    var memberDropdownOpen by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf(false) }

    val selectedMemberName = members.firstOrNull { it.id == selectedMemberId }?.name
    val outflowBalanceCheckedTypes = setOf(
        TransactionType.LOAN_DISBURSED,
        TransactionType.SAVING_REFUND,
        TransactionType.BANK_LOAN_REPAYMENT,
        TransactionType.BANK_INTEREST_PAID,
        TransactionType.OTHER_EXPENSE
    )
    val requiresBalanceCheck = selectedType in outflowBalanceCheckedTypes
    val previousOutflowCredit = if (initialTransaction != null && initialType in outflowBalanceCheckedTypes) {
        initialTransaction.amount
    } else {
        0.0
    }
    val effectiveAvailable = (availableBalance + previousOutflowCredit).coerceAtLeast(0.0)
    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0
    val isInsufficient = requiresBalanceCheck && parsedAmount > effectiveAvailable + 0.009
    val shortfall = (parsedAmount - effectiveAvailable).coerceAtLeast(0.0)
    val dateLocked = !isDateEditable(dateMillis)

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { dateMillis = it }
                        showDatePicker = false
                    }
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(strings.cancel)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = PureWhiteSurface,
        title = {
            Text(
                text = if (initialTransaction == null) strings.addTransaction else strings.editTransaction,
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = strings.category,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableTypes.forEach { type ->
                        val isTypeSelected = selectedType == type
                        FilterChip(
                            selected = isTypeSelected,
                            onClick = {
                                selectedType = type
                                if (initialTransaction == null) {
                                    when (type) {
                                        TransactionType.MONTHLY_SAVING -> {
                                            if (activeGroup.monthlySavingAmount > 0) {
                                                val v = activeGroup.monthlySavingAmount
                                                amountText = if (v % 1.0 == 0.0) v.toInt().toString() else v.toString()
                                            }
                                        }
                                        TransactionType.LATE_FEE -> {
                                            if (activeGroup.lateFeeAmount > 0) {
                                                val v = activeGroup.lateFeeAmount
                                                amountText = if (v % 1.0 == 0.0) v.toInt().toString() else v.toString()
                                            }
                                        }
                                        else -> Unit
                                    }
                                }
                                if (!type.requiresMember) {
                                    selectedMemberId = null
                                } else if (selectedMemberId == null) {
                                    selectedMemberId = members.firstOrNull()?.id
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            label = { Text(strings.transactionTypeLabel(type)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FreshBluePrimary,
                                selectedLabelColor = PureWhiteSurface
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isTypeSelected,
                                borderColor = SoftGoldBorder,
                                selectedBorderColor = FreshBluePrimary
                            ),
                            modifier = Modifier.testTag("tx_type_${type.name.lowercase()}")
                        )
                    }
                }

                if (requiresBalanceCheck) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (effectiveAvailable > 0.0) FreshGreenContainer else FreshOrangeContainer,
                        border = BorderStroke(
                            1.dp,
                            if (effectiveAvailable > 0.0) FreshGreenAccent.copy(alpha = 0.4f) else FreshOrangeSecondary.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${strings.availableBalanceLabel} ${ReportGenerator.formatRupees(effectiveAvailable)}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (effectiveAvailable > 0.0) FreshGreenDeepText else FreshOrangeDeepText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        amountError = false
                    },
                    label = { Text(strings.amount) },
                    shape = RoundedCornerShape(12.dp),
                    colors = fintechTextFieldColors(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = amountError || isInsufficient,
                    supportingText = when {
                        isInsufficient -> ({ Text(strings.insufficientBalanceError) })
                        amountError -> ({ Text(strings.invalidAmountError) })
                        else -> null
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tx_amount_input")
                )

                if (isInsufficient) {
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
                            .testTag("tx_open_borrow_button")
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

                // Member Selector
                if (members.isNotEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = selectedMemberName ?: strings.noMemberSelected,
                            onValueChange = {},
                            readOnly = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = fintechTextFieldColors(),
                            label = { Text(strings.selectMember) },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.KeyboardArrowDown,
                                    contentDescription = strings.selectMember
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { memberDropdownOpen = true }
                                .testTag("tx_member_dropdown")
                        )
                        // Transparent clickable overlay to ensure reliable taps on readOnly OutlinedTextField
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { memberDropdownOpen = true }
                        )
                        DropdownMenu(
                            expanded = memberDropdownOpen,
                            onDismissRequest = { memberDropdownOpen = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(strings.noMemberSelected) },
                                onClick = {
                                    selectedMemberId = null
                                    memberDropdownOpen = false
                                }
                            )
                            members.forEach { member ->
                                DropdownMenuItem(
                                    text = { Text(member.name) },
                                    onClick = {
                                        selectedMemberId = member.id
                                        memberDropdownOpen = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Date Selector
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("tx_date_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = strings.date,
                        modifier = Modifier.size(18.dp)
                    )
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
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(strings.note) },
                    placeholder = { Text(strings.noteHint) },
                    shape = RoundedCornerShape(12.dp),
                    colors = fintechTextFieldColors(),
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tx_note_input")
                )
            }
        },
        confirmButton = {
            Button(
                enabled = !isInsufficient && !dateLocked,
                onClick = {
                    val parsed = amountText.toDoubleOrNull()
                    if (parsed == null || parsed <= 0.0) {
                        amountError = true
                    } else {
                        onSave(selectedMemberId, selectedType, parsed, dateMillis, note)
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FreshBluePrimary),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("tx_save_button")
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(strings.cancel)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberPassbookSheet(
    member: MemberFinancials,
    memberTransactions: List<TransactionEntity>,
    canEdit: Boolean,
    canEditTransaction: (TransactionEntity) -> Boolean,
    onDismiss: () -> Unit,
    onAddTransactionClick: () -> Unit,
    onEditTransactionClick: (TransactionEntity) -> Unit
) {
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .padding(bottom = 22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = member.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = buildString {
                            append(strings.roleLabel(member.role))
                            if (member.phone.isNotBlank()) {
                                append(" • ")
                                append(member.phone)
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (member.email.isNotBlank()) {
                        Text(
                            text = member.email,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (canEdit) {
                    Button(
                        onClick = onAddTransactionClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FreshBluePrimary),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("passbook_add_tx_button")
                    ) {
                        Text(strings.recordForMember)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PassbookStatBox(
                    label = strings.totalSavings,
                    value = ReportGenerator.formatRupees(member.totalSavings),
                    highlight = FreshGreenAccent,
                    modifier = Modifier.weight(1f)
                )
                PassbookStatBox(
                    label = strings.activeLoan,
                    value = ReportGenerator.formatRupees(member.activeLoanBalance),
                    highlight = FreshOrangeSecondary,
                    modifier = Modifier.weight(1f)
                )
                PassbookStatBox(
                    label = strings.interestPaid,
                    value = ReportGenerator.formatRupees(member.totalInterestPaid),
                    highlight = FreshSkyBlue,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "${strings.memberTransactions} (${memberTransactions.size})",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(6.dp))

            if (memberTransactions.isEmpty()) {
                Text(
                    text = strings.noTransactionsYet,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(memberTransactions, key = { it.id }) { tx ->
                        TransactionRowCard(
                            transaction = tx,
                            memberName = null,
                            onClick = { if (canEditTransaction(tx)) onEditTransactionClick(tx) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PassbookStatBox(
    label: String,
    value: String,
    highlight: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = PureWhiteSurface,
        border = BorderStroke(1.dp, SoftGoldBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = highlight,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ConfirmDeleteDialog(
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = PureWhiteSurface,
        title = { Text(strings.confirmDeleteTitle) },
        text = { Text(message) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FreshOrangeSecondary),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_delete_button")
            ) {
                Text(strings.delete)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(strings.cancel)
            }
        }
    )
}
