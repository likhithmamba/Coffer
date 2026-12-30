package com.example.ui.state

import com.example.data.AccountType
import com.example.data.BudgetEntity
import com.example.data.EntrySource
import com.example.data.LedgerCategory
import com.example.data.LedgerDate
import com.example.data.NetWorthItemEntity
import com.example.data.RecurringItemEntity
import com.example.data.SavingsGoalEntity
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

data class UpcomingBillItem(
    val item: RecurringItemEntity,
    val daysUntilDue: Int,
    val dueLabel: String
)

data class CashRunwayState(
    val isAvailable: Boolean,
    val liquidCashCents: Long,
    val avgDailyBurnCents: Long,
    val runwayDays: Int?, // null if zero burn
    val upcomingBills14dCents: Long,
    val billPressureFraction: Float, // upcoming bills / liquid cash
    val upcomingBills: List<UpcomingBillItem>
)

data class RecentMerchantChip(
    val merchant: String,
    val type: TransactionType,
    val categoryId: String,
    val lastAmountCents: Long,
    val accountId: Long?,
    val useCount: Int
)

data class NetWorthTrendPoint(
    val monthKey: String,
    val label: String,
    val netWorthCents: Long
)

data class MonthlyStoryState(
    val monthKey: String,
    val monthLabel: String,
    val hasData: Boolean,
    val incomeCents: Long,
    val expenseCents: Long,
    val netCents: Long,
    val savingsRatePercent: Int,
    val txCount: Int,
    val topCategoryLabel: String?,
    val topCategoryCents: Long,
    val topCategorySharePercent: Int,
    val topMerchantName: String?,
    val topMerchantCents: Long,
    val bestNoSpendStreak: Int,
    val noSpendDaysCount: Int,
    val heaviestDayLabel: String?,
    val heaviestDayCents: Long,
    val netWorthCents: Long,
    val runwayDays: Int?,
    val headlineVerdict: String,
    val takeawayLine: String
)

data class PaycheckBucketInput(
    val id: String,
    val label: String,
    val percent: Int,
    val goalId: Long? = null
)

data class PaycheckBucketResult(
    val id: String,
    val label: String,
    val percent: Int,
    val amountCents: Long,
    val goalId: Long? = null
)

object FlagshipInsights {

    fun computeCashRunwayAndBills(
        transactions: List<TransactionEntity>,
        accountBalances: List<AccountBalanceState>,
        recurringItems: List<RecurringItemEntity>,
        todayEpochDay: Long = LedgerDate.todayEpochDay()
    ): CashRunwayState {
        val nonTransfers = transactions.filter { it.transferGroupId == null }
        val walletLiquid = accountBalances
            .filter { it.account.type != AccountType.CREDIT_CARD && it.balanceCents > 0L }
            .sumOf { it.balanceCents }
        val ledgerNet = nonTransfers.sumOf {
            if (it.type == TransactionType.INCOME) it.amountCents else -it.amountCents
        }
        val liquidCash = if (accountBalances.isNotEmpty()) walletLiquid else ledgerNet.coerceAtLeast(0L)

        // Average daily expense over last 30 days (including today)
        val windowStart = todayEpochDay - 29L
        val last30Expense = nonTransfers
            .filter { it.type == TransactionType.EXPENSE && it.dateEpochDay in windowStart..todayEpochDay }
            .sumOf { it.amountCents }
        val activeDays = nonTransfers
            .filter { it.type == TransactionType.EXPENSE && it.dateEpochDay in windowStart..todayEpochDay }
            .minOfOrNull { it.dateEpochDay }
            ?.let { ((todayEpochDay - it) + 1L).coerceIn(1L, 30L) }
            ?: 30L
        val avgDailyBurn = if (last30Expense > 0L) {
            (last30Expense.toDouble() / activeDays.toDouble()).roundToLong().coerceAtLeast(1L)
        } else 0L

        val runwayDays = if (avgDailyBurn > 0L && liquidCash > 0L) {
            (liquidCash / avgDailyBurn).toInt().coerceAtMost(999)
        } else null

        val upcoming = recurringItems
            .filter { it.isActive && it.type == TransactionType.EXPENSE }
            .mapNotNull { item ->
                val days = (item.nextDueEpochDay - todayEpochDay).toInt()
                if (days in -2..14) {
                    val label = when {
                        days < 0 -> "${-days}d overdue"
                        days == 0 -> "Today"
                        days == 1 -> "Tomorrow"
                        else -> "In ${days}d"
                    }
                    UpcomingBillItem(item = item, daysUntilDue = days, dueLabel = label)
                } else null
            }
            .sortedBy { it.daysUntilDue }

        val billsTotal = upcoming.sumOf { it.item.amountCents }
        val pressure = if (liquidCash > 0L) {
            (billsTotal.toFloat() / liquidCash.toFloat()).coerceIn(0f, 1.2f)
        } else if (billsTotal > 0L) {
            1f
        } else 0f

        return CashRunwayState(
            isAvailable = liquidCash > 0L || avgDailyBurn > 0L || upcoming.isNotEmpty(),
            liquidCashCents = liquidCash,
            avgDailyBurnCents = avgDailyBurn,
            runwayDays = runwayDays,
            upcomingBills14dCents = billsTotal,
            billPressureFraction = pressure,
            upcomingBills = upcoming.take(5)
        )
    }

