package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CallSplit
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.SouthWest
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CurrencyOption
import com.example.data.LedgerCategory
import com.example.data.LedgerDate
import com.example.data.TransactionType
import com.example.ui.state.CashRunwayState
import com.example.ui.state.CategorySlice
import com.example.ui.state.MonthlyTrendPoint
import com.example.ui.state.NetWorthTrendPoint
import com.example.ui.state.RecentMerchantChip
import com.example.ui.state.SafeToSpendState
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme
import kotlin.math.roundToInt

/**
 * Monolithic Quiet Swiss Luxury Obsidian Vault Hero Card.
 */
@Composable
fun ObsidianVaultHeroCard(
    totalBalanceCents: Long,
    monthNetCents: Long,
    monthKey: String,
    safeToSpend: SafeToSpendState,
    cashRunway: CashRunwayState,
    netWorthTrend: List<NetWorthTrendPoint>,
    currency: CurrencyOption,
    isPrivacyMasked: Boolean,
    isVaultLockedConfigured: Boolean,
    onTogglePrivacy: () -> Unit,
    onOpenVaultSecurity: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    val haptics = LocalHapticFeedback.current
    val sparkColor = if (monthNetCents >= 0L) palette.heroGold else Color(0xFFDF6D5A)

    val sheenTransition = rememberInfiniteTransition(label = "hero_sheen")
    val sheenOffset by sheenTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hero_sheen_offset"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .glassSurface(
                shape = RoundedCornerShape(22.dp),
                fillColor = palette.heroSurface.copy(alpha = 0.90f),
                sheenTop = Color(0x28F6F2E9),
                borderHighlight = palette.heroGold.copy(alpha = 0.56f),
                borderEdge = Color(0x26F6F2E9),
                borderWidth = 1.1.dp,
                shadowElevation = 10.dp
            )
            .testTag("obsidian_vault_hero")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(palette.heroGold.copy(alpha = 0.28f), Color.Transparent),
                            center = Offset(size.width * 0.88f, size.height * 0.14f),
                            radius = size.maxDimension * 0.65f
                        ),
                        center = Offset(size.width * 0.88f, size.height * 0.14f),
                        radius = size.maxDimension * 0.65f
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF2B6449).copy(alpha = 0.24f), Color.Transparent),
                            center = Offset(size.width * 0.08f, size.height * 0.92f),
                            radius = size.maxDimension * 0.50f
                        ),
                        center = Offset(size.width * 0.08f, size.height * 0.92f),
                        radius = size.maxDimension * 0.50f
                    )
                    // Subtle animated diagonal champagne light sheen
                    val sx = size.width * sheenOffset
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                palette.heroGold.copy(alpha = 0.07f),
                                Color(0x0DF6F2E9),
                                Color.Transparent
                            ),
                            start = Offset(sx - size.width * 0.28f, 0f),
                            end = Offset(sx + size.width * 0.28f, size.height)
                        )
                    )
                }
                .padding(22.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // Top row: Eyebrow + Security & Privacy icons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(palette.heroGold)
                        )
                        Text(
                            text = "COFFER VAULT",
                            fontFamily = InterFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.9.sp,
                            color = palette.heroGold
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isVaultLockedConfigured) {
                            Surface(
                                onClick = onOpenVaultSecurity,
                                shape = RoundedCornerShape(999.dp),
                                color = palette.heroGold.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, palette.heroGold.copy(alpha = 0.35f)),
                                modifier = Modifier.padding(end = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.Lock,
                                        contentDescription = "Vault Lock active",
                                        tint = palette.heroGold,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = "LOCKED",
                                        fontFamily = InterFamily,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 0.8.sp,
                                        color = palette.heroGold
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTogglePrivacy()
                            },
                            modifier = Modifier.testTag("hero_privacy_toggle")
                        ) {
                            Icon(
                                imageVector = if (isPrivacyMasked) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = if (isPrivacyMasked) "Show balances" else "Hide balances",
                                tint = palette.heroMuted,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                // Monumental Balance + Embedded Sparkline
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1.25f)) {
                        Text(
                            text = "TOTAL NET BALANCE",
                            fontFamily = InterFamily,
                            fontSize = 9.5.sp,
                            letterSpacing = 1.4.sp,
                            color = palette.heroMuted
                        )
                        Spacer(Modifier.height(4.dp))
                        val balanceStr = displayAmount(totalBalanceCents, currency)
                        val fontSize = when {
                            balanceStr.length > 14 -> 31.sp
                            balanceStr.length > 11 -> 36.sp
                            else -> 42.sp
                        }
                        Text(
                            text = balanceStr,
                            fontFamily = InstrumentSerifFamily,
                            fontSize = fontSize,
                            lineHeight = (fontSize.value + 2).sp,
                            color = palette.heroOnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum")
                        )
                        Spacer(Modifier.height(6.dp))
                        val deltaColor = when {
                            monthNetCents > 0L -> Color(0xFF7EC9A2)
                            monthNetCents < 0L -> Color(0xFFE88675)
                            else -> palette.heroMuted
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (monthNetCents != 0L) {
                                Icon(
                                    imageVector = if (monthNetCents > 0L) {
                                        Icons.AutoMirrored.Outlined.TrendingUp
                                    } else {
                                        Icons.AutoMirrored.Outlined.TrendingDown
                                    },
                                    contentDescription = null,
                                    tint = deltaColor,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Text(
                                text = "${displayAmount(monthNetCents, currency, signed = true, includeDecimalsWhenWhole = false)} in ${LedgerDate.formatMonthShort(monthKey)}",
                                fontFamily = InterFamily,
                                fontSize = 11.5.sp,
                                color = deltaColor
                            )
                        }
                    }

                    if (netWorthTrend.size >= 2) {
                        MiniSparkline(
                            values = netWorthTrend.map { it.netWorthCents.toFloat() },
                            lineColor = sparkColor,
                            modifier = Modifier
                                .weight(0.75f)
                                .height(54.dp)
                                .padding(start = 10.dp, bottom = 6.dp)
                        )
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = palette.heroLine)

                // Twin Hairline Cockpit Strip: Safe-to-Spend & Cash Runway
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeroMetricPill(
                        label = "SAFE TODAY",
                        value = if (safeToSpend.isAvailable) {
                            displayAmount(safeToSpend.dailyAllowanceCents, currency, includeDecimalsWhenWhole = false)
                        } else "—",
                        sublabel = if (safeToSpend.isAvailable) "${safeToSpend.daysRemaining}d left" else "Set budget",
                        valueColor = if (safeToSpend.isAvailable && safeToSpend.dailyAllowanceCents < 0L) {
                            Color(0xFFE88675)
                        } else {
                            palette.heroOnSurface
                        },
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(34.dp)
                            .background(palette.heroLine)
                    )
                    HeroMetricPill(
                        label = "CASH RUNWAY",
                        value = when {
                            cashRunway.runwayDays == null -> if (cashRunway.liquidCashCents > 0L) "999d+" else "—"
                            else -> "${cashRunway.runwayDays} days"
                        },
                        sublabel = if (cashRunway.avgDailyBurnCents > 0L) {
                            "${displayAmount(cashRunway.avgDailyBurnCents, currency, includeDecimalsWhenWhole = false)}/day burn"
                        } else "No recent burn",
                        valueColor = when {
                            cashRunway.runwayDays != null && cashRunway.runwayDays < 30 -> Color(0xFFE88675)
                            cashRunway.runwayDays != null && cashRunway.runwayDays >= 90 -> Color(0xFF7EC9A2)
                            else -> palette.heroGold
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroMetricPill(
    label: String,
    value: String,
    sublabel: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            fontFamily = InterFamily,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.2.sp,
            color = palette.heroMuted
        )
        Text(
            text = value,
            fontFamily = InstrumentSerifFamily,
            fontSize = 23.sp,
            lineHeight = 25.sp,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum")
        )
        Text(
            text = sublabel,
            fontFamily = InterFamily,
            fontSize = 10.5.sp,
            color = palette.heroMuted.copy(alpha = 0.85f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MiniSparkline(
    values: List<Float>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val masked = LocalPrivacyMask.current
    Canvas(modifier = modifier) {
        if (values.size < 2) return@Canvas
        val minVal = values.minOrNull() ?: 0f
        val maxVal = values.maxOrNull() ?: 1f
        val span = (maxVal - minVal).takeIf { it > 0f } ?: 1f

        val path = Path()
        val fill = Path()
        val points = values.mapIndexed { idx, v ->
            val x = (idx.toFloat() / (values.size - 1).toFloat()) * size.width
            val norm = if (masked) 0.5f else (v - minVal) / span
            val y = size.height - (norm * size.height * 0.78f + size.height * 0.11f)
            Offset(x, y)
        }
        points.forEachIndexed { idx, pt ->
            if (idx == 0) {
                path.moveTo(pt.x, pt.y)
                fill.moveTo(pt.x, size.height)
                fill.lineTo(pt.x, pt.y)
            } else {
                val prev = points[idx - 1]
                val cx = (prev.x + pt.x) / 2f
                path.cubicTo(cx, prev.y, cx, pt.y, pt.x, pt.y)
                fill.cubicTo(cx, prev.y, cx, pt.y, pt.x, pt.y)
            }
        }
        fill.lineTo(points.last().x, size.height)
        fill.close()

        drawPath(
            path = fill,
            brush = Brush.verticalGradient(listOf(lineColor.copy(alpha = 0.30f), Color.Transparent))
        )
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawCircle(color = lineColor, radius = 3.dp.toPx(), center = points.last())
    }
}

/**
 * One-Tap Quick Add Action Bar & Recent Merchants Strip.
 */
@Composable
fun QuickAddMerchantBar(
    recentMerchants: List<RecentMerchantChip>,
    currency: CurrencyOption,
    onQuickExpense: () -> Unit,
    onQuickIncome: () -> Unit,
    onOpenPaycheckSplitter: () -> Unit,
    onOpenTransfer: () -> Unit,
    onTapMerchant: (RecentMerchantChip) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    val haptics = LocalHapticFeedback.current

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickActionButton(
                label = "Expense",
                icon = Icons.Outlined.NorthEast,
                tint = palette.accent,
                bg = palette.accentSoft,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onQuickExpense()
                },
                modifier = Modifier.weight(1f).testTag("quick_add_expense")
            )
            QuickActionButton(
                label = "Income",
                icon = Icons.Outlined.SouthWest,
                tint = palette.sage,
                bg = palette.sageSoft,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onQuickIncome()
                },
                modifier = Modifier.weight(1f).testTag("quick_add_income")
            )
            QuickActionButton(
                label = "Split Pay",
                icon = Icons.AutoMirrored.Outlined.CallSplit,
                tint = palette.amber,
                bg = palette.amberSoft,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenPaycheckSplitter()
                },
                modifier = Modifier.weight(1f).testTag("quick_add_split_pay")
            )
            QuickActionButton(
                label = "Transfer",
                icon = Icons.Outlined.SwapHoriz,
                tint = palette.ink2,
                bg = palette.paper3,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenTransfer()
                },
                modifier = Modifier.weight(1f).testTag("quick_add_transfer")
            )
        }

        if (recentMerchants.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "REPEAT",
                    fontFamily = InterFamily,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                    color = palette.ink4,
                    modifier = Modifier.padding(end = 2.dp)
                )
                recentMerchants.forEach { chip ->
                    val cat = LedgerCategory.byId(chip.categoryId)
                    val chipInteraction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .pressScale(chipInteraction, 0.95f)
                            .glassSurface(
                                shape = RoundedCornerShape(999.dp),
                                fillColor = palette.glassFill,
                                borderWidth = 1.dp
                            )
                            .clickable(
                                interactionSource = chipInteraction,
                                indication = null
                            ) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTapMerchant(chip)
                            }
                            .testTag("recent_merchant_${chip.merchant.lowercase().take(12).replace(' ', '_')}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = cat.icon,
                                contentDescription = null,
                                tint = if (chip.type == TransactionType.INCOME) palette.sage else palette.amber,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = chip.merchant,
                                fontFamily = InterFamily,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = displayAmount(chip.lastAmountCents, currency, includeDecimalsWhenWhole = false),
                                fontFamily = InterFamily,
                                fontSize = 11.sp,
                                color = palette.ink3
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    label: String,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .pressScale(interactionSource, 0.94f)
            .glassSurface(
                shape = RoundedCornerShape(14.dp),
                fillColor = palette.glassFill,
                borderWidth = 1.dp,
                shadowElevation = if (palette.isDark) 4.dp else 2.dp
            )
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = tint),
                onClick = onClick
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(bg.copy(alpha = if (palette.isDark) 0.72f else 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            }
            Text(
                text = label,
                fontFamily = InterFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = palette.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private enum class SwissChartTab(val label: String) {
    CASHFLOW("Cashflow"),
    NET_WORTH("Net Worth"),
    MIX("Mix")
}

/**
 * Interactive touch-scrubbing chart panel toggling Cashflow, Net Worth spline, and Category Mix.
 */
@Composable
fun InteractiveTrendChartCard(
    trendPoints: List<MonthlyTrendPoint>,
    netWorthTrend: List<NetWorthTrendPoint>,
    slices: List<CategorySlice>,
    totalExpenseCents: Long,
    currency: CurrencyOption,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    val haptics = LocalHapticFeedback.current
    var activeTab by remember { mutableStateOf(SwissChartTab.CASHFLOW) }

    LedgerPanel(
        backgroundColor = palette.paper2,
        headerTitle = "Pulse & Trajectory",
        headerIndex = "01",
        headerTrailing = {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.paper3)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                SwissChartTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (selected) palette.paper2 else Color.Transparent)
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                activeTab = tab
                            }
                            .padding(horizontal = 9.dp, vertical = 6.dp)
                            .testTag("chart_tab_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            fontFamily = InterFamily,
                            fontSize = 10.5.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (selected) palette.ink else palette.ink3
                        )
                    }
                }
            }
        },
        modifier = modifier
    ) {
        AnimatedContent(
            targetState = activeTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "swiss_chart_switch"
        ) { tab ->
            when (tab) {
                SwissChartTab.CASHFLOW -> ScrubbableCashflowChart(trendPoints, currency)
                SwissChartTab.NET_WORTH -> ScrubbableNetWorthSpline(netWorthTrend, currency)
                SwissChartTab.MIX -> SpendingDonutChart(slices, totalExpenseCents, currency)
            }
        }
    }
}

