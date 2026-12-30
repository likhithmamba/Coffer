package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CurrencyOption
import com.example.data.LedgerDate
import com.example.data.MoneyFormat
import com.example.data.SavingsGoalEntity
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialEyebrow
import com.example.ui.components.EditorialTag
import com.example.ui.components.LedgerPanel
import com.example.ui.components.LedgerPrimaryButton
import com.example.ui.components.LedgerSecondaryButton
import com.example.ui.state.LedgerUiState
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme
import kotlin.math.roundToInt

@Composable
fun GoalsScreen(
    uiState: LedgerUiState,
    onAddGoal: () -> Unit,
    onEditGoal: (SavingsGoalEntity) -> Unit,
    onContributeGoal: (SavingsGoalEntity) -> Unit,
    onDeleteGoal: (SavingsGoalEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    val currency = uiState.preferences.currency
    val goals = uiState.goals
    val totalSaved = goals.sumOf { it.savedCents }
    val totalTarget = goals.sumOf { it.targetCents }
    val overallRatio = if (totalTarget > 0L) (totalSaved.toFloat() / totalTarget.toFloat()) else 0f

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 680.dp
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = if (isWide) 28.dp else 16.dp,
                end = if (isWide) 28.dp else 16.dp,
                top = 8.dp,
                bottom = 132.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EditorialEyebrow("Savings Goals · ${goals.size}")
                    if (goals.isNotEmpty()) {
                        LedgerPrimaryButton(
                            text = "New Goal",
                            onClick = onAddGoal,
                            icon = Icons.Outlined.Add,
                            modifier = Modifier.testTag("goals_add_button")
                        )
                    }
                }
            }

            if (goals.isEmpty()) {
                item {
                    EditorialEmptyState(
                        icon = Icons.Outlined.Flag,
                        title = stringResource(R.string.empty_goals_title),
                        body = stringResource(R.string.empty_goals_body),
                        actionLabel = "Create Goal",
                        onAction = onAddGoal,
                        actionTestTag = "goals_empty_add_button"
                    )
                }
            } else {
                item {
                    LedgerPanel(contentPadding = PaddingValues(18.dp)) {
                        Text(
                            text = "TOTAL SET ASIDE",
                            fontFamily = InterFamily,
                            fontSize = 10.sp,
                            letterSpacing = 1.3.sp,
                            color = palette.ink3
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = MoneyFormat.formatCents(totalSaved, currency),
                                style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"),
                                color = palette.ink
                            )
                            Text(
                                text = "${(overallRatio * 100f).roundToInt()}% of ${MoneyFormat.formatCents(totalTarget, currency, includeDecimalsWhenWhole = false)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.ink3
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        BudgetMeterBar(ratio = overallRatio, fillColor = palette.sage, heightDp = 7)
                    }
                }

                if (isWide) {
                    val rows = goals.chunked(2)
                    items(items = rows) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            pair.forEach { goal ->
                                GoalCard(
                                    goal = goal,
                                    currency = currency,
                                    onContribute = { onContributeGoal(goal) },
                                    onEdit = { onEditGoal(goal) },
                                    onDelete = { onDeleteGoal(goal) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    items(items = goals, key = { it.id }) { goal ->
                        GoalCard(
                            goal = goal,
                            currency = currency,
                            onContribute = { onContributeGoal(goal) },
                            onEdit = { onEditGoal(goal) },
                            onDelete = { onDeleteGoal(goal) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalCard(
    goal: SavingsGoalEntity,
    currency: CurrencyOption,
    onContribute: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    val accent = palette.toneColor(goal.accentTone)
    val accentSoft = palette.toneSoftColor(goal.accentTone)
    val ratio = if (goal.targetCents > 0L) (goal.savedCents.toFloat() / goal.targetCents.toFloat()) else 0f
    val reached = goal.savedCents >= goal.targetCents && goal.targetCents > 0L

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.paper,
        border = BorderStroke(1.dp, palette.line),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentSoft)
                        .border(1.dp, palette.line, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = goal.emoji, fontSize = 20.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = goal.name,
                        fontFamily = InstrumentSerifFamily,
                        fontSize = 22.sp,
                        lineHeight = 25.sp,
                        color = palette.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (goal.targetDateEpochDay != null) {
                        Text(
                            text = "Target · ${LedgerDate.formatDateShort(goal.targetDateEpochDay)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.ink4
                        )
                    } else if (reached) {
                        EditorialTag("Reached", palette.sageSoft, palette.sage)
                    }
                }
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.testTag("goal_edit_${goal.id}")) {
                        Icon(
                            Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.cd_edit),
                            tint = palette.ink3,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.testTag("goal_delete_${goal.id}")) {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete),
                            tint = palette.accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = MoneyFormat.formatCents(goal.savedCents, currency),
                    fontFamily = InstrumentSerifFamily,
                    fontSize = 26.sp,
                    color = palette.ink,
                    style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum")
                )
                Text(
                    text = "${(ratio * 100f).roundToInt()}% · goal ${MoneyFormat.formatCents(goal.targetCents, currency, includeDecimalsWhenWhole = false)}",
                    fontFamily = InterFamily,
                    fontSize = 11.5.sp,
                    color = palette.ink4
                )
            }
            Spacer(Modifier.height(10.dp))
            BudgetMeterBar(ratio = ratio, fillColor = if (reached) palette.sage else accent, heightDp = 6)
            Spacer(Modifier.height(14.dp))
            LedgerSecondaryButton(
                text = stringResource(R.string.action_contribute),
                onClick = onContribute,
                icon = Icons.Outlined.Savings,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("goal_contribute_${goal.id}")
            )
        }
    }
}
