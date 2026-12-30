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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PauseCircleOutline
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.data.MoneyFormat
import com.example.data.RecurringItemEntity
import com.example.data.TransactionType
import com.example.ui.components.CategoryGlyphCircle
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialEyebrow
import com.example.ui.components.EditorialTag
import com.example.ui.components.LedgerPanel
import com.example.ui.components.LedgerPrimaryButton
import com.example.ui.state.LedgerUiState
import com.example.ui.state.SubscriptionRadarEntry
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme
import kotlin.math.roundToInt

private enum class ScheduleSubTab(val label: String) {
    ALL("All Schedule"),
    RADAR("Subscription Radar")
}

@Composable
fun ScheduleScreen(
    uiState: LedgerUiState,
    onAddRecurring: () -> Unit,
    onEditRecurring: (RecurringItemEntity) -> Unit,
    onToggleActive: (RecurringItemEntity) -> Unit,
    onLogNow: (RecurringItemEntity) -> Unit,
    onDeleteRecurring: (RecurringItemEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    val haptics = LocalHapticFeedback.current
    val currency = uiState.preferences.currency
    val items = uiState.recurringItems
    val radar = uiState.subscriptionRadar
    val today = LedgerDate.todayEpochDay()
    var subTab by remember { mutableStateOf(ScheduleSubTab.ALL) }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(palette.paper2)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ScheduleSubTab.entries.forEach { tab ->
                val selected = tab == subTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) palette.paper else Color.Transparent)
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            subTab = tab
                        }
                        .padding(vertical = 11.dp)
                        .testTag("schedule_tab_${tab.name.lowercase()}"),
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

        AnimatedContent(
            targetState = subTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "schedule_subtab_switch",
            modifier = Modifier.weight(1f)
        ) { tab ->
            when (tab) {
                ScheduleSubTab.ALL -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 132.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                EditorialEyebrow("Recurring Schedule · ${items.size}")
                                if (items.isNotEmpty()) {
                                    LedgerPrimaryButton(
                                        text = "Add Item",
                                        onClick = onAddRecurring,
                                        icon = Icons.Outlined.Add,
                                        modifier = Modifier.testTag("schedule_add_button")
                                    )
                                }
                            }
                        }

                        if (items.isEmpty()) {
                            item {
                                EditorialEmptyState(
                                    icon = Icons.Outlined.Repeat,
                                    title = stringResource(R.string.empty_schedule_title),
                                    body = stringResource(R.string.empty_schedule_body),
                                    actionLabel = "Add Recurring Item",
                                    onAction = onAddRecurring,
                                    actionTestTag = "schedule_empty_add_button"
                                )
                            }
                        } else {
                            item {
                                LedgerPanel(contentPadding = PaddingValues(18.dp)) {
                                    Text(
                                        text = "PROJECTED MONTHLY CADENCE",
                                        fontFamily = InterFamily,
                                        fontSize = 10.sp,
                                        letterSpacing = 1.3.sp,
                                        color = palette.ink3
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Recurring Income", style = MaterialTheme.typography.bodySmall, color = palette.ink4)
                                            Text(
                                                text = MoneyFormat.formatCents(uiState.summary.projectedMonthlyRecurringIncomeCents, currency),
                                                fontFamily = InstrumentSerifFamily,
                                                fontSize = 24.sp,
                                                color = palette.sage
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Recurring Bills", style = MaterialTheme.typography.bodySmall, color = palette.ink4)
                                            Text(
                                                text = MoneyFormat.formatCents(uiState.summary.projectedMonthlyRecurringExpenseCents, currency),
                                                fontFamily = InstrumentSerifFamily,
                                                fontSize = 24.sp,
                                                color = palette.accent
                                            )
                                        }
                                    }
                                }
                            }

                            items(items = items, key = { it.id }) { item ->
                                RecurringItemCard(
                                    item = item,
                                    currency = currency,
                                    todayEpochDay = today,
                                    onLogNow = { onLogNow(item) },
                                    onToggleActive = { onToggleActive(item) },
                                    onEdit = { onEditRecurring(item) },
                                    onDelete = { onDeleteRecurring(item) }
                                )
                            }
                        }
                    }
                }

                ScheduleSubTab.RADAR -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 132.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (radar.entries.isEmpty()) {
                            item {
                                EditorialEmptyState(
                                    icon = Icons.Outlined.Radar,
                                    title = stringResource(R.string.empty_radar_title),
                                    body = stringResource(R.string.empty_radar_body),
                                    actionLabel = "Add Subscription / Bill",
                                    onAction = onAddRecurring,
                                    actionTestTag = "radar_empty_add_button"
                                )
                            }
                        } else {
                            item {
                                LedgerPanel(contentPadding = PaddingValues(18.dp)) {
                                    Text(
                                        text = "ANNUALIZED RECURRING DRAIN",
                                        fontFamily = InterFamily,
                                        fontSize = 10.sp,
                                        letterSpacing = 1.3.sp,
                                        color = palette.accent
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "${MoneyFormat.formatCents(radar.totalYearlyCents, currency)} / yr",
                                        style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"),
                                        color = palette.ink
                                    )
                                    Text(
                                        text = "Roughly ${MoneyFormat.formatCents(radar.totalMonthlyCents, currency)} per month across ${radar.entries.size} active bill(s)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.ink3
                                    )
                                }
                            }

                            items(items = radar.entries, key = { "radar_${it.item.id}" }) { entry ->
                                RadarBillRow(entry = entry, currency = currency)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RadarBillRow(
    entry: SubscriptionRadarEntry,
    currency: CurrencyOption
) {
    val palette = LedgerTheme.palette
    val category = LedgerCategory.byId(entry.item.categoryId)
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.paper,
        border = BorderStroke(1.dp, palette.line),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CategoryGlyphCircle(
                    icon = category.icon,
                    containerColor = palette.accentSoft,
                    iconTint = palette.accent,
                    sizeDp = 38
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${MoneyFormat.formatCents(entry.item.amountCents, currency)} · ${entry.item.frequency.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.ink4
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${MoneyFormat.formatCents(entry.yearlyCostCents, currency, includeDecimalsWhenWhole = false)}/yr",
                        fontFamily = InstrumentSerifFamily,
                        fontSize = 20.sp,
                        color = palette.accent
                    )
                    Text(
                        text = "${(entry.shareOfYearly * 100f).roundToInt()}% share",
                        fontFamily = InterFamily,
                        fontSize = 10.5.sp,
                        color = palette.ink4
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            BudgetMeterBar(ratio = entry.shareOfYearly, fillColor = palette.accent, heightDp = 5)
        }
    }
}

@Composable
private fun RecurringItemCard(
    item: RecurringItemEntity,
    currency: CurrencyOption,
    todayEpochDay: Long,
    onLogNow: () -> Unit,
    onToggleActive: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LedgerTheme.palette
    val category = LedgerCategory.byId(item.categoryId)
    val isIncome = item.type == TransactionType.INCOME
    val isDue = item.isActive && item.nextDueEpochDay <= todayEpochDay

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (item.isActive) palette.paper else palette.paper2,
        border = BorderStroke(1.dp, if (isDue) palette.accent else palette.line),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CategoryGlyphCircle(
                    icon = category.icon,
                    containerColor = if (isIncome) palette.sageSoft else palette.accentSoft,
                    iconTint = if (isIncome) palette.sage else palette.accent,
                    sizeDp = 40
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (item.isActive) palette.ink else palette.ink3,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        EditorialTag(item.frequency.label, palette.plumSoft, palette.plum)
                        if (isDue) {
                            EditorialTag("Due", palette.accentSoft, palette.accent)
                        } else if (!item.isActive) {
                            EditorialTag("Paused", palette.paper3, palette.ink3)
                        }
                    }
                }
                Text(
                    text = if (isIncome) "+${MoneyFormat.formatCents(item.amountCents, currency)}" else "-${MoneyFormat.formatCents(item.amountCents, currency)}",
                    fontFamily = InstrumentSerifFamily,
                    fontSize = 20.sp,
                    color = if (isIncome) palette.sage else palette.ink
                )
            }
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(thickness = 1.dp, color = palette.line)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Next: ${LedgerDate.formatDateShort(item.nextDueEpochDay)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDue) palette.accent else palette.ink4,
                    fontWeight = if (isDue) FontWeight.Medium else FontWeight.Normal
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (item.isActive) {
                        Surface(
                            onClick = onLogNow,
                            shape = RoundedCornerShape(6.dp),
                            color = palette.ink,
                            modifier = Modifier.testTag("recurring_log_${item.id}")
                        ) {
                            Text(
                                text = stringResource(R.string.action_log_now),
                                fontFamily = InterFamily,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.paper,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                    }
                    IconButton(onClick = onToggleActive) {
                        Icon(
                            imageVector = if (item.isActive) Icons.Outlined.PauseCircleOutline else Icons.Outlined.PlayCircleOutline,
                            contentDescription = if (item.isActive) "Pause item" else "Resume item",
                            tint = palette.ink3,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.cd_edit), tint = palette.ink3, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = stringResource(R.string.cd_delete), tint = palette.accent, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