    fun computeRecentMerchants(
        transactions: List<TransactionEntity>,
        limit: Int = 8
    ): List<RecentMerchantChip> {
        val eligible = transactions
            .filter { it.transferGroupId == null && it.entrySource != EntrySource.TRANSFER && it.description.isNotBlank() }
            .sortedByDescending { it.dateEpochDay }
        if (eligible.isEmpty()) return emptyList()

        val grouped = linkedMapOf<String, MutableList<TransactionEntity>>()
        for (tx in eligible) {
            val key = tx.description.trim().lowercase()
            if (key.length < 2) continue
            grouped.getOrPut(key) { mutableListOf() }.add(tx)
        }

        return grouped.values
            .map { list ->
                val latest = list.maxWithOrNull(compareBy({ it.dateEpochDay }, { it.id })) ?: list.first()
                RecentMerchantChip(
                    merchant = latest.description.trim().take(28),
                    type = latest.type,
                    categoryId = latest.categoryId,
                    lastAmountCents = latest.amountCents,
                    accountId = latest.accountId,
                    useCount = list.size
                )
            }
            .sortedWith(compareByDescending<RecentMerchantChip> { it.useCount }.thenBy { it.merchant })
            .take(limit)
    }

    fun computeNetWorthTrend(
        transactions: List<TransactionEntity>,
        currentNetWorthCents: Long,
        selectedMonthKey: String
    ): List<NetWorthTrendPoint> {
        val keys = LedgerDate.lastSixMonthKeys(selectedMonthKey)
        val nonTransfers = transactions.filter { it.transferGroupId == null }
        val deltaByMonth = mutableMapOf<String, Long>()
        for (tx in nonTransfers) {
            val mk = LedgerDate.monthKeyOf(tx.dateEpochDay)
            val signed = if (tx.type == TransactionType.INCOME) tx.amountCents else -tx.amountCents
            deltaByMonth[mk] = (deltaByMonth[mk] ?: 0L) + signed
        }

        // Walk backward from currentNetWorthCents using monthly net cashflow deltas
        val values = LongArray(keys.size)
        var cursor = currentNetWorthCents
        for (i in keys.lastIndex downTo 0) {
            values[i] = cursor
            val monthDelta = deltaByMonth[keys[i]] ?: 0L
            cursor -= monthDelta
        }

        return keys.mapIndexed { idx, mk ->
            NetWorthTrendPoint(
                monthKey = mk,
                label = LedgerDate.formatMonthShort(mk),
                netWorthCents = values[idx]
            )
        }
    }

    fun computeMonthlyStory(
        transactions: List<TransactionEntity>,
        budgets: List<BudgetEntity>,
        recurringItems: List<RecurringItemEntity>,
        netWorthSummary: NetWorthSummaryState,
        runway: CashRunwayState,
        monthKey: String,
        todayEpochDay: Long = LedgerDate.todayEpochDay()
    ): MonthlyStoryState {
        val nonTransfers = transactions.filter { it.transferGroupId == null }
        val monthTxs = nonTransfers.filter { LedgerDate.monthKeyOf(it.dateEpochDay) == monthKey }
        val monthLabel = LedgerDate.formatMonthHeader(monthKey)

        if (monthTxs.isEmpty()) {
            return MonthlyStoryState(
                monthKey = monthKey,
                monthLabel = monthLabel,
                hasData = false,
                incomeCents = 0L,
                expenseCents = 0L,
                netCents = 0L,
                savingsRatePercent = 0,
                txCount = 0,
                topCategoryLabel = null,
                topCategoryCents = 0L,
                topCategorySharePercent = 0,
                topMerchantName = null,
                topMerchantCents = 0L,
                bestNoSpendStreak = 0,
                noSpendDaysCount = 0,
                heaviestDayLabel = null,
                heaviestDayCents = 0L,
                netWorthCents = netWorthSummary.netWorthCents,
                runwayDays = runway.runwayDays,
                headlineVerdict = "A blank page awaits",
                takeawayLine = "Record a few entries or enable alert capture to generate your personal money story."
            )
        }

        val income = monthTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amountCents }
        val expenses = monthTxs.filter { it.type == TransactionType.EXPENSE }
        val expenseTotal = expenses.sumOf { it.amountCents }
        val net = income - expenseTotal
        val savingsRate = if (income > 0L) {
            (((income - expenseTotal).toDouble() / income.toDouble()) * 100.0).roundToInt().coerceIn(-999, 100)
        } else 0

