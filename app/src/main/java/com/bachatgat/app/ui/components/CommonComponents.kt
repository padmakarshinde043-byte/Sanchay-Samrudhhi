package com.bachatgat.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AddCard
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Percent
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bachatgat.app.R
import com.bachatgat.app.data.export.ReportGenerator
import com.bachatgat.app.data.local.SavingGroupEntity
import com.bachatgat.app.data.local.TransactionEntity
import com.bachatgat.app.data.model.OfficerRole
import com.bachatgat.app.data.model.PeriodFilter
import com.bachatgat.app.data.model.PeriodSummary
import com.bachatgat.app.data.model.TransactionType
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
import com.bachatgat.app.ui.theme.GoldenGlowAmber
import com.bachatgat.app.ui.theme.GoldenGlowBright
import com.bachatgat.app.ui.theme.GoldenGlowCore
import com.bachatgat.app.ui.theme.PureWhiteSurface
import com.bachatgat.app.ui.theme.RoyalMaroonAccent
import com.bachatgat.app.ui.theme.SoftGoldBorder
import com.bachatgat.app.ui.theme.SoftGoldChampagne
import com.bachatgat.app.ui.theme.SoftWarmOutline
import com.bachatgat.app.ui.theme.WarmGoldAccent
import com.bachatgat.app.ui.theme.WarmWhiteGoldenBg
import com.bachatgat.app.ui.viewmodel.BachatGatViewModel

/**
 * Zero-overhead tactile hook; native Material ripple provides responsive feedback
 * without allocating per-card RenderNodes or press-state coroutine collectors.
 */
@Suppress("UNUSED_PARAMETER")
fun Modifier.pressScaleFeedback(
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true
): Modifier = this

@Composable
fun fintechTextFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = FreshBluePrimary,
    unfocusedBorderColor = SoftWarmOutline,
    focusedLabelColor = FreshBluePrimary,
    unfocusedLabelColor = CrispInkSecondary,
    cursorColor = FreshBluePrimary,
    focusedTextColor = CrispInkPrimary,
    unfocusedTextColor = CrispInkPrimary,
    focusedContainerColor = PureWhiteSurface,
    unfocusedContainerColor = WarmWhiteGoldenBg.copy(alpha = 0.6f)
)

/**
 * Crisp multi-color Google 'G' mark drawn purely with Jetpack Compose Canvas.
 */
@Composable
fun GoogleGIcon(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.21f
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        val topLeft = Offset(inset, inset)

        // Red top-left arc
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = -140f,
            sweepAngle = 95f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        // Yellow left arc
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 140f,
            sweepAngle = 82f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        // Green bottom arc
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 42f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        // Blue right arc
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -10f,
            sweepAngle = 55f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        // Blue horizontal crossbar
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.50f, size.height * 0.50f),
            end = Offset(size.width * 0.94f, size.height * 0.50f),
            strokeWidth = stroke,
            cap = StrokeCap.Butt
        )
    }
}

fun transactionIcon(type: TransactionType): ImageVector = when (type) {
    TransactionType.MONTHLY_SAVING -> Icons.Outlined.Savings
    TransactionType.EXTRA_SAVING -> Icons.Outlined.Savings
    TransactionType.SAVING_REFUND -> Icons.Outlined.Payments
    TransactionType.LOAN_DISBURSED -> Icons.Outlined.Payments
    TransactionType.LOAN_REPAYMENT -> Icons.Outlined.AddCard
    TransactionType.LOAN_INTEREST -> Icons.Outlined.Percent
    TransactionType.LATE_FEE -> Icons.Outlined.Gavel
    TransactionType.BANK_DEPOSIT -> Icons.Outlined.AccountBalance
    TransactionType.BANK_WITHDRAWAL -> Icons.Outlined.AccountBalanceWallet
    TransactionType.BANK_LOAN_REPAYMENT -> Icons.Outlined.AccountBalance
    TransactionType.BANK_INTEREST_RECEIVED -> Icons.Outlined.Percent
    TransactionType.BANK_INTEREST_PAID -> Icons.Outlined.Percent
    TransactionType.OTHER_EXPENSE -> Icons.Outlined.ReceiptLong
    TransactionType.OTHER_INCOME -> Icons.Outlined.AttachMoney
    TransactionType.EXTERNAL_BORROWING -> Icons.Outlined.AccountBalance
    TransactionType.EXTERNAL_INVESTMENT_DISBURSED -> Icons.Outlined.TrendingUp
    TransactionType.EXTERNAL_INVESTMENT_PRINCIPAL_RETURN -> Icons.Outlined.Savings
    TransactionType.EXTERNAL_INVESTMENT_INTEREST -> Icons.Outlined.Percent
}

