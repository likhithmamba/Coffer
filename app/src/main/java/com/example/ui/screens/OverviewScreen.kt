package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.SouthWest
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CurrencyOption
import com.example.data.LedgerCategory
import com.example.data.LedgerDate
import com.example.data.NetWorthItemEntity
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.ui.components.CashRunwayCockpitCard
import com.example.ui.components.CategoryGlyphCircle
import com.example.ui.components.EditorialEyebrow
import com.example.ui.components.EditorialTag
import com.example.ui.components.ForecastAndHabitsCard
import com.example.ui.components.HealthScoreRing
import com.example.ui.components.InteractiveTrendChartCard
import com.example.ui.components.LedgerPanel
import com.example.ui.components.MonthSwitcher
import com.example.ui.components.MonthlyStoryBannerCard
import com.example.ui.components.NetWorthCard
import com.example.ui.components.NoSpendHeatmapCard
import com.example.ui.components.ObsidianVaultHeroCard
import com.example.ui.components.QuickAddMerchantBar
import com.example.ui.components.StaggeredFadeSlideIn
import com.example.ui.components.displayAmount
import com.example.ui.components.glassSurface
import com.example.ui.state.LedgerDestination
import com.example.ui.state.LedgerUiState
import com.example.ui.state.RecentMerchantChip
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme

private enum class OverviewTab(val label: String) {
    SUMMARY("Summary"),
    INSIGHTS("Insights & Worth")
}