        val topCatEntry = expenses
            .groupBy { it.categoryId }
            .mapValues { (_, list) -> list.sumOf { it.amountCents } }
            .maxByOrNull { it.value }
        val topCatShare = if (topCatEntry != null && expenseTotal > 0L) {
            ((topCatEntry.value.toDouble() / expenseTotal.toDouble()) * 100.0).roundToInt()
        } else 0

        val topMerchantEntry = expenses
            .filter { it.description.isNotBlank() }
            .groupBy { it.description.trim() }
            .mapValues { (_, list) -> list.sumOf { it.amountCents } }
            .maxByOrNull { it.value }

        val heatmap = InsightsEngine.computeNoSpendHeatmap(transactions, monthKey, todayEpochDay)

        val heaviestDayEntry = expenses
            .groupBy { it.dateEpochDay }
            .mapValues { (_, list) -> list.sumOf { it.amountCents } }
            .maxByOrNull { it.value }
        val heaviestLabel = heaviestDayEntry?.key?.let { LedgerDate.formatDateShort(it) }

        val (verdict, takeaway) = when {
            income > 0L && savingsRate >= 30 ->
                "Quiet discipline paid off" to "You retained $savingsRate% of your income—well above typical private-savings benchmarks."
            income > 0L && savingsRate >= 15 ->
                "Balanced & steady rhythm" to "Solid positive margin this month. Trimming your top category slightly could push you past 25%."
            net >= 0L && income > 0L ->
                "Close to break-even" to "You stayed in the green, though margins were tight. Watch recurring bills closely next month."
            expenseTotal > income && income > 0L ->
                "Outflows outpaced inflows" to "You drew down savings this month. Use the Paycheck Splitter or tighter budgets to reset."
            else ->
                "Expense tracking in motion" to "Add your income or paycheck split to unlock your true savings rate and cash runway."
        }

        // Preserve unused param clarity cleanly without warning
        val _hasPlan = budgets.isNotEmpty() || recurringItems.isNotEmpty()

        return MonthlyStoryState(
            monthKey = monthKey,
            monthLabel = monthLabel,
            hasData = true,
            incomeCents = income,
            expenseCents = expenseTotal,
            netCents = net,
            savingsRatePercent = savingsRate,
            txCount = monthTxs.size,
            topCategoryLabel = topCatEntry?.key?.let { LedgerCategory.byId(it).label },
            topCategoryCents = topCatEntry?.value ?: 0L,
            topCategorySharePercent = topCatShare,
            topMerchantName = topMerchantEntry?.key,
            topMerchantCents = topMerchantEntry?.value ?: 0L,
            bestNoSpendStreak = heatmap.bestNoSpendStreak,
            noSpendDaysCount = heatmap.noSpendDaysCount,
            heaviestDayLabel = heaviestLabel,
            heaviestDayCents = heaviestDayEntry?.value ?: 0L,
            netWorthCents = netWorthSummary.netWorthCents,
            runwayDays = runway.runwayDays,
            headlineVerdict = verdict,
            takeawayLine = if (_hasPlan) takeaway else "$takeaway Add a budget or bill schedule for deeper foresight."
        )
    }

    /**
     * Splits a paycheck amount into exact integer cents so the sum of all buckets
     * equals totalAmountCents with zero rounding drift when percentages sum to 100.
     */
    fun computePaycheckSplits(
        totalAmountCents: Long,
        buckets: List<PaycheckBucketInput>
    ): List<PaycheckBucketResult> {
        if (totalAmountCents <= 0L || buckets.isEmpty()) return emptyList()
        val raw = buckets.map { bucket ->
            val exact = (totalAmountCents.toDouble() * bucket.percent.toDouble()) / 100.0
            val floored = kotlin.math.floor(exact).toLong()
            Triple(bucket, floored, exact - floored)
        }.toMutableList()

        val percentSum = buckets.sumOf { it.percent }
        if (percentSum == 100) {
            var remainder = totalAmountCents - raw.sumOf { it.second }
            val indicesByFraction = raw.indices.sortedByDescending { raw[it].third }
            var cursor = 0
            while (remainder > 0L && indicesByFraction.isNotEmpty()) {
                val idx = indicesByFraction[cursor % indicesByFraction.size]
                val cur = raw[idx]
                raw[idx] = cur.copy(second = cur.second + 1L)
                remainder--
                cursor++
            }
        }

        return raw.map { (bucket, amount, _) ->
            PaycheckBucketResult(
                id = bucket.id,
                label = bucket.label,
                percent = bucket.percent,
                amountCents = abs(amount),
                goalId = bucket.goalId
            )
        }
    }
}