@Composable
fun transactionBadgeColors(type: TransactionType): Pair<Color, Color> = when (type) {
    TransactionType.MONTHLY_SAVING,
    TransactionType.EXTRA_SAVING,
    TransactionType.LOAN_REPAYMENT,
    TransactionType.OTHER_INCOME,
    TransactionType.EXTERNAL_BORROWING,
    TransactionType.BANK_INTEREST_RECEIVED,
    TransactionType.EXTERNAL_INVESTMENT_PRINCIPAL_RETURN,
    TransactionType.EXTERNAL_INVESTMENT_INTEREST -> FreshGreenContainer to FreshGreenAccent

    TransactionType.BANK_DEPOSIT,
    TransactionType.BANK_WITHDRAWAL -> FreshSkyContainer to FreshSkyBlue

    TransactionType.LOAN_INTEREST,
    TransactionType.LATE_FEE -> FreshBlueLightContainer to FreshBluePrimary

    TransactionType.LOAN_DISBURSED,
    TransactionType.SAVING_REFUND,
    TransactionType.BANK_LOAN_REPAYMENT,
    TransactionType.BANK_INTEREST_PAID,
    TransactionType.OTHER_EXPENSE,
    TransactionType.EXTERNAL_INVESTMENT_DISBURSED -> FreshOrangeContainer to FreshOrangeSecondary
}

/**
 * Signature SmartBachat Plus brand logo badge with a stationary upright emblem,
 * pulsing warm golden halo aura, shimmering metallic gold border, and a soft
 * diagonal golden light sweep (no rotation).
 */
@Composable
fun GoldenGlowLogoBadge(
    contentDescription: String,
    size: Dp,
    cornerRadius: Dp = 14.dp,
    borderWidth: Dp = 2.dp,
    glowPadding: Dp = 8.dp,
    isIntense: Boolean = false,
    imageTestTag: String? = null,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "golden_glow_logo")
    val pulseDuration = if (isIntense) 1050 else 1900
    val shimmerDuration = if (isIntense) 1800 else 2800

    val glowPulse by infiniteTransition.animateFloat(
        initialValue = if (isIntense) 0.55f else 0.30f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = pulseDuration, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "golden_glow_pulse"
    )

    val sheenProgress by infiniteTransition.animateFloat(
        initialValue = -0.55f,
        targetValue = 1.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = shimmerDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "golden_glow_sheen"
    )

    val outerShape = RoundedCornerShape(cornerRadius)
    val innerRadius = (cornerRadius - borderWidth).coerceAtLeast(2.dp)
    val innerShape = RoundedCornerShape(innerRadius)

    val auraAlpha = (if (isIntense) 0.52f else 0.32f) * glowPulse
    val sheenPeakAlpha = (if (isIntense) 0.42f else 0.26f)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size + glowPadding)
            .drawBehind {
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                val maxRadius = (this.size.minDimension / 2f) * (0.92f + 0.14f * glowPulse)
                // Soft pulsing outer golden aura
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            GoldenGlowBright.copy(alpha = auraAlpha),
                            GoldenGlowCore.copy(alpha = auraAlpha * 0.62f),
                            GoldenGlowAmber.copy(alpha = auraAlpha * 0.24f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = maxRadius.coerceAtLeast(1f)
                    ),
                    radius = maxRadius,
                    center = center
                )
                // Crisp subtle golden rounded halo behind the badge border
                val ringInset = (glowPadding.toPx() * 0.34f).coerceAtLeast(1f)
                val haloSize = Size(
                    width = (this.size.width - ringInset * 2f).coerceAtLeast(1f),
                    height = (this.size.height - ringInset * 2f).coerceAtLeast(1f)
                )
                drawRoundRect(
                    color = GoldenGlowCore.copy(alpha = (if (isIntense) 0.34f else 0.18f) * glowPulse),
                    topLeft = Offset(ringInset, ringInset),
                    size = haloSize,
                    cornerRadius = CornerRadius(cornerRadius.toPx() + 3.dp.toPx()),
                    style = Stroke(width = (1.5.dp.toPx()) * (0.85f + 0.35f * glowPulse))
                )
            }
    ) {
        val borderSweepOffset = sheenProgress * size.value * 2.4f
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .clip(outerShape)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            WarmGoldAccent,
                            GoldenGlowBright,
                            GoldenGlowCore,
                            GoldenGlowAmber,
                            GoldenGlowBright,
                            WarmGoldAccent
                        ),
                        start = Offset(borderSweepOffset - 180f, 0f),
                        end = Offset(borderSweepOffset + 180f, 240f)
                    )
                )
                .padding(borderWidth)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .matchParentSize()
                    .clip(innerShape)
                    .background(PureWhiteSurface)
                    .drawWithContent {
                        drawContent()
                        // Silky diagonal golden shimmer sweeping across the logo face
                        val w = this.size.width
                        val h = this.size.height
                        val bandX = w * sheenProgress
                        val bandWidth = w * 0.42f
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    GoldenGlowBright.copy(alpha = sheenPeakAlpha * 0.55f),
                                    Color.White.copy(alpha = sheenPeakAlpha * 0.72f),
                                    GoldenGlowCore.copy(alpha = sheenPeakAlpha * 0.35f),
                                    Color.Transparent
                                ),
                                start = Offset(bandX - bandWidth, h * 0.1f),
                                end = Offset(bandX + bandWidth, h * 0.9f)
                            )
                        )
                    }
            ) {
                val imgMod = Modifier
                    .matchParentSize()
                    .clip(innerShape)
                    .let { base -> if (imageTestTag != null) base.testTag(imageTestTag) else base }
                Image(
                    painter = painterResource(id = R.drawable.smart_bachat_logo),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Fit,
                    modifier = imgMod
                )
            }
        }
    }
}

