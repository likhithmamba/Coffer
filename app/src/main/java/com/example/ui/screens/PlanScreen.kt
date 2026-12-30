package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccountEntity
import com.example.data.BudgetEntity
import com.example.data.SavingsGoalEntity
import com.example.ui.state.LedgerUiState
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme

enum class PlanSubTab(val label: String) {
    BUDGETS("Budgets"),
    GOALS("Goals"),
    WALLETS("Wallets")
}

@Composable
fun PlanScreen(
    uiState: LedgerUiState,
    activeTab: PlanSubTab,
    onSelectTab: (PlanSubTab) -> Unit,
    onShiftMonth: (Int) -> Unit,
    onAddBudget: () -> Unit,
    onEditBudget: (BudgetEntity) -> Unit,
    onDeleteBudget: (BudgetEntity) -> Unit,
    onAddGoal: () -> Unit,
    onEditGoal: (SavingsGoalEntity) -> Unit,
    onContributeGoal: (SavingsGoalEntity) -> Unit,
    onDeleteGoal: (SavingsGoalEntity) -> Unit,
    onAddAccount: () -> Unit,
    onEditAccount: (AccountEntity) -> Unit,
    onDeleteAccount: (AccountEntity) -> Unit,
    onOpenTransfer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    val haptics = LocalHapticFeedback.current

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
            PlanSubTab.entries.forEach { tab ->
                val selected = tab == activeTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) palette.paper else Color.Transparent)
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectTab(tab)
                        }
                        .padding(vertical = 12.dp)
                        .testTag("plan_tab_${tab.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        fontFamily = InterFamily,
                        fontSize = 12.5.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) palette.ink else palette.ink3,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        AnimatedContent(
            targetState = activeTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "plan_subtab_switch",
            modifier = Modifier.weight(1f)
        ) { tab ->
            when (tab) {
                PlanSubTab.BUDGETS -> BudgetsScreen(
                    uiState = uiState,
                    onShiftMonth = onShiftMonth,
                    onAddBudget = onAddBudget,
                    onEditBudget = onEditBudget,
                    onDeleteBudget = onDeleteBudget
                )
                PlanSubTab.GOALS -> GoalsScreen(
                    uiState = uiState,
                    onAddGoal = onAddGoal,
                    onEditGoal = onEditGoal,
                    onContributeGoal = onContributeGoal,
                    onDeleteGoal = onDeleteGoal
                )
                PlanSubTab.WALLETS -> WalletsScreen(
                    uiState = uiState,
                    onAddAccount = onAddAccount,
                    onEditAccount = onEditAccount,
                    onDeleteAccount = onDeleteAccount,
                    onOpenTransfer = onOpenTransfer
                )
            }
        }
    }
}
