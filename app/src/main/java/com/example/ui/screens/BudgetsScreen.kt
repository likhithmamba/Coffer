package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.PieChartOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BudgetEntity
import com.example.data.CurrencyOption
import com.example.data.MoneyFormat
import com.example.ui.components.CategoryGlyphCircle
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialEyebrow
import com.example.ui.components.EditorialTag
import com.example.ui.components.LedgerPanel
import com.example.ui.components.LedgerPrimaryButton
import com.example.ui.components.MonthSwitcher
import com.example.ui.state.BudgetProgress
import com.example.ui.state.BudgetStatus
import com.example.ui.state.LedgerUiState
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme
import kotlin.math.abs

@Composable
fun BudgetsScreen(
    uiState: LedgerUiState,
    onShiftMonth: (Int) -> Unit,
    onAddBudget: () -> Unit,
    onEditBudget: (BudgetEntity) -> Unit,
    onDeleteBudget: (BudgetEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    val currency = uiState.preferences.currency
    val budgets = uiState.budgetProgress
    val totalLimit = budgets.sumOf { it.budget.limitCents }
    val totalSpent = budgets.sumOf { it.spentCents }
    val overallRatio = if (totalLimit > 0L) (totalSpent.toFloat() / totalLimit.toFloat()) else 0f

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 132.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                EditorialEyebrow("Monthly Envelopes")
                MonthSwitcher(
                    monthKey = uiState.selectedMonthKey,
                    onPrevious = { onShiftMonth(-1) },
                    onNext = { onShiftMonth(1) }
                )
            }
        }

        if (budgets.isNotEmpty()) {
            item {
                LedgerPanel(contentPadding = PaddingValues(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "TOTAL ALLOCATED",
                                fontFamily = InterFamily,
                                fontSize = 10.sp,
                                letterSpacing = 1.3.sp,
                                color = palette.ink3
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = MoneyFormat.formatCents(totalSpent, currency),
                                style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"),
                                color = palette.ink
                            )
                            Text(
                                text = "of ${MoneyFormat.formatCents(totalLimit, currency)} planned",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.ink4
                            )
                        }
                        LedgerPrimaryButton(
                            text = "Add Budget",
                            onClick = onAddBudget,
                            icon = Icons.Outlined.Add,
                            modifier = Modifier.testTag("budgets_add_button")
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    val barColor = when {
                        overallRatio > 1f -> palette.accent
                        overallRatio >= 0.75f -> palette.amber
                        else -> palette.sage
                    }
                    BudgetMeterBar(ratio = overallRatio, fillColor = barColor, heightDp = 7)
                }
            }

            items(items = budgets, key = { it.budget.id }) { item ->
                BudgetProgressCard(
                    item = item,
                    currency = currency,
                    onEdit = { onEditBudget(item.budget) },
                    onDelete = { onDeleteBudget(item.budget) }
                )
            }
        } else {
            item {
                EditorialEmptyState(
                    icon = Icons.Outlined.PieChartOutline,
                    title = stringResource(R.string.empty_budgets_title),
                    body = stringResource(R.string.empty_budgets_body),
                    actionLabel = "Add Budget",
                    onAction = onAddBudget,
                    actionTestTag = "budgets_empty_add_button"
                )
            }
        }
    }
}

@Composable
private fun BudgetProgressCard(
    item: BudgetProgress,
    currency: CurrencyOption,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LedgerTheme.palette
    val statusColor = when (item.status) {
        BudgetStatus.OK -> palette.sage
        BudgetStatus.WARN -> palette.amber
        BudgetStatus.OVER -> palette.accent
    }
    val statusSoft = when (item.status) {
        BudgetStatus.OK -> palette.sageSoft
        BudgetStatus.WARN -> palette.amberSoft
        BudgetStatus.OVER -> palette.accentSoft
    }
    val remaining = item.budget.limitCents - item.spentCents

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
                    icon = item.category.icon,
                    containerColor = palette.toneSoftColor(item.category.tone),
                    iconTint = palette.toneColor(item.category.tone),
                    sizeDp = 38
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.category.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.ink
                    )
                    Text(
                        text = if (remaining >= 0L) {
                            "${MoneyFormat.formatCents(remaining, currency)} remaining"
                        } else {
                            "${MoneyFormat.formatCents(abs(remaining), currency)} over limit"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (remaining >= 0L) palette.ink4 else palette.accent
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = MoneyFormat.formatCents(item.spentCents, currency),
                        fontFamily = InstrumentSerifFamily,
                        fontSize = 20.sp,
                        color = palette.ink,
                        style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum")
                    )
                    Text(
                        text = "of ${MoneyFormat.formatCents(item.budget.limitCents, currency, includeDecimalsWhenWhole = false)}",
                        fontFamily = InterFamily,
                        fontSize = 11.sp,
                        color = palette.ink4
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            BudgetMeterBar(ratio = item.ratio, fillColor = statusColor, heightDp = 6)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                EditorialTag(
                    text = "${item.status.label} · ${(item.ratio * 100f).toInt()}%",
                    containerColor = statusSoft,
                    contentColor = statusColor
                )
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.testTag("budget_edit_${item.budget.id}")) {
                        Icon(
                            Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.cd_edit),
                            tint = palette.ink3,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.testTag("budget_delete_${item.budget.id}")) {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete),
                            tint = palette.accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BudgetMeterBar(
    ratio: Float,
    fillColor: androidx.compose.ui.graphics.Color,
    heightDp: Int = 6,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    val animated by animateFloatAsState(
        targetValue = ratio.coerceIn(0f, 1f),
        animationSpec = spring(),
        label = "meter_fill"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(palette.paper2)
    ) {
        if (animated > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated)
                    .height(heightDp.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(fillColor)
            )
        }
    }
}