@Composable
private fun ScrubbableCashflowChart(
    points: List<MonthlyTrendPoint>,
    currency: CurrencyOption
) {
    val palette = LedgerTheme.palette
    val haptics = LocalHapticFeedback.current
    val masked = LocalPrivacyMask.current
    var selectedIdx by remember(points) { mutableIntStateOf((points.lastIndex).coerceAtLeast(0)) }

    if (points.isEmpty() || points.all { it.incomeCents == 0L && it.expenseCents == 0L }) {
        Text(
            text = "Log income or expenses across months to unlock your interactive cashflow curve.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.ink4,
            fontStyle = FontStyle.Italic,
            modifier = Modifier.padding(vertical = 24.dp)
        )
        return
    }

    val active = points.getOrNull(selectedIdx) ?: points.last()
    val maxVal = points.maxOf { maxOf(it.incomeCents, it.expenseCents) }.coerceAtLeast(1L).toFloat()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Floating Swiss Tooltip Header
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = palette.paper3,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = active.label.uppercase(),
                    fontFamily = InterFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                    color = palette.ink2
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "+${displayAmount(active.incomeCents, currency, includeDecimalsWhenWhole = false)}",
                        fontFamily = InterFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.sage
                    )
                    Text(
                        text = "-${displayAmount(active.expenseCents, currency, includeDecimalsWhenWhole = false)}",
                        fontFamily = InterFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.accent
                    )
                }
            }
        }

        val reveal by animateFloatAsState(
            targetValue = 1f,
            animationSpec = spring(stiffness = Spring.StiffnessLow),
            label = "cashflow_reveal"
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(156.dp)
                .pointerInput(points.size) {
                    detectTapGestures { offset ->
                        val step = size.width.toFloat() / points.size.coerceAtLeast(1)
                        val idx = (offset.x / step).toInt().coerceIn(0, points.lastIndex)
                        if (idx != selectedIdx) {
                            selectedIdx = idx
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    }
                }
                .pointerInput(points.size) {
                    detectHorizontalDragGestures { change, _ ->
                        val step = size.width.toFloat() / points.size.coerceAtLeast(1)
                        val idx = (change.position.x / step).toInt().coerceIn(0, points.lastIndex)
                        if (idx != selectedIdx) {
                            selectedIdx = idx
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val h = size.height
                val w = size.width
                val slotW = w / points.size
                val barW = (slotW * 0.24f).coerceAtMost(14.dp.toPx())
                val gap = 4.dp.toPx()

                // Hairline gridlines
                for (i in 0..2) {
                    val y = h * (0.15f + i * 0.35f)
                    drawLine(
                        color = palette.line,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Active vertical band highlight
                val selX = selectedIdx * slotW
                drawRect(
                    color = palette.amberSoft.copy(alpha = 0.55f),
                    topLeft = Offset(selX + slotW * 0.08f, 0f),
                    size = androidx.compose.ui.geometry.Size(slotW * 0.84f, h)
                )

                points.forEachIndexed { idx, p ->
                    val centerX = idx * slotW + slotW / 2f
                    val inNorm = if (masked) 0.4f else (p.incomeCents.toFloat() / maxVal) * reveal
                    val outNorm = if (masked) 0.28f else (p.expenseCents.toFloat() / maxVal) * reveal
                    val inH = (inNorm * h * 0.82f).coerceAtLeast(if (p.incomeCents > 0L) 4.dp.toPx() else 0f)
                    val outH = (outNorm * h * 0.82f).coerceAtLeast(if (p.expenseCents > 0L) 4.dp.toPx() else 0f)

                    val alpha = if (idx == selectedIdx) 1f else 0.5f
                    if (inH > 0f) {
                        drawRoundRect(
                            color = palette.sage.copy(alpha = alpha),
                            topLeft = Offset(centerX - barW - gap / 2f, h - inH),
                            size = androidx.compose.ui.geometry.Size(barW, inH),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        )
                    }
                    if (outH > 0f) {
                        drawRoundRect(
                            color = palette.accent.copy(alpha = alpha),
                            topLeft = Offset(centerX + gap / 2f, h - outH),
                            size = androidx.compose.ui.geometry.Size(barW, outH),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        )
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEachIndexed { idx, p ->
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        text = p.label,
                        fontFamily = InterFamily,
                        fontSize = 10.sp,
                        fontWeight = if (idx == selectedIdx) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (idx == selectedIdx) palette.ink else palette.ink4
                    )
                }
            }
        }
    }
}

@Composable
private fun ScrubbableNetWorthSpline(
    points: List<NetWorthTrendPoint>,
    currency: CurrencyOption
) {
    val palette = LedgerTheme.palette
    val haptics = LocalHapticFeedback.current
    val masked = LocalPrivacyMask.current
    var selectedIdx by remember(points) { mutableIntStateOf((points.lastIndex).coerceAtLeast(0)) }

    if (points.size < 2) {
        Text(
            text = "Net worth history grows automatically as you record transactions.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.ink4,
            fontStyle = FontStyle.Italic,
            modifier = Modifier.padding(vertical = 24.dp)
        )
        return
    }

    val active = points.getOrNull(selectedIdx) ?: points.last()
    val first = points.first().netWorthCents
    val change = active.netWorthCents - first
    val minVal = points.minOf { it.netWorthCents }.toFloat()
    val maxVal = points.maxOf { it.netWorthCents }.toFloat()
    val span = (maxVal - minVal).takeIf { it > 0f } ?: 1f

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = palette.paper3,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = active.label.uppercase(),
                        fontFamily = InterFamily,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.1.sp,
                        color = palette.ink3
                    )
                    Text(
                        text = displayAmount(active.netWorthCents, currency, includeDecimalsWhenWhole = false),
                        fontFamily = InstrumentSerifFamily,
                        fontSize = 21.sp,
                        color = palette.ink,
                        style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum")
                    )
                }
                EditorialTag(
                    text = "${displayAmount(change, currency, signed = true, includeDecimalsWhenWhole = false)} vs ${points.first().label}",
                    containerColor = if (change >= 0L) palette.sageSoft else palette.accentSoft,
                    contentColor = if (change >= 0L) palette.sage else palette.accent
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .pointerInput(points.size) {
                    detectTapGestures { offset ->
                        val ratio = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        val idx = (ratio * points.lastIndex).roundToInt().coerceIn(0, points.lastIndex)
                        if (idx != selectedIdx) {
                            selectedIdx = idx
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    }
                }
                .pointerInput(points.size) {
                    detectHorizontalDragGestures { change, _ ->
                        val ratio = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                        val idx = (ratio * points.lastIndex).roundToInt().coerceIn(0, points.lastIndex)
                        if (idx != selectedIdx) {
                            selectedIdx = idx
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val pts = points.mapIndexed { idx, p ->
                    val x = (idx.toFloat() / points.lastIndex.coerceAtLeast(1)) * size.width
                    val norm = if (masked) 0.5f else (p.netWorthCents.toFloat() - minVal) / span
                    val y = size.height - (norm * size.height * 0.72f + size.height * 0.14f)
                    Offset(x, y)
                }

                // Dashed baseline grid
                for (i in 0..2) {
                    val y = size.height * (0.16f + i * 0.34f)
                    drawLine(
                        color = palette.line,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                    )
                }

                val path = Path()
                val fill = Path()
                pts.forEachIndexed { idx, pt ->
                    if (idx == 0) {
                        path.moveTo(pt.x, pt.y)
                        fill.moveTo(pt.x, size.height)
                        fill.lineTo(pt.x, pt.y)
                    } else {
                        val prev = pts[idx - 1]
                        val cx = (prev.x + pt.x) / 2f
                        path.cubicTo(cx, prev.y, cx, pt.y, pt.x, pt.y)
                        fill.cubicTo(cx, prev.y, cx, pt.y, pt.x, pt.y)
                    }
                }
                fill.lineTo(pts.last().x, size.height)
                fill.close()

                drawPath(
                    fill,
                    brush = Brush.verticalGradient(listOf(palette.amber.copy(alpha = 0.25f), Color.Transparent))
                )
                drawPath(
                    path,
                    color = palette.amber,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                val sel = pts[selectedIdx]
                drawLine(
                    color = palette.ink3.copy(alpha = 0.45f),
                    start = Offset(sel.x, 0f),
                    end = Offset(sel.x, size.height),
                    strokeWidth = 1.dp.toPx()
                )
                drawCircle(color = palette.amber.copy(alpha = 0.24f), radius = 10.dp.toPx(), center = sel)
                drawCircle(color = palette.amber, radius = 4.5.dp.toPx(), center = sel)
                drawCircle(color = palette.paper2, radius = 2.dp.toPx(), center = sel)
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            points.forEachIndexed { idx, p ->
                Text(
                    text = p.label,
                    fontFamily = InterFamily,
                    fontSize = 10.sp,
                    fontWeight = if (idx == selectedIdx) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (idx == selectedIdx) palette.ink else palette.ink4
                )
            }
        }
    }
}

/**
 * Bill Countdown & Cash Runway Cockpit Card.
 */
@Composable
fun CashRunwayCockpitCard(
    runway: CashRunwayState,
    currency: CurrencyOption,
    onOpenSchedule: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    LedgerPanel(
        backgroundColor = palette.paper2,
        headerTitle = "Runway & Bills",
        headerIndex = "02",
        headerTrailing = {
            Surface(
                onClick = onOpenSchedule,
                shape = RoundedCornerShape(999.dp),
                color = palette.paper3
            ) {
                Text(
                    text = "Schedule →",
                    fontFamily = InterFamily,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.ink2,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        },
        modifier = modifier
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "LIQUID CASH",
                        fontFamily = InterFamily,
                        fontSize = 9.5.sp,
                        letterSpacing = 1.2.sp,
                        color = palette.ink4
                    )
                    Text(
                        text = displayAmount(runway.liquidCashCents, currency, includeDecimalsWhenWhole = false),
                        fontFamily = InstrumentSerifFamily,
                        fontSize = 24.sp,
                        color = palette.ink,
                        style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum")
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "DUE NEXT 14 DAYS",
                        fontFamily = InterFamily,
                        fontSize = 9.5.sp,
                        letterSpacing = 1.2.sp,
                        color = palette.ink4
                    )
                    Text(
                        text = displayAmount(runway.upcomingBills14dCents, currency, includeDecimalsWhenWhole = false),
                        fontFamily = InstrumentSerifFamily,
                        fontSize = 24.sp,
                        color = if (runway.upcomingBills14dCents > 0L) palette.plum else palette.ink3,
                        style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum")
                    )
                }
            }

            // Bill Pressure Bar
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(palette.paper3)
                ) {
                    val fillFrac = runway.billPressureFraction.coerceIn(0f, 1f)
                    val barColor = when {
                        fillFrac >= 0.7f -> palette.accent
                        fillFrac >= 0.35f -> palette.amber
                        else -> palette.sage
                    }
                    if (fillFrac > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fillFrac)
                                .height(7.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(barColor)
                        )
                    }
                }
                Text(
                    text = when {
                        runway.upcomingBills14dCents == 0L -> "Clear horizon — no recurring bills due in the next 14 days."
                        else -> "Upcoming bills equal ${(runway.billPressureFraction * 100f).roundToInt().coerceAtMost(999)}% of your liquid cash."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.ink3
                )
            }

            if (runway.upcomingBills.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    runway.upcomingBills.forEach { bill ->
                        val urgent = bill.daysUntilDue <= 2
                        Surface(
                            onClick = onOpenSchedule,
                            shape = RoundedCornerShape(8.dp),
                            color = if (urgent) palette.accentSoft else palette.plumSoft,
                            border = BorderStroke(
                                1.dp,
                                if (urgent) palette.accent.copy(alpha = 0.25f) else palette.plum.copy(alpha = 0.25f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.CalendarToday,
                                    contentDescription = null,
                                    tint = if (urgent) palette.accent else palette.plum,
                                    modifier = Modifier.size(13.dp)
                                )
                                Column {
                                    Text(
                                        text = "${bill.item.title} · ${displayAmount(bill.item.amountCents, currency, includeDecimalsWhenWhole = false)}",
                                        fontFamily = InterFamily,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = palette.ink,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = bill.dueLabel,
                                        fontFamily = InterFamily,
                                        fontSize = 10.sp,
                                        color = if (urgent) palette.accent else palette.plum
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Teaser banner launching the 5-chapter Monthly Money Story Deck.
 */
@Composable
fun MonthlyStoryBannerCard(
    monthLabel: String,
    verdict: String,
    hasData: Boolean,
    onOpenStory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interactionSource, 0.975f)
            .glassSurface(
                shape = RoundedCornerShape(16.dp),
                fillColor = palette.amberSoft.copy(alpha = if (palette.isDark) 0.72f else 0.80f),
                sheenTop = palette.glassSheenTop,
                borderHighlight = palette.amber.copy(alpha = 0.45f),
                borderEdge = palette.glassBorderEdge,
                borderWidth = 1.dp,
                shadowElevation = if (palette.isDark) 6.dp else 2.dp
            )
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = palette.amber),
                onClick = onOpenStory
            )
            .testTag("monthly_story_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(palette.amber.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = palette.amber, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "YOUR ${monthLabel.uppercase()} STORY",
                    fontFamily = InterFamily,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.3.sp,
                    color = palette.amber
                )
                Text(
                    text = if (hasData) verdict else "5-chapter recap unlocks with entries",
                    fontFamily = InstrumentSerifFamily,
                    fontSize = 20.sp,
                    color = palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            EditorialTag("Open", palette.glassFillStrong, palette.amber)
        }
    }
}
