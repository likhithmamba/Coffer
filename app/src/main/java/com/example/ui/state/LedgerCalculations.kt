package com.example.ui.state

import com.example.data.BudgetEntity
import com.example.data.EntrySource
import com.example.data.LedgerCategory
import com.example.data.LedgerDate
import com.example.data.RecurringItemEntity
import com.example.data.SavingsGoalEntity
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import kotlin.math.roundToInt

enum class TransactionFilter(val label: String) {
    ALL("All"),
    INCOME("Income"),
    EXPENSE("Expense")
}

enum class TransactionSourceFilter(val label: String) {
    ALL("Any source"),
    MANUAL("Manual"),
    ALERT("Alert"),
    AUTO("Auto"),
    TRANSFER("Transfer")
}

data class HealthScore(
    val score: Int?, // null when ledger has no entries yet
    val grade: String,
    val description: String,
    val savingsComponent: Int,
    val coverageComponent: Int,
    val budgetComponent: Int,
    val goalComponent: Int
)

data class CategorySlice(
    val categoryId: String,
    val label: String,
    val amountCents: Long,
    val percentage: Float
)

data class MonthlyTrendPoint(
    val monthKey: String,
    val label: String,
    val incomeCents: Long,
    val expenseCents: Long
)

data class BudgetProgress(
    val budget: BudgetEntity,
    val category: LedgerCategory,
    val spentCents: Long,
    val ratio: Float,
    val status: BudgetStatus
)

enum class BudgetStatus(val label: String) {
    OK("On track"),
    WARN("Approaching limit"),
    OVER("Over budget")
}

data class DateTransactionGroup(
    val epochDay: Long,
    val label: String,
    val dayNetCents: Long,
    val transactions: List<TransactionEntity>
)

data class DashboardSummary(
    val isCompletelyEmpty: Boolean,
    val totalBalanceCents: Long,
    val monthIncomeCents: Long,
    val monthExpenseCents: Long,
    val monthNetCents: Long,
    val savingsRatePercent: Int?,
    val monthTransactionCount: Int,
    val totalSavedGoalsCents: Long,
    val totalGoalTargetsCents: Long,
    val projectedMonthlyRecurringIncomeCents: Long,
    val projectedMonthlyRecurringExpenseCents: Long,
    val health: HealthScore,
    val categorySlices: List<CategorySlice>,
    val trendPoints: List<MonthlyTrendPoint>,
    val recentTransactions: List<TransactionEntity>
)

object LedgerCalculations {

    fun computeDashboardSummary(
        transactions: List<TransactionEntity>,
        budgets: List<BudgetEntity>,
        goals: List<SavingsGoalEntity>,
        recurringItems: List<RecurringItemEntity>,
        selectedMonthKey: String
    ): DashboardSummary {
        var totalIncome = 0L
        var totalExpense = 0L
        var monthIncome = 0L
        var monthExpense = 0L
        var monthCount = 0

        val expenseByCategory = mutableMapOf<String, Long>()
        val monthIncomeMap = mutableMapOf<String, Long>()
        val monthExpenseMap = mutableMapOf<String, Long>()

        for (tx in transactions) {
            if (tx.transferGroupId != null) continue
            val txMonth = LedgerDate.monthKeyOf(tx.dateEpochDay)
            if (tx.type == TransactionType.INCOME) {
                totalIncome += tx.amountCents
                monthIncomeMap[txMonth] = (monthIncomeMap[txMonth] ?: 0L) + tx.amountCents
                if (txMonth == selectedMonthKey) {
                    monthIncome += tx.amountCents
                    monthCount++
                }
            } else {
                totalExpense += tx.amountCents
                monthExpenseMap[txMonth] = (monthExpenseMap[txMonth] ?: 0L) + tx.amountCents
                if (txMonth == selectedMonthKey) {
                    monthExpense += tx.amountCents
                    monthCount++
                    expenseByCategory[tx.categoryId] =
                        (expenseByCategory[tx.categoryId] ?: 0L) + tx.amountCents
                }
            }
        }

        val monthBudgets = computeBudgetProgress(budgets, transactions, selectedMonthKey)
        val savingsRate = if (monthIncome > 0L) {
            (((monthIncome - monthExpense).toDouble() / monthIncome.toDouble()) * 100.0)
                .roundToInt()
                .coerceIn(-999, 100)
        } else {
            null
        }

        val totalGoalSaved = goals.sumOf { it.savedCents }
        val totalGoalTarget = goals.sumOf { it.targetCents }

        val activeRecurring = recurringItems.filter { it.isActive }
        val recurringMonthlyIncome = activeRecurring
            .filter { it.type == TransactionType.INCOME }
            .sumOf { (it.amountCents * it.frequency.monthlyMultiplier).toLong() }
        val recurringMonthlyExpense = activeRecurring
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { (it.amountCents * it.frequency.monthlyMultiplier).toLong() }

        val health = computeHealthScore(
            hasEntries = monthCount > 0 || transactions.isNotEmpty(),
            monthIncomeCents = monthIncome,
            monthExpenseCents = monthExpense,
            budgets = monthBudgets,
            goals = goals
        )

        val slices = buildCategorySlices(expenseByCategory, monthExpense)
        val trendKeys = LedgerDate.lastSixMonthKeys(selectedMonthKey)
        val trend = trendKeys.map { key ->
            MonthlyTrendPoint(
                monthKey = key,
                label = LedgerDate.formatMonthShort(key),
                incomeCents = monthIncomeMap[key] ?: 0L,
                expenseCents = monthExpenseMap[key] ?: 0L
            )
        }

        return DashboardSummary(
            isCompletelyEmpty = transactions.isEmpty(),
            totalBalanceCents = totalIncome - totalExpense,
            monthIncomeCents = monthIncome,
            monthExpenseCents = monthExpense,
            monthNetCents = monthIncome - monthExpense,
            savingsRatePercent = savingsRate,
            monthTransactionCount = monthCount,
            totalSavedGoalsCents = totalGoalSaved,
            totalGoalTargetsCents = totalGoalTarget,
            projectedMonthlyRecurringIncomeCents = recurringMonthlyIncome,
            projectedMonthlyRecurringExpenseCents = recurringMonthlyExpense,
            health = health,
            categorySlices = slices,
            trendPoints = trend,
            recentTransactions = transactions.take(5)
        )
    }