@Composable
fun OverviewScreen(
    uiState: LedgerUiState,
    onShiftMonth: (Int) -> Unit,
    onTogglePrivacy: () -> Unit,
    onOpenVaultSecurity: () -> Unit,
    onOpenMonthlyStory: () -> Unit,
    onQuickExpense: () -> Unit,
    onQuickIncome: () -> Unit,
    onOpenPaycheckSplitter: () -> Unit,
    onOpenTransfer: () -> Unit,
    onTapRecentMerchant: (RecentMerchantChip) -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onAddNetWorthItem: () -> Unit,
    onEditNetWorthItem: (NetWorthItemEntity) -> Unit,
    onDeleteNetWorthItem: (NetWorthItemEntity) -> Unit,
    onOpenGuide: () -> Unit,
    onDismissGuideCard: () -> Unit,
    onNavigate: (LedgerDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    val haptics = LocalHapticFeedback.current
    val summary = uiState.summary
    val currency = uiState.preferences.currency
    var activeTab by remember { mutableStateOf(OverviewTab.SUMMARY) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 680.dp
        val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = if (isWide) 28.dp else 16.dp,
                end = if (isWide) 28.dp else 16.dp,
                top = 8.dp,
                bottom = 132.dp + navBottom
            ),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EditorialEyebrow(stringResource(R.string.hero_eyebrow))
                    MonthSwitcher(
                        monthKey = uiState.selectedMonthKey,
                        onPrevious = { onShiftMonth(-1) },
                        onNext = { onShiftMonth(1) }
                    )
                }
            }

            if (!uiState.preferences.hasDismissedGuideCard) {
                item(key = "welcome_guide_card") {
                    WelcomeGuideCard(
                        onOpenGuide = onOpenGuide,
                        onDismiss = onDismissGuideCard
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassSurface(
                            shape = RoundedCornerShape(14.dp),
                            fillColor = palette.glassFill,
                            borderWidth = 1.dp
                        )
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    OverviewTab.entries.forEach { tab ->
                        val selected = tab == activeTab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) palette.dockActivePill else Color.Transparent
                                )
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    activeTab = tab
                                }
                                .padding(vertical = 12.dp)
                                .testTag("overview_tab_${tab.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.label,
                                fontFamily = InterFamily,
                                fontSize = 12.5.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected) palette.ink else palette.ink3
                            )
                        }
                    }
                }
            }

            item {
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "overview_tab_switch"
                ) { tab ->
                    Column(verticalArrangement = Arrangement.spacedBy(15.dp)) {
                        when (tab) {
                            OverviewTab.SUMMARY -> {
                                StaggeredFadeSlideIn(delayMillis = 0) {
                                    ObsidianVaultHeroCard(
                                        totalBalanceCents = summary.totalBalanceCents,
                                        monthNetCents = summary.monthNetCents,
                                        monthKey = uiState.selectedMonthKey,
                                        safeToSpend = uiState.safeToSpend,
                                        cashRunway = uiState.cashRunway,
                                        netWorthTrend = uiState.netWorthTrend,
                                        currency = currency,
                                        isPrivacyMasked = uiState.preferences.privacyMaskEnabled,
                                        isVaultLockedConfigured = uiState.preferences.isVaultLockEnabled,
                                        onTogglePrivacy = onTogglePrivacy,
                                        onOpenVaultSecurity = onOpenVaultSecurity
                                    )
                                }

                                StaggeredFadeSlideIn(delayMillis = 45) {
                                    QuickAddMerchantBar(
                                        recentMerchants = uiState.recentMerchants,
                                        currency = currency,
                                        onQuickExpense = onQuickExpense,
                                        onQuickIncome = onQuickIncome,
                                        onOpenPaycheckSplitter = onOpenPaycheckSplitter,
                                        onOpenTransfer = onOpenTransfer,
                                        onTapMerchant = onTapRecentMerchant
                                    )
                                }

                                StaggeredFadeSlideIn(delayMillis = 90) {
                                    MonthlyStoryBannerCard(
                                        monthLabel = uiState.monthlyStory.monthLabel,
                                        verdict = uiState.monthlyStory.headlineVerdict,
                                        hasData = uiState.monthlyStory.hasData,
                                        onOpenStory = onOpenMonthlyStory
                                    )
                                }

                                StaggeredFadeSlideIn(delayMillis = 135) {
                                    StatsStripCard(
                                        monthIncomeCents = summary.monthIncomeCents,
                                        monthExpenseCents = summary.monthExpenseCents,
                                        savingsRatePercent = summary.savingsRatePercent,
                                        totalSavedGoalsCents = summary.totalSavedGoalsCents,
                                        currency = currency,
                                        isWide = isWide
                                    )
                                }

                                StaggeredFadeSlideIn(delayMillis = 180) {
                                    InteractiveTrendChartCard(
                                        trendPoints = summary.trendPoints,
                                        netWorthTrend = uiState.netWorthTrend,
                                        slices = summary.categorySlices,
                                        totalExpenseCents = summary.monthExpenseCents,
                                        currency = currency
                                    )
                                }

                                if (isWide) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(15.dp)
                                    ) {
                                        CashRunwayCockpitCard(
                                            runway = uiState.cashRunway,
                                            currency = currency,
                                            onOpenSchedule = { onNavigate(LedgerDestination.SCHEDULE) },
                                            modifier = Modifier.weight(1.15f)
                                        )
                                        LedgerPanel(
                                            backgroundColor = palette.paper2,
                                            headerTitle = "Health Score",
                                            headerIndex = "03",
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            HealthScoreRing(summary.health)
                                        }
                                    }
                                } else {
                                    CashRunwayCockpitCard(
                                        runway = uiState.cashRunway,
                                        currency = currency,
                                        onOpenSchedule = { onNavigate(LedgerDestination.SCHEDULE) }
                                    )
                                    LedgerPanel(
                                        backgroundColor = palette.paper2,
                                        headerTitle = "Health Score",
                                        headerIndex = "03"
                                    ) {
                                        HealthScoreRing(summary.health)
                                    }
                                }

                                if (summary.recentTransactions.isNotEmpty()) {
                                    LedgerPanel(
                                        backgroundColor = palette.paper2,
                                        headerTitle = "Recent Entries",
                                        headerIndex = "04",
                                        headerTrailing = {
                                            TextButton(onClick = { onNavigate(LedgerDestination.LEDGER) }) {
                                                Text(
                                                    text = "View all",
                                                    fontFamily = InterFamily,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = palette.amber
                                                )
                                            }
                                        },
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        summary.recentTransactions.forEachIndexed { idx, tx ->
                                            CompactRecentRow(
                                                tx = tx,
                                                currency = currency,
                                                onClick = { onEditTransaction(tx) }
                                            )
                                            if (idx < summary.recentTransactions.lastIndex) {
                                                HorizontalDivider(thickness = 1.dp, color = palette.line)
                                            }
                                        }
                                    }
                                }
                            }

                            OverviewTab.INSIGHTS -> {
                                NetWorthCard(
                                    summary = uiState.netWorthSummary,
                                    items = uiState.netWorthItems,
                                    currency = currency,
                                    onAddItem = onAddNetWorthItem,
                                    onEditItem = onEditNetWorthItem,
                                    onDeleteItem = onDeleteNetWorthItem
                                )
                                CashRunwayCockpitCard(
                                    runway = uiState.cashRunway,
                                    currency = currency,
                                    onOpenSchedule = { onNavigate(LedgerDestination.SCHEDULE) }
                                )
                                NoSpendHeatmapCard(
                                    heatmap = uiState.heatmap,
                                    currency = currency
                                )
                                ForecastAndHabitsCard(
                                    forecast = uiState.forecast,
                                    currency = currency
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeGuideCard(
    onOpenGuide: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LedgerTheme.palette
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .glassSurface(
                shape = RoundedCornerShape(16.dp),
                fillColor = palette.glassFill,
                borderHighlight = palette.amber.copy(alpha = 0.45f),
                borderEdge = palette.glassBorderEdge,
                borderWidth = 1.dp,
                shadowElevation = if (palette.isDark) 4.dp else 2.dp
            )
            .testTag("overview_welcome_guide_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.MenuBook,
                contentDescription = null,
                tint = palette.amber,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "New to Coffer?",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.ink
                )
                Text(
                    text = "See how offline alerts, wallets, and backups work in one page.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.ink3
                )
            }
            TextButton(
                onClick = onOpenGuide,
                modifier = Modifier.testTag("overview_open_guide_button")
            ) {
                Text(
                    text = "Guide",
                    fontFamily = InterFamily,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.amber
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("overview_dismiss_guide_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Dismiss guide card",
                    tint = palette.ink4,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun StatsStripCard(
    monthIncomeCents: Long,
    monthExpenseCents: Long,
    savingsRatePercent: Int?,
    totalSavedGoalsCents: Long,
    currency: CurrencyOption,
    isWide: Boolean
) {
    val palette = LedgerTheme.palette
    val incomeText = displayAmount(monthIncomeCents, currency, includeDecimalsWhenWhole = false)
    val expenseText = displayAmount(monthExpenseCents, currency, includeDecimalsWhenWhole = false)
    val goalsText = displayAmount(totalSavedGoalsCents, currency, includeDecimalsWhenWhole = false)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .glassSurface(
                shape = RoundedCornerShape(16.dp),
                fillColor = palette.glassFill,
                borderWidth = 1.dp,
                shadowElevation = if (palette.isDark) 6.dp else 2.dp
            )
    ) {
        if (isWide) {
            Row(modifier = Modifier.fillMaxWidth()) {
                StatCell("Income", incomeText, Icons.Outlined.SouthWest, "Inflow", palette.sageSoft, palette.sage, Modifier.weight(1f))
                StatVerticalDivider()
                StatCell("Expenses", expenseText, Icons.Outlined.NorthEast, "Outflow", palette.accentSoft, palette.accent, Modifier.weight(1f))
                StatVerticalDivider()
                StatCell("Savings Rate", savingsRatePercent?.let { "$it%" } ?: "—", Icons.AutoMirrored.Outlined.TrendingUp, if ((savingsRatePercent ?: 0) >= 20) "Healthy" else "Margin", palette.paper3, palette.ink2, Modifier.weight(1f))
                StatVerticalDivider()
                StatCell("In Goals", goalsText, Icons.Outlined.Savings, "Saved", palette.amberSoft, palette.amber, Modifier.weight(1f))
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    StatCell("Income", incomeText, Icons.Outlined.SouthWest, "Inflow", palette.sageSoft, palette.sage, Modifier.weight(1f))
                    StatVerticalDivider(104)
                    StatCell("Expenses", expenseText, Icons.Outlined.NorthEast, "Outflow", palette.accentSoft, palette.accent, Modifier.weight(1f))
                }
                HorizontalDivider(thickness = 1.dp, color = palette.line)
                Row(modifier = Modifier.fillMaxWidth()) {
                    StatCell("Savings Rate", savingsRatePercent?.let { "$it%" } ?: "—", Icons.AutoMirrored.Outlined.TrendingUp, if ((savingsRatePercent ?: 0) >= 20) "Healthy" else "Margin", palette.paper3, palette.ink2, Modifier.weight(1f))
                    StatVerticalDivider(104)
                    StatCell("In Goals", goalsText, Icons.Outlined.Savings, "Saved", palette.amberSoft, palette.amber, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun StatVerticalDivider(heightDp: Int = 108) {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(heightDp.dp)
            .background(LedgerTheme.palette.line)
    )
}

@Composable
private fun StatCell(
    label: String,
    value: String,
    icon: ImageVector,
    tagText: String,
    tagBg: Color,
    tagFg: Color,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    Column(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label.uppercase(),
                fontFamily = InterFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.1.sp,
                color = palette.ink3,
                maxLines = 1
            )
            Icon(icon, contentDescription = null, tint = palette.ink4, modifier = Modifier.size(15.dp))
        }
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = 24.sp,
                fontFeatureSettings = "tnum"
            ),
            color = palette.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        EditorialTag(text = tagText, containerColor = tagBg, contentColor = tagFg)
    }
}

@Composable
private fun CompactRecentRow(
    tx: TransactionEntity,
    currency: CurrencyOption,
    onClick: () -> Unit
) {
    val palette = LedgerTheme.palette
    val category = LedgerCategory.byId(tx.categoryId)
    val isIncome = tx.type == TransactionType.INCOME
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CategoryGlyphCircle(
            icon = category.icon,
            containerColor = if (isIncome) palette.sageSoft else palette.accentSoft,
            iconTint = if (isIncome) palette.sage else palette.accent,
            sizeDp = 38
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = tx.description,
                style = MaterialTheme.typography.titleSmall,
                color = palette.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${category.label} · ${LedgerDate.formatDateCompact(tx.dateEpochDay)}",
                style = MaterialTheme.typography.bodySmall,
                color = palette.ink4,
                maxLines = 1
            )
        }
        Text(
            text = if (isIncome) {
                "+${displayAmount(tx.amountCents, currency)}"
            } else {
                "-${displayAmount(tx.amountCents, currency)}"
            },
            fontFamily = InstrumentSerifFamily,
            fontSize = 18.sp,
            color = if (isIncome) palette.sage else palette.ink,
            style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum")
        )
    }
}
