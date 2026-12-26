package com.bachatgat.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AddBusiness
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Switch
import com.bachatgat.app.data.local.SavingGroupEntity
import com.bachatgat.app.data.remote.RemoteAppConfig
import com.bachatgat.app.data.security.MemberPasswordGenerator
import com.bachatgat.app.ui.components.fintechTextFieldColors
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
import com.bachatgat.app.ui.theme.PureWhiteSurface
import com.bachatgat.app.ui.theme.SoftGoldBorder
import com.bachatgat.app.ui.theme.WarmWhiteGoldenBg
import com.bachatgat.app.ui.viewmodel.BachatGatUiState
import java.util.Calendar
import kotlin.random.Random

private fun generateRandomBgCode(): String {
    val digits = Random.nextInt(10000, 99999)
    val suffix = ('A'..'Z').random()
    return "BG${digits}${suffix}"
}

private val MARATHI_MONTHS_LIST = listOf(
    "जानेवारी", "फेब्रुवारी", "मार्च", "एप्रिल", "मे", "जून",
    "जुलै", "ऑगस्ट", "सप्टेंबर", "ऑक्टोबर", "नोव्हेंबर", "डिसेंबर"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuperAdminScreen(
    uiState: BachatGatUiState,
    snackbarHostState: SnackbarHostState,
    onRefreshGroups: () -> Unit,
    onRegisterGroup: (
        groupName: String,
        groupCode: String,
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
        onDone: (SavingGroupEntity, String) -> Unit
    ) -> Unit,
    onOpenGroup: (SavingGroupEntity) -> Unit,
    onDeleteGroup: (String) -> Unit,
    onResetGroupOpening: (groupCode: String, clearEntries: Boolean) -> Unit = { _, _ -> },
    onBackAndLock: () -> Unit,
    remoteAppConfig: RemoteAppConfig = RemoteAppConfig(),
    onSaveRemoteAppConfig: (RemoteAppConfig) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current

    var groupName by remember { mutableStateOf("") }
    var groupCode by remember { mutableStateOf(generateRandomBgCode()) }
    var startMonth by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.MONTH) + 1) }
    var startYear by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.YEAR)) }
    var monthExpanded by remember { mutableStateOf(false) }
    var yearExpanded by remember { mutableStateOf(false) }

    var monthlySaving by remember { mutableStateOf("1000") }
    var regularRate by remember { mutableStateOf("1") }
    var extraRate by remember { mutableStateOf("2") }

    var presidentName by remember { mutableStateOf("") }
    var presidentPhone by remember { mutableStateOf("") }
    var presidentPassword by remember { mutableStateOf("") }
    var secretaryName by remember { mutableStateOf("") }
    var secretaryPhone by remember { mutableStateOf("") }
    var secretaryPassword by remember { mutableStateOf("") }

    var createdSuccessPair by remember { mutableStateOf<Pair<SavingGroupEntity, String>?>(null) }
    var deletingGroup by remember { mutableStateOf<SavingGroupEntity?>(null) }
    var resettingOpeningGroup by remember { mutableStateOf<SavingGroupEntity?>(null) }

    var showRemoteConfigCard by remember { mutableStateOf(false) }
    var rcAnnEnabled by remember(remoteAppConfig) { mutableStateOf(remoteAppConfig.announcementEnabled) }
    var rcAnnTitle by remember(remoteAppConfig) { mutableStateOf(remoteAppConfig.announcementTitle) }
    var rcAnnMsg by remember(remoteAppConfig) { mutableStateOf(remoteAppConfig.announcementMessage) }
    var rcLatestVer by remember(remoteAppConfig) { mutableStateOf(remoteAppConfig.latestVersionCode.toString()) }
    var rcMinVer by remember(remoteAppConfig) { mutableStateOf(remoteAppConfig.minSupportedVersionCode.toString()) }
    var rcUpdateMsg by remember(remoteAppConfig) { mutableStateOf(remoteAppConfig.updateMessage) }
    var rcDefSaving by remember(remoteAppConfig) { mutableStateOf(remoteAppConfig.defaultMonthlySaving.toInt().toString()) }
    var rcDefLateFee by remember(remoteAppConfig) { mutableStateOf(remoteAppConfig.defaultLateFee.toInt().toString()) }
    var rcDefDueDay by remember(remoteAppConfig) { mutableStateOf(remoteAppConfig.defaultDueDay.toString()) }
    var rcDefDailyFine by remember(remoteAppConfig) { mutableStateOf(remoteAppConfig.defaultDailyFine.toInt().toString()) }

    fun shareGroupCodeText(group: SavingGroupEntity, presPwdHint: String) {
        val text = buildString {
            appendLine("*संचय समृद्धी - बचत गट नोंदणी*")
            appendLine("बचत गट: ${group.name}")
            appendLine("बचतगट कोड: ${group.id}")
            if (group.presidentName.isNotBlank()) {
                val pwd = presPwdHint.ifBlank { MemberPasswordGenerator.defaultPasswordForMember(group.presidentName) }
                appendLine("अध्यक्ष: ${group.presidentName} (पासवर्ड: $pwd)")
            }
            if (group.secretaryName.isNotBlank()) {
                val secPwd = MemberPasswordGenerator.defaultPasswordForMember(group.secretaryName)
                appendLine("सचिव: ${group.secretaryName} (पासवर्ड: $secPwd)")
            }
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, strings.shareAppTitle))
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = WarmWhiteGoldenBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(
                color = FreshBluePrimary,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackAndLock,
                        modifier = Modifier.testTag("super_admin_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = strings.backAction,
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.superAdminTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White
                        )
                        Text(
                            text = strings.superAdminSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onRefreshGroups,
                        enabled = !uiState.isAdminBusy,
                        modifier = Modifier.testTag("super_admin_refresh_button")
                    ) {
                        if (uiState.isAdminBusy) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = strings.refreshAction,
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.navigationBars),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Registration Form Card
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                        border = BorderStroke(1.dp, SoftGoldBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.AddBusiness,
                                    contentDescription = strings.superAdminCreateGroup,
                                    tint = FreshBluePrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.superAdminCreateGroup,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = FreshBlueDeepText
                                )
                            }

                            OutlinedTextField(
                                value = groupName,
                                onValueChange = { groupName = it },
                                label = { Text(strings.groupNameLabel) },
                                placeholder = { Text("उदा. शिवतेज बचत गट") },
                                singleLine = true,
                                colors = fintechTextFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_group_name_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = groupCode,
                                    onValueChange = { groupCode = it.uppercase() },
                                    label = { Text(strings.groupCodeInputLabel) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                                    colors = fintechTextFieldColors(),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("admin_group_code_input")
                                )
                                OutlinedButton(
                                    onClick = { groupCode = generateRandomBgCode() },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(54.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Refresh,
                                        contentDescription = "नवीन कोड",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("नवीन कोड")
                                }
                            }

                            // Start Month & Year
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ExposedDropdownMenuBox(
                                    expanded = monthExpanded,
                                    onExpandedChange = { monthExpanded = !monthExpanded },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    OutlinedTextField(
                                        value = MARATHI_MONTHS_LIST.getOrElse(startMonth - 1) { "जानेवारी" },
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("सुरुवात महिना") },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = monthExpanded) },
                                        colors = fintechTextFieldColors(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    )
                                    ExposedDropdownMenu(
                                        expanded = monthExpanded,
                                        onDismissRequest = { monthExpanded = false }
                                    ) {
                                        MARATHI_MONTHS_LIST.forEachIndexed { idx, label ->
                                            DropdownMenuItem(
                                                text = { Text(label) },
                                                onClick = {
                                                    startMonth = idx + 1
                                                    monthExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }

                                ExposedDropdownMenuBox(
                                    expanded = yearExpanded,
                                    onExpandedChange = { yearExpanded = !yearExpanded },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    OutlinedTextField(
                                        value = startYear.toString(),
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("सुरुवात वर्ष") },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = yearExpanded) },
                                        colors = fintechTextFieldColors(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    )
                                    ExposedDropdownMenu(
                                        expanded = yearExpanded,
                                        onDismissRequest = { yearExpanded = false }
                                    ) {
                                        (2018..2030).forEach { yr ->
                                            DropdownMenuItem(
                                                text = { Text(yr.toString()) },
                                                onClick = {
                                                    startYear = yr
                                                    yearExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = monthlySaving,
                                    onValueChange = { monthlySaving = it },
                                    label = { Text(strings.monthlySavingDefault) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = fintechTextFieldColors(),
                                    modifier = Modifier.weight(1.2f)
                                )
                                OutlinedTextField(
                                    value = regularRate,
                                    onValueChange = { regularRate = it },
                                    label = { Text("नियमित %") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    colors = fintechTextFieldColors(),
                                    modifier = Modifier.weight(0.9f)
                                )
                                OutlinedTextField(
                                    value = extraRate,
                                    onValueChange = { extraRate = it },
                                    label = { Text("जादा %") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    colors = fintechTextFieldColors(),
                                    modifier = Modifier.weight(0.9f)
                                )
                            }

                            HorizontalDivider(color = SoftGoldBorder.copy(alpha = 0.6f))

                            Text(
                                text = "अध्यक्ष व सचिव माहिती (दोन्ही अनिवार्य)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = FreshBluePrimary
                            )

                            OutlinedTextField(
                                value = presidentName,
                                onValueChange = { presidentName = it },
                                label = { Text("${strings.rolePresident} पूर्ण नाव *") },
                                singleLine = true,
                                colors = fintechTextFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_president_name_input")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = presidentPhone,
                                    onValueChange = { presidentPhone = it },
                                    label = { Text("${strings.rolePresident} मोबाईल *") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    colors = fintechTextFieldColors(),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("admin_president_phone_input")
                                )
                                OutlinedTextField(
                                    value = presidentPassword,
                                    onValueChange = { presidentPassword = it },
                                    label = { Text("पासवर्ड (ऐच्छिक)") },
                                    singleLine = true,
                                    colors = fintechTextFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            OutlinedTextField(
                                value = secretaryName,
                                onValueChange = { secretaryName = it },
                                label = { Text("${strings.roleSecretary} पूर्ण नाव *") },
                                singleLine = true,
                                colors = fintechTextFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_secretary_name_input")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = secretaryPhone,
                                    onValueChange = { secretaryPhone = it },
                                    label = { Text("${strings.roleSecretary} मोबाईल *") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    colors = fintechTextFieldColors(),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("admin_secretary_phone_input")
                                )
                                OutlinedTextField(
                                    value = secretaryPassword,
                                    onValueChange = { secretaryPassword = it },
                                    label = { Text("पासवर्ड (ऐच्छिक)") },
                                    singleLine = true,
                                    colors = fintechTextFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Button(
                                onClick = {
                                    onRegisterGroup(
                                        groupName,
                                        groupCode,
                                        startMonth,
                                        startYear,
                                        monthlySaving.toDoubleOrNull() ?: 1000.0,
                                        regularRate.toDoubleOrNull() ?: 1.0,
                                        extraRate.toDoubleOrNull() ?: 2.0,
                                        presidentName,
                                        presidentPhone,
                                        presidentPassword,
                                        secretaryName,
                                        secretaryPhone,
                                        secretaryPassword
                                    ) { created, pwdUsed ->
                                        createdSuccessPair = created to pwdUsed
                                        groupName = ""
                                        groupCode = generateRandomBgCode()
                                        presidentName = ""
                                        presidentPhone = ""
                                        presidentPassword = ""
                                        secretaryName = ""
                                        secretaryPhone = ""
                                        secretaryPassword = ""
                                    }
                                },
                                enabled = !uiState.isAdminBusy &&
                                    groupName.isNotBlank() &&
                                    groupCode.isNotBlank() &&
                                    presidentName.isNotBlank() &&
                                    presidentPhone.isNotBlank() &&
                                    secretaryName.isNotBlank() &&
                                    secretaryPhone.isNotBlank(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FreshGreenAccent,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("admin_register_group_button")
                            ) {
                                Text(
                                    text = strings.superAdminCreateGroup,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                                )
                            }
                        }
                    }
                }

                // Registered Groups Header
                // Server-Controlled App Config (Update without Play Store release)
                item(key = "admin_remote_config_card") {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                        border = BorderStroke(1.dp, SoftGoldBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "सर्व्हर सेटिंग्ज व सूचना",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = FreshBlueDeepText
                                    )
                                    Text(
                                        text = "Play Store अपडेटशिवाय सूचना व नियम बदला",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CrispInkSecondary
                                    )
                                }
                                TextButton(
                                    onClick = { showRemoteConfigCard = !showRemoteConfigCard },
                                    modifier = Modifier.testTag("admin_toggle_remote_config")
                                ) {
                                    Text(if (showRemoteConfigCard) "बंद करा" else "उघडा")
                                }
                            }

                            if (showRemoteConfigCard) {
                                HorizontalDivider(color = SoftGoldBorder.copy(alpha = 0.6f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "सर्व युजर्सना सूचना दाखवा",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = CrispInkPrimary
                                    )
                                    Switch(
                                        checked = rcAnnEnabled,
                                        onCheckedChange = { rcAnnEnabled = it },
                                        modifier = Modifier.testTag("admin_announcement_switch")
                                    )
                                }
                                OutlinedTextField(
                                    value = rcAnnTitle,
                                    onValueChange = { rcAnnTitle = it },
                                    label = { Text("सूचनेचे शीर्षक") },
                                    singleLine = true,
                                    colors = fintechTextFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = rcAnnMsg,
                                    onValueChange = { rcAnnMsg = it },
                                    label = { Text("सूचना मजकूर") },
                                    minLines = 2,
                                    maxLines = 4,
                                    colors = fintechTextFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = rcDefSaving,
                                        onValueChange = { rcDefSaving = it },
                                        label = { Text("बचत (₹)") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        colors = fintechTextFieldColors(),
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = rcDefDueDay,
                                        onValueChange = { rcDefDueDay = it },
                                        label = { Text("अंतिम तारीख") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        colors = fintechTextFieldColors(),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = rcDefLateFee,
                                        onValueChange = { rcDefLateFee = it },
                                        label = { Text("लेट फी (₹)") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        colors = fintechTextFieldColors(),
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = rcDefDailyFine,
                                        onValueChange = { rcDefDailyFine = it },
                                        label = { Text("दैनंदिन दंड (₹)") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        colors = fintechTextFieldColors(),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = rcLatestVer,
                                        onValueChange = { rcLatestVer = it },
                                        label = { Text("नवीन व्हर्जन कोड") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        colors = fintechTextFieldColors(),
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = rcMinVer,
                                        onValueChange = { rcMinVer = it },
                                        label = { Text("किमान व्हर्जन कोड") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        colors = fintechTextFieldColors(),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                OutlinedTextField(
                                    value = rcUpdateMsg,
                                    onValueChange = { rcUpdateMsg = it },
                                    label = { Text("अपडेट संदेश (ऐच्छिक)") },
                                    singleLine = true,
                                    colors = fintechTextFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        onSaveRemoteAppConfig(
                                            remoteAppConfig.copy(
                                                announcementEnabled = rcAnnEnabled,
                                                announcementTitle = rcAnnTitle.trim(),
                                                announcementMessage = rcAnnMsg.trim(),
                                                latestVersionCode = rcLatestVer.toIntOrNull() ?: remoteAppConfig.latestVersionCode,
                                                minSupportedVersionCode = rcMinVer.toIntOrNull() ?: remoteAppConfig.minSupportedVersionCode,
                                                updateMessage = rcUpdateMsg.trim(),
                                                defaultMonthlySaving = rcDefSaving.toDoubleOrNull() ?: remoteAppConfig.defaultMonthlySaving,
                                                defaultLateFee = rcDefLateFee.toDoubleOrNull() ?: remoteAppConfig.defaultLateFee,
                                                defaultDueDay = rcDefDueDay.toIntOrNull() ?: remoteAppConfig.defaultDueDay,
                                                defaultDailyFine = rcDefDailyFine.toDoubleOrNull() ?: remoteAppConfig.defaultDailyFine
                                            )
                                        )
                                    },
                                    enabled = !uiState.isAdminBusy,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = FreshBluePrimary,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("admin_save_remote_config_button")
                                ) {
                                    Text("सर्व्हरवर जतन करा")
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "नोंदणीकृत बचत गट (${uiState.adminRegisteredGroups.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = FreshBlueDeepText
                    )
                }

                if (uiState.adminRegisteredGroups.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = PureWhiteSurface,
                            border = BorderStroke(1.dp, SoftGoldBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "अद्याप एकही नोंदणीकृत बचत गट आढळला नाही किंवा रिफ्रेश दाबा.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CrispInkSecondary,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(uiState.adminRegisteredGroups, key = { it.id }) { grp ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                            border = BorderStroke(1.dp, SoftGoldBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = grp.name,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = FreshBlueDeepText
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = FreshBlueLightContainer
                                        ) {
                                            Text(
                                                text = "कोड: ${grp.id}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = FreshBluePrimary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { deletingGroup = grp },
                                        modifier = Modifier.testTag("admin_delete_${grp.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = strings.delete,
                                            tint = FreshOrangeDeepText
                                        )
                                    }
                                }

                                if (grp.presidentName.isNotBlank() || grp.secretaryName.isNotBlank()) {
                                    Text(
                                        text = buildString {
                                            if (grp.presidentName.isNotBlank()) append("अध्यक्ष: ${grp.presidentName} ")
                                            if (grp.secretaryName.isNotBlank()) append("• सचिव: ${grp.secretaryName}")
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CrispInkSecondary
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { shareGroupCodeText(grp, "") },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Share,
                                            contentDescription = strings.shareAppTitle,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text("कोड शेअर", maxLines = 1)
                                    }
                                    Button(
                                        onClick = { onOpenGroup(grp) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = FreshBluePrimary),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.OpenInNew,
                                            contentDescription = "उघडा",
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text("गट उघडा", maxLines = 1)
                                    }
                                }
                                OutlinedButton(
                                    onClick = { resettingOpeningGroup = grp },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, FreshOrangeSecondary.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("admin_reset_opening_${grp.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Refresh,
                                        contentDescription = "वन-टाइम सेटअप रिसेट",
                                        tint = FreshOrangeDeepText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (grp.openingFinalized) {
                                            "वन-टाइम सेटअप रिसेट करा (फायनलाईज लॉक उघडा)"
                                        } else {
                                            "वन-टाइम सेटअप रिसेट करा (शून्यापासून सुरू)"
                                        },
                                        color = FreshOrangeDeepText,
                                        fontWeight = FontWeight.Bold,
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

    createdSuccessPair?.let { (group, presPwd) ->
        AlertDialog(
            onDismissRequest = { createdSuccessPair = null },
            title = {
                Text(
                    text = strings.superAdminGroupRegisteredMsg,
                    fontWeight = FontWeight.ExtraBold,
                    color = FreshGreenDeepText
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "बचत गट: ${group.name}", fontWeight = FontWeight.Bold)
                    Surface(shape = RoundedCornerShape(8.dp), color = FreshGreenContainer) {
                        Text(
                            text = "बचतगट कोड: ${group.id}",
                            fontWeight = FontWeight.ExtraBold,
                            color = FreshGreenDeepText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    if (presPwd.isNotBlank()) {
                        Text(text = "अध्यक्ष पासवर्ड: $presPwd", color = CrispInkPrimary)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        shareGroupCodeText(group, presPwd)
                        createdSuccessPair = null
                    }
                ) {
                    Text("WhatsApp / शेअर करा")
                }
            },
            dismissButton = {
                TextButton(onClick = { createdSuccessPair = null }) {
                    Text("OK")
                }
            }
        )
    }

    deletingGroup?.let { grp ->
        AlertDialog(
            onDismissRequest = { deletingGroup = null },
            title = {
                Text(
                    text = "बचत गट हटवायचा का?",
                    fontWeight = FontWeight.ExtraBold,
                    color = FreshOrangeDeepText
                )
            },
            text = {
                Text("${grp.name} (${grp.id}) हा गट आणि त्याची सर्व माहिती कायमची हटवली जाईल.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteGroup(grp.id)
                        deletingGroup = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FreshOrangeDeepText)
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingGroup = null }) {
                    Text(strings.cancelAction)
                }
            }
        )
    }

    resettingOpeningGroup?.let { grp ->
        var clearEntries by remember(grp.id) { mutableStateOf(true) }
        AlertDialog(
            onDismissRequest = { resettingOpeningGroup = null },
            title = {
                Text(
                    text = "वन-टाइम सेटअप रिसेट करायचा का?",
                    fontWeight = FontWeight.ExtraBold,
                    color = FreshOrangeDeepText
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${grp.name} (${grp.id}) या गटाचा वन-टाइम सेटअप अनलॉक / रिसेट केला जाईल जेणेकरून ते परत शून्यापासून सुरुवात करू शकतील.")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Switch(
                            checked = clearEntries,
                            onCheckedChange = { clearEntries = it }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "पूर्वीच्या ओपनिंग नोंदीही साफ करा",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetGroupOpening(grp.id, clearEntries)
                        resettingOpeningGroup = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FreshOrangeDeepText)
                ) {
                    Text("रिसेट करा")
                }
            },
            dismissButton = {
                TextButton(onClick = { resettingOpeningGroup = null }) {
                    Text(strings.cancelAction)
                }
            }
        )
    }
}