    fun computeHealthScore(
        hasEntries: Boolean,
        monthIncomeCents: Long,
        monthExpenseCents: Long,
        budgets: List<BudgetProgress>,
        goals: List<SavingsGoalEntity>
    ): HealthScore {
        if (!hasEntries || (monthIncomeCents == 0L && monthExpenseCents == 0L)) {
            return HealthScore(
                score = null,
                grade = "Unrated",
                description = "Record income or expenses for this month to calculate your financial health grade.",
                savingsComponent = 0,
                coverageComponent = 0,
                budgetComponent = 0,
                goalComponent = 0
            )
        }

        // 1. Savings Rate (40 pts): >= 25% earns full 40
        val savingsPts = if (monthIncomeCents > 0L) {
            val rate = (monthIncomeCents - monthExpenseCents).toDouble() / monthIncomeCents.toDouble()
            when {
                rate >= 0.25 -> 40
                rate <= 0.0 -> 0
                else -> ((rate / 0.25) * 40.0).roundToInt()
            }
        } else {
            0
        }

        // 2. Income Coverage (25 pts): income >= expense earns 25, scales down if deficit
        val coveragePts = if (monthExpenseCents == 0L) {
            25
        } else if (monthIncomeCents == 0L) {
            0
        } else {
            val ratio = monthIncomeCents.toDouble() / monthExpenseCents.toDouble()
            when {
                ratio >= 1.25 -> 25
                ratio >= 1.0 -> 20 + (((ratio - 1.0) / 0.25) * 5.0).roundToInt()
                else -> (ratio * 20.0).roundToInt().coerceIn(0, 20)
            }
        }

        // 3. Budget Adherence (20 pts)
        val budgetPts = if (budgets.isEmpty()) {
            10 // neutral baseline until budgets are defined
        } else {
            val perBudget = budgets.map { bp ->
                when {
                    bp.ratio <= 0.85f -> 1.0
                    bp.ratio <= 1.0f -> 0.75
                    bp.ratio <= 1.2f -> 0.35
                    else -> 0.0
                }
            }
            (perBudget.average() * 20.0).roundToInt().coerceIn(0, 20)
        }

        // 4. Savings Goals Progress (15 pts)
        val goalPts = if (goals.isEmpty()) {
            5
        } else {
            val targetSum = goals.sumOf { it.targetCents }.coerceAtLeast(1L)
            val savedSum = goals.sumOf { it.savedCents.coerceAtMost(it.targetCents) }
            val avgProgress = savedSum.toDouble() / targetSum.toDouble()
            (6 + (avgProgress * 9.0)).roundToInt().coerceIn(0, 15)
        }

        val total = (savingsPts + coveragePts + budgetPts + goalPts).coerceIn(0, 100)
        val (grade, desc) = when {
            total >= 85 -> "Exemplary" to "Strong surplus, disciplined budgets, and steady goal momentum."
            total >= 70 -> "Steady" to "Comfortable cushion this month. Keep trimming edge categories."
            total >= 50 -> "Balanced" to "Holding steady. Raising your savings margin will lift this score."
            total >= 30 -> "Watchful" to "Outflows are pressing close to income. Review your top categories."
            else -> "Strained" to "Spending exceeds inflows right now. Focus on essential limits first."
        }

        return HealthScore(
            score = total,
            grade = grade,
            description = desc,
            savingsComponent = savingsPts,
            coverageComponent = coveragePts,
            budgetComponent = budgetPts,
            goalComponent = goalPts
        )
    }

