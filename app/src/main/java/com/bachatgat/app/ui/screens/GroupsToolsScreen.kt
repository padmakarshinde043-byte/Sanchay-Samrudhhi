package com.bachatgat.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bachatgat.app.R
import com.bachatgat.app.data.export.ReportGenerator
import com.bachatgat.app.data.local.MemberEntity
import com.bachatgat.app.data.local.SavingGroupEntity
import com.bachatgat.app.data.model.MemberRole
import com.bachatgat.app.data.model.OfficerRole
import com.bachatgat.app.ui.components.GoldenGlowLogoBadge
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

@Composable
fun GroupsToolsScreen(
    activeGroup: SavingGroupEntity,
    members: List<MemberEntity> = emptyList(),
    loggedInOfficer: OfficerRole?,
    hasPresidentPassword: Boolean,
    hasSecretaryPassword: Boolean,
    isCloudSyncing: Boolean,
    hasPendingLocalSync: Boolean,
    cloudSyncVersion: Long,
    cloudSyncError: String?,
    onManualCloudSyncClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onEditGroupSettingsClick: () -> Unit,
    isOpeningFinalized: Boolean = false,
    onOpenConsolidatedOpening: () -> Unit = {},
    noticesCount: Int = 0,
    onOpenRulesAndNoticesClick: () -> Unit = {},
    onBackupClick: () -> Unit,
    onRestoreClick: () -> Unit,
    appVersionName: String = "",
    isUpdateAvailable: Boolean = false,
    isUpdateDownloaded: Boolean = false,
    isCheckingUpdate: Boolean = false,
    onCheckForUpdateClick: () -> Unit = {},
    onStartUpdateClick: () -> Unit = {},
    onCompleteUpdateClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val canEdit = loggedInOfficer != null
    if (!canEdit) return

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Section 0: Firebase Sync (group-isolated folder)
        item(key = "tools_firebase_sync") {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, SoftGoldBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isCloudSyncing) Icons.Outlined.CloudSync else Icons.Outlined.CloudDone,
                            contentDescription = strings.cloudSectionTitle,
                            tint = FreshBluePrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.cloudSectionTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.cloudSectionSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    val statusContainer = if (hasPendingLocalSync) FreshOrangeContainer else FreshGreenContainer
                    val statusBorder = if (hasPendingLocalSync) FreshOrangeSecondary else FreshGreenAccent
                    val statusTextColor = if (hasPendingLocalSync) FreshOrangeDeepText else FreshGreenDeepText
                    val statusText = if (hasPendingLocalSync) strings.cloudPendingPushStatus else strings.cloudQuotaSafeBadge

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = statusContainer,
                        border = BorderStroke(1.dp, statusBorder.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = statusTextColor,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${strings.cloudVersionPrefix} v$cloudSyncVersion",
                                style = MaterialTheme.typography.labelSmall,
                                color = statusTextColor.copy(alpha = 0.85f)
                            )
                        }
                    }

                    if (!cloudSyncError.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = FreshOrangeContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = cloudSyncError,
                                style = MaterialTheme.typography.bodySmall,
                                color = FreshOrangeDeepText,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val syncInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = onManualCloudSyncClick,
                        enabled = !isCloudSyncing,
                        interactionSource = syncInteraction,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FreshBluePrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .pressScaleFeedback(syncInteraction, enabled = !isCloudSyncing)
                            .testTag("tools_cloud_sync_button")
                    ) {
                        if (isCloudSyncing) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.CloudSync,
                                contentDescription = strings.cloudSyncNowButton,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isCloudSyncing) strings.cloudSyncingStatus else strings.cloudSyncNowButton,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Section 0.5: Official Google Play In-App Update
        item(key = "tools_app_update") {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, SoftGoldBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "अ‍ॅप आवृत्ती व अपडेट",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = when {
                                    isUpdateDownloaded -> "नवीन अपडेट डाउनलोड झाले आहे — रीस्टार्ट करा."
                                    isUpdateAvailable -> "Play Store वर नवीन आवृत्ती उपलब्ध आहे."
                                    else -> "सध्याची आवृत्ती: v$appVersionName"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isUpdateDownloaded || isUpdateAvailable) FreshGreenDeepText else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        val btnInteraction = remember { MutableInteractionSource() }
                        when {
                            isUpdateDownloaded -> Button(
                                onClick = onCompleteUpdateClick,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FreshGreenAccent,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("tools_restart_update_button")
                            ) {
                                Text("रीस्टार्ट करा")
                            }
                            isUpdateAvailable -> Button(
                                onClick = onStartUpdateClick,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FreshBluePrimary,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("tools_start_update_button")
                            ) {
                                Text("अपडेट करा")
                            }
                            else -> OutlinedButton(
                                onClick = onCheckForUpdateClick,
                                enabled = !isCheckingUpdate,
                                interactionSource = btnInteraction,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, FreshBluePrimary.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .pressScaleFeedback(btnInteraction, enabled = !isCheckingUpdate)
                                    .testTag("tools_check_update_button")
                            ) {
                                if (isCheckingUpdate) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        color = FreshBluePrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Text("अपडेट तपासा", color = FreshBluePrimary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 0.8: One-Time Setup (Only visible to logged-in President / Secretary)
        item(key = "tools_consolidated_opening") {
            val openingInteraction = remember { MutableInteractionSource() }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.2.dp, FreshGreenAccent.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.HistoryEdu,
                                contentDescription = strings.consolidatedOpeningTitle,
                                tint = FreshGreenAccent,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.consolidatedOpeningTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = FreshGreenDeepText
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isOpeningFinalized) FreshGreenContainer else FreshOrangeContainer
                        ) {
                            Text(
                                text = if (isOpeningFinalized) "अंतिम (लॉक)" else "४ सोपे प्रश्न",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (isOpeningFinalized) FreshGreenDeepText else FreshOrangeDeepText,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isOpeningFinalized) {
                            "गटाचा मागील हिशोब अंतिम (Final) केला आहे. गरज असल्यास तपशील पाहू शकता."
                        } else {
                            strings.consolidatedOpeningSubtitle
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onOpenConsolidatedOpening,
                        interactionSource = openingInteraction,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FreshGreenAccent,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .pressScaleFeedback(openingInteraction)
                            .testTag("tools_open_consolidated_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.HistoryEdu,
                            contentDescription = strings.consolidatedOpeningTitle,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isOpeningFinalized) "वन-टाइम सेटअप तपशील पहा" else strings.consolidatedOpeningButton,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        // Section 1: Officer Account Controls (Single Logout button only)
        item(key = "tools_officer_security") {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, SoftGoldBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.VerifiedUser,
                            contentDescription = strings.officerSectionTitle,
                            tint = FreshGreenAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.officerSectionTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.officerSectionSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    val presName = activeGroup.presidentName.ifBlank {
                        members.firstOrNull { it.role == MemberRole.PRESIDENT.name }?.name.orEmpty()
                    }.ifBlank { "नोंद नाही" }
                    val secName = activeGroup.secretaryName.ifBlank {
                        members.firstOrNull { it.role == MemberRole.SECRETARY.name }?.name.orEmpty()
                    }.ifBlank { "नोंद नाही" }
                    val currentRoleName = if (loggedInOfficer == OfficerRole.PRESIDENT) strings.rolePresident else strings.roleSecretary

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = FreshGreenContainer.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, FreshGreenAccent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "सध्याचे लॉगिन: $currentRoleName ✓",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = FreshGreenDeepText
                            )
                            Text(
                                text = "${strings.rolePresident}: $presName",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = FreshBlueDeepText
                            )
                            Text(
                                text = "${strings.roleSecretary}: $secName",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = FreshBlueDeepText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val logoutInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = onLogoutClick,
                        interactionSource = logoutInteraction,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FreshOrangeSecondary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .pressScaleFeedback(logoutInteraction)
                            .testTag("tools_logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Logout,
                            contentDescription = strings.logoutAction,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.logoutAction,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Section 2: Group Rules & Settings
        item(key = "tools_group_settings") {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, SoftGoldBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GoldenGlowLogoBadge(
                            contentDescription = activeGroup.name,
                            size = 54.dp,
                            cornerRadius = 13.dp,
                            borderWidth = 1.8.dp,
                            glowPadding = 6.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.groupSettingsSection,
                                style = MaterialTheme.typography.labelMedium,
                                color = FreshBluePrimary
                            )
                            Text(
                                text = activeGroup.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${strings.groupCodeBadgePrefix} ${activeGroup.id}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = FreshGreenDeepText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = SoftGoldBorder.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RuleInfoChip(
                            label = strings.monthlySavingDefault,
                            value = ReportGenerator.formatRupees(activeGroup.monthlySavingAmount),
                            bgColor = FreshGreenContainer,
                            textColor = FreshGreenDeepText,
                            modifier = Modifier.weight(1f)
                        )
                        RuleInfoChip(
                            label = "${strings.colInterestRate} (${strings.regularRateLabel}/${strings.extraRateLabel})",
                            value = "${activeGroup.interestRatePercent.toInt()}% / ${activeGroup.secondaryInterestRatePercent.toInt()}%",
                            bgColor = FreshSkyContainer,
                            textColor = FreshSkyDeepText,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RuleInfoChip(
                            label = strings.dueDayOfMonthLabel,
                            value = "${activeGroup.dueDayOfMonth} ${strings.dayOfMonthSuffix}",
                            bgColor = FreshBlueLightContainer,
                            textColor = FreshBlueDeepText,
                            modifier = Modifier.weight(1f)
                        )
                        RuleInfoChip(
                            label = strings.dailyFineLabel,
                            value = "${ReportGenerator.formatRupees(activeGroup.dailyFineAmount)}/दिवस",
                            bgColor = FreshOrangeContainer,
                            textColor = FreshOrangeDeepText,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (activeGroup.bankName.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SoftGoldChampagne.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AccountBalance,
                                    contentDescription = strings.bankNameOptional,
                                    tint = FreshSkyBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = activeGroup.bankName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    if (activeGroup.maxLoanLimit > 0.0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        RuleInfoChip(
                            label = "कमाल कर्ज मर्यादा",
                            value = ReportGenerator.formatRupees(activeGroup.maxLoanLimit),
                            bgColor = FreshBlueLightContainer,
                            textColor = FreshBlueDeepText,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val editSettingsInteraction = remember { MutableInteractionSource() }
                    FilledTonalButton(
                        onClick = onEditGroupSettingsClick,
                        interactionSource = editSettingsInteraction,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = FreshBlueLightContainer,
                            contentColor = FreshBlueDeepText
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .pressScaleFeedback(editSettingsInteraction)
                            .testTag("edit_group_settings_button")
                    ) {
                        Icon(
                            imageVector = if (canEdit) Icons.Outlined.Edit else Icons.Outlined.Lock,
                            contentDescription = strings.editGroupSettings,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.editGroupSettings)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = onOpenRulesAndNoticesClick,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, FreshSkyBlue.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("tools_rules_notices_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Gavel,
                            contentDescription = strings.tileGroupRulesNotices,
                            tint = FreshSkyDeepText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (noticesCount > 0) "${strings.tileGroupRulesNotices} ($noticesCount)" else strings.tileGroupRulesNotices,
                            color = FreshSkyDeepText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Section 3: Local Backup & Restore
        item(key = "tools_local_backup") {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, SoftGoldBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = strings.backupSection,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.backupSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val backupInteraction = remember { MutableInteractionSource() }
                        FilledTonalButton(
                            onClick = onBackupClick,
                            interactionSource = backupInteraction,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = FreshSkyContainer,
                                contentColor = FreshSkyDeepText
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .pressScaleFeedback(backupInteraction)
                                .testTag("tools_backup_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Backup,
                                contentDescription = strings.backupData,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.backupData,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        val restoreInteraction = remember { MutableInteractionSource() }
                        OutlinedButton(
                            onClick = onRestoreClick,
                            interactionSource = restoreInteraction,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, FreshBluePrimary.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .pressScaleFeedback(restoreInteraction)
                                .testTag("tools_restore_button")
                        ) {
                            Icon(
                                imageVector = if (canEdit) Icons.Outlined.Restore else Icons.Outlined.Lock,
                                contentDescription = strings.restoreData,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.restoreData,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfficerStatusCard(
    roleTitle: String,
    isConfigured: Boolean,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val bg = when {
        isActive -> FreshGreenContainer
        isConfigured -> FreshSkyContainer
        else -> FreshOrangeContainer
    }
    val accent = when {
        isActive -> FreshGreenAccent
        isConfigured -> FreshSkyBlue
        else -> FreshOrangeSecondary
    }
    val textColor = when {
        isActive -> FreshGreenDeepText
        isConfigured -> FreshSkyDeepText
        else -> FreshOrangeDeepText
    }
    val statusText = when {
        isActive -> strings.loggedInAsPrefix.removeSuffix(":")
        isConfigured -> strings.passwordSetStatus
        else -> strings.passwordNotSetStatus
    }

    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 56.dp),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(if (isActive) 1.5.dp else 1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isActive) Icons.Outlined.VerifiedUser else if (isConfigured) Icons.Outlined.Lock else Icons.Outlined.Key,
                    contentDescription = roleTitle,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = roleTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = textColor
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelSmall,
                color = textColor.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RuleInfoChip(
    label: String,
    value: String,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = bgColor
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = textColor,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = textColor.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