@Composable
fun BrandTopHeader(
    activeGroup: SavingGroupEntity,
    groupCode: String = activeGroup.id,
    loggedInMemberLabel: String? = null,
    onLogoutClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = PureWhiteSurface,
        shadowElevation = 3.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // संचय समृद्धी Prosperity Ribbon: Emerald -> Leaf Green -> Gold -> Saffron -> Maroon
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                FreshBluePrimary,
                                FreshGreenAccent,
                                GoldenGlowCore,
                                FreshSkyBlue,
                                RoyalMaroonAccent,
                                FreshBluePrimary
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GoldenGlowLogoBadge(
                    contentDescription = activeGroup.name,
                    size = 40.dp,
                    cornerRadius = 11.dp,
                    borderWidth = 1.6.dp,
                    glowPadding = 4.dp,
                    imageTestTag = "app_brand_logo"
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activeGroup.name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = FreshBlueDeepText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("app_brand_title")
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    if (groupCode.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = FreshBlueLightContainer
                        ) {
                            Text(
                                text = "[ ${strings.groupCodeBadgePrefix} $groupCode ]",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = FreshBlueDeepText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                if (onLogoutClick != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = onLogoutClick,
                        modifier = Modifier.testTag("header_logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Logout,
                            contentDescription = strings.logoutAction,
                            tint = FreshOrangeDeepText,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
            if (!loggedInMemberLabel.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = FreshGreenContainer,
                    border = BorderStroke(0.8.dp, FreshGreenAccent.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 7.dp)
                ) {
                    Text(
                        text = loggedInMemberLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = FreshGreenDeepText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("header_logged_in_user_label")
                    )
                }
            }
            HorizontalDivider(color = SoftGoldBorder, thickness = 1.dp)
        }
    }
}

@Composable
fun PeriodSelectorRow(
    selectedPeriod: PeriodFilter,
    onSelectPeriod: (PeriodFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PeriodFilter.entries.forEach { period ->
            val selected = period == selectedPeriod
            FilterChip(
                selected = selected,
                onClick = { onSelectPeriod(period) },
                shape = RoundedCornerShape(12.dp),
                label = {
                    Text(
                        text = strings.periodLabel(period),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = PureWhiteSurface,
                    labelColor = CrispInkSecondary,
                    selectedContainerColor = FreshBlueLightContainer,
                    selectedLabelColor = FreshBluePrimary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = SoftGoldBorder,
                    selectedBorderColor = FreshBluePrimary
                ),
                modifier = Modifier.testTag("period_chip_${period.name.lowercase()}")
            )
        }
    }
}

@Composable
fun CashFlowBreakdownCard(
    summary: PeriodSummary,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val savingsColor = FreshGreenAccent
    val otherInflowColor = FreshSkyBlue
    val outflowColor = FreshOrangeSecondary
    val trackColor = SoftGoldChampagne

    val totalVolume = (summary.totalInflow + summary.totalOutflow).coerceAtLeast(1.0)
    val savingsRatio = (summary.totalSavings / totalVolume).toFloat().coerceIn(0f, 1f)
    val otherInflowRatio = ((summary.totalInflow - summary.totalSavings) / totalVolume).toFloat().coerceIn(0f, 1f)
    val outflowRatio = (summary.totalOutflow / totalVolume).toFloat().coerceIn(0f, 1f)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
        border = BorderStroke(1.dp, SoftGoldBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.cashFlowBreakdown,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = CrispInkPrimary
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = FreshBlueLightContainer
                ) {
                    Text(
                        text = "${summary.transactionCount} ${strings.entriesCountSuffix}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = FreshBluePrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
            ) {
                val radius = CornerRadius(size.height / 2f, size.height / 2f)
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = radius
                )
                if (summary.totalInflow + summary.totalOutflow > 0.0) {
                    var currentX = 0f
                    val gap = 3.dp.toPx()

                    val w1 = (size.width * savingsRatio).coerceAtLeast(if (savingsRatio > 0f) 8f else 0f)
                    if (w1 > 0f) {
                        drawRoundRect(
                            color = savingsColor,
                            topLeft = Offset(currentX, 0f),
                            size = Size(w1.coerceAtMost(size.width - currentX), size.height),
                            cornerRadius = radius
                        )
                        currentX += w1 + gap
                    }

                    val w2 = (size.width * otherInflowRatio).coerceAtLeast(if (otherInflowRatio > 0f) 8f else 0f)
                    if (w2 > 0f && currentX < size.width) {
                        drawRoundRect(
                            color = otherInflowColor,
                            topLeft = Offset(currentX, 0f),
                            size = Size(w2.coerceAtMost(size.width - currentX), size.height),
                            cornerRadius = radius
                        )
                        currentX += w2 + gap
                    }

                    val w3 = (size.width * outflowRatio).coerceAtLeast(if (outflowRatio > 0f) 8f else 0f)
                    if (w3 > 0f && currentX < size.width) {
                        drawRoundRect(
                            color = outflowColor,
                            topLeft = Offset(currentX, 0f),
                            size = Size((size.width - currentX).coerceAtLeast(0f), size.height),
                            cornerRadius = radius
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(FreshGreenContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ArrowDownward,
                            contentDescription = strings.inflow,
                            tint = FreshGreenAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = strings.inflow,
                            style = MaterialTheme.typography.labelSmall,
                            color = CrispInkSecondary
                        )
                        Text(
                            text = ReportGenerator.formatRupees(summary.totalInflow),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = FreshGreenAccent
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = strings.outflow,
                            style = MaterialTheme.typography.labelSmall,
                            color = CrispInkSecondary
                        )
                        Text(
                            text = ReportGenerator.formatRupees(summary.totalOutflow),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = FreshOrangeSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(FreshOrangeContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ArrowUpward,
                            contentDescription = strings.outflow,
                            tint = FreshOrangeSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionRowCard(
    transaction: TransactionEntity,
    memberName: String?,
    onClick: () -> Unit,
    onEditClick: (() -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val type = BachatGatViewModel.parseTransactionType(transaction.type)
    val (badgeBg, badgeFg) = transactionBadgeColors(type)
    val amountColor = if (type.isCashInflow) FreshGreenAccent else FreshOrangeSecondary
    val prefix = if (type.isCashInflow) "+" else "−"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("transaction_card_${transaction.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
        border = BorderStroke(1.dp, SoftGoldBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = transactionIcon(type),
                    contentDescription = strings.transactionTypeLabel(type),
                    tint = badgeFg,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(11.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.transactionTypeLabel(type),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = CrispInkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val metaText = buildString {
                    if (!memberName.isNullOrBlank()) {
                        append(memberName)
                        append(" • ")
                    }
                    append(ReportGenerator.formatDate(transaction.dateMillis))
                }
                Text(
                    text = metaText,
                    style = MaterialTheme.typography.bodySmall,
                    color = CrispInkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (transaction.note.isNotBlank()) {
                    Text(
                        text = transaction.note,
                        style = MaterialTheme.typography.labelSmall,
                        color = CrispInkSecondary.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$prefix${ReportGenerator.formatRupees(transaction.amount)}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = amountColor
                )
            }

            if (onEditClick != null) {
                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier.testTag("edit_transaction_${transaction.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = strings.editTransaction,
                        tint = FreshBluePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (onDeleteClick != null) {
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.testTag("delete_transaction_${transaction.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = strings.delete,
                        tint = CrispInkSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
        border = BorderStroke(1.dp, SoftGoldBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(FreshBlueLightContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = FreshBluePrimary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = CrispInkPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = CrispInkSecondary
            )
        }
    }
}