    fun computeBudgetProgress(
        budgets: List<BudgetEntity>,
        transactions: List<TransactionEntity>,
        monthKey: String
    ): List<BudgetProgress> {
        val monthExpenseByCategory = transactions
            .asSequence()
            .filter {
                it.transferGroupId == null &&
                    it.type == TransactionType.EXPENSE &&
                    LedgerDate.monthKeyOf(it.dateEpochDay) == monthKey
            }
            .groupBy { it.categoryId }
            .mapValues { (_, list) -> list.sumOf { it.amountCents } }

        return budgets
            .filter { it.monthKey == monthKey }
            .map { budget ->
                val spent = monthExpenseByCategory[budget.categoryId] ?: 0L
                val ratio = if (budget.limitCents > 0L) {
                    spent.toFloat() / budget.limitCents.toFloat()
                } else {
                    0f
                }
                val status = when {
                    ratio > 1f -> BudgetStatus.OVER
                    ratio >= 0.75f -> BudgetStatus.WARN
                    else -> BudgetStatus.OK
                }
                BudgetProgress(
                    budget = budget,
                    category = LedgerCategory.byId(budget.categoryId),
                    spentCents = spent,
                    ratio = ratio,
                    status = status
                )
            }
            .sortedByDescending { it.ratio }
    }

    private fun buildCategorySlices(
        expenseByCategory: Map<String, Long>,
        totalExpense: Long
    ): List<CategorySlice> {
        if (totalExpense <= 0L || expenseByCategory.isEmpty()) return emptyList()
        val sorted = expenseByCategory.entries.sortedByDescending { it.value }
        val top = sorted.take(5)
        val remainder = sorted.drop(5).sumOf { it.value }
        val slices = top.map { (catId, amount) ->
            CategorySlice(
                categoryId = catId,
                label = LedgerCategory.byId(catId).label,
                amountCents = amount,
                percentage = (amount.toFloat() / totalExpense.toFloat()) * 100f
            )
        }.toMutableList()
        if (remainder > 0L) {
            slices += CategorySlice(
                categoryId = "other_rollup",
                label = "Other",
                amountCents = remainder,
                percentage = (remainder.toFloat() / totalExpense.toFloat()) * 100f
            )
        }
        return slices
    }

    fun filterAndGroupTransactions(
        transactions: List<TransactionEntity>,
        query: String,
        typeFilter: TransactionFilter,
        categoryIdFilter: String?,
        sourceFilter: TransactionSourceFilter = TransactionSourceFilter.ALL,
        todayEpochDay: Long = LedgerDate.todayEpochDay()
    ): List<DateTransactionGroup> {
        val trimmed = query.trim().lowercase()
        val filtered = transactions.filter { tx ->
            val matchesType = when (typeFilter) {
                TransactionFilter.ALL -> true
                TransactionFilter.INCOME -> tx.type == TransactionType.INCOME
                TransactionFilter.EXPENSE -> tx.type == TransactionType.EXPENSE
            }
            val matchesSource = when (sourceFilter) {
                TransactionSourceFilter.ALL -> true
                TransactionSourceFilter.MANUAL -> tx.entrySource == EntrySource.MANUAL
                TransactionSourceFilter.ALERT -> tx.entrySource == EntrySource.ALERT_REVIEWED
                TransactionSourceFilter.AUTO -> tx.entrySource == EntrySource.ALERT_AUTO
                TransactionSourceFilter.TRANSFER -> tx.entrySource == EntrySource.TRANSFER
            }
            val matchesCategory = categoryIdFilter == null || tx.categoryId == categoryIdFilter
            val matchesQuery = if (trimmed.isEmpty()) {
                true
            } else {
                val catLabel = LedgerCategory.byId(tx.categoryId).label.lowercase()
                val sourceLabel = tx.entrySource.badgeLabel.lowercase()
                tx.description.lowercase().contains(trimmed) ||
                    tx.notes.lowercase().contains(trimmed) ||
                    catLabel.contains(trimmed) ||
                    sourceLabel.contains(trimmed)
            }
            matchesType && matchesSource && matchesCategory && matchesQuery
        }

        return filtered
            .groupBy { it.dateEpochDay }
            .entries
            .sortedByDescending { it.key }
            .map { (epochDay, dayTxs) ->
                val dayNet = dayTxs.sumOf {
                    if (it.type == TransactionType.INCOME) it.amountCents else -it.amountCents
                }
                DateTransactionGroup(
                    epochDay = epochDay,
                    label = LedgerDate.formatDateGroupLabel(epochDay, todayEpochDay),
                    dayNetCents = dayNet,
                    transactions = dayTxs
                )
            }
    }
}
