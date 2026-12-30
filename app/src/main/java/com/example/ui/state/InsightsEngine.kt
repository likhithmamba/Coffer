package com.example.ui.state

import com.example.data.AccountEntity
import com.example.data.AccountType
import com.example.data.BudgetEntity
import com.example.data.IouDirection
import com.example.data.IouEntity
import com.example.data.LedgerCategory
import com.example.data.LedgerDate
import com.example.data.NetWorthItemEntity
import com.example.data.NetWorthKind
import com.example.data.RecurringItemEntity
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

data class SafeToSpendState(
    val isAvailable: Boolean,
    val dailyAllowanceCents: Long,
    val poolRemainingCents: Long,
    val daysRemaining: Int,
    val basisLabel: String
)

data class HeatmapDay(
    val epochDay: Long,
    val dayOfMonth: Int,
    val spendCents: Long,
    val txCount: Int,
    val intensity: Int, // 0 = no spend, 1 = light, 2 = medium, 3 = heavy, -1 = future day
    val isFuture: Boolean,
    val isToday: Boolean
)

data class NoSpendHeatmapState(
    val monthKey: String,
    val firstDayOffset: Int, // 0=Sun..6=Sat
    val days: List<HeatmapDay>,
    val currentNoSpendStreak: Int,
    val bestNoSpendStreak: Int,
    val noSpendDaysCount: Int
)

data class SubscriptionRadarEntry(
    val item: RecurringItemEntity,
    val monthlyCostCents: Long,
    val yearlyCostCents: Long,
    val shareOfYearly: Float
)

data class SubscriptionRadarState(
    val entries: List<SubscriptionRadarEntry>,
    val totalMonthlyCents: Long,
    val totalYearlyCents: Long
)

data class SpendingForecastState(
    val hasEnoughData: Boolean,
    val projectedMonthExpenseCents: Long,
    val lastMonthExpenseCents: Long,
    val paceDeltaPercent: Int?, // +12 means 12% higher pace than last month
    val peakWeekdayName: String?,
    val peakWeekdaySpendCents: Long,
    val topCategoryLabel: String?,
    val topCategoryDeltaCents: Long,
    val insightLines: List<String>
)

data class IouSummaryState(
    val owedToMeCents: Long,
    val iOweCents: Long,
    val netCents: Long,
    val openCount: Int,
    val settledCount: Int
)

data class AccountBalanceState(
    val account: AccountEntity,
    val balanceCents: Long,
    val txCount: Int
)

data class NetWorthSummaryState(
    val walletAssetsCents: Long,
    val walletLiabilitiesCents: Long,
    val trackedAssetsCents: Long,
    val trackedLiabilitiesCents: Long,
    val totalAssetsCents: Long,
    val totalLiabilitiesCents: Long,
    val netWorthCents: Long
)

object InsightsEngine {

    private val weekdayLabels = arrayOf(
        "Sundays", "Mondays", "Tuesdays", "Wednesdays", "Thursdays", "Fridays", "Saturdays"
    )

    fun computeSafeToSpend(
        transactions: List<TransactionEntity>,
        budgets: List<BudgetEntity>,
        recurringItems: List<RecurringItemEntity>,
        selectedMonthKey: String,
        todayEpochDay: Long = LedgerDate.todayEpochDay()
    ): SafeToSpendState {
        val (year, month) = LedgerDate.parseMonthKey(selectedMonthKey)
        val totalDaysInMonth = LedgerDate.daysInMonth(year, month)
        val today = LedgerDate.fromEpochDay(todayEpochDay)
        val daysRemaining = when {
            selectedMonthKey == today.monthKey -> (totalDaysInMonth - today.day + 1).coerceAtLeast(1)
            selectedMonthKey > today.monthKey -> totalDaysInMonth
            else -> 1
        }

        val monthBudgets = budgets.filter { it.monthKey == selectedMonthKey }
        val nonTransfers = transactions.filter { it.transferGroupId == null }
        val monthIncome = nonTransfers
            .filter { it.type == TransactionType.INCOME && LedgerDate.monthKeyOf(it.dateEpochDay) == selectedMonthKey }
            .sumOf { it.amountCents }
        val monthExpense = nonTransfers
            .filter { it.type == TransactionType.EXPENSE && LedgerDate.monthKeyOf(it.dateEpochDay) == selectedMonthKey }
            .sumOf { it.amountCents }

        val activeBillsMonthly = recurringItems
            .filter { it.isActive && it.type == TransactionType.EXPENSE }
            .sumOf { (it.amountCents * it.frequency.monthlyMultiplier).roundToLong() }

        val (basisLabel, pool) = when {
            monthBudgets.isNotEmpty() -> {
                val budgetTotal = monthBudgets.sumOf { it.limitCents }
                "from monthly budgets" to (budgetTotal - monthExpense)
            }
            monthIncome > 0L -> {
                val available = (monthIncome - activeBillsMonthly - monthExpense)
                if (activeBillsMonthly > 0L) "after bills & spending" to available
                else "from month's income" to (monthIncome - monthExpense)
            }
            else -> return SafeToSpendState(
                isAvailable = false,
                dailyAllowanceCents = 0L,
                poolRemainingCents = 0L,
                daysRemaining = daysRemaining,
                basisLabel = "Add income or a budget to unlock"
            )
        }

        val daily = (pool.toDouble() / daysRemaining.toDouble()).roundToLong()
        return SafeToSpendState(
            isAvailable = true,
            dailyAllowanceCents = daily,
            poolRemainingCents = pool,
            daysRemaining = daysRemaining,
            basisLabel = basisLabel
        )
    }

    fun computeNoSpendHeatmap(
        transactions: List<TransactionEntity>,
        monthKey: String,
        todayEpochDay: Long = LedgerDate.todayEpochDay()
    ): NoSpendHeatmapState {
        val (year, month) = LedgerDate.parseMonthKey(monthKey)
        val totalDays = LedgerDate.daysInMonth(year, month)
        val firstDayEpoch = LedgerDate.toEpochDay(year, month, 1)
        // 1970-01-01 was Thursday (index 4) -> 0=Sun..6=Sat
        val firstDayOffset = Math.floorMod(firstDayEpoch + 4L, 7L).toInt()

        val spendMap = mutableMapOf<Long, Long>()
        val countMap = mutableMapOf<Long, Int>()
        val nonTransferExpenses = transactions.filter { it.transferGroupId == null && it.type == TransactionType.EXPENSE }
        for (tx in nonTransferExpenses) {
            spendMap[tx.dateEpochDay] = (spendMap[tx.dateEpochDay] ?: 0L) + tx.amountCents
            countMap[tx.dateEpochDay] = (countMap[tx.dateEpochDay] ?: 0) + 1
        }

        val monthSpends = (1..totalDays).mapNotNull { d ->
            val epoch = firstDayEpoch + (d - 1)
            val s = spendMap[epoch] ?: 0L
            if (s > 0L) s else null
        }.sorted()
        val p33 = monthSpends.getOrNull((monthSpends.size * 0.33).toInt()) ?: 1L
        val p66 = monthSpends.getOrNull((monthSpends.size * 0.66).toInt()) ?: 1L

        val days = (1..totalDays).map { d ->
            val epoch = firstDayEpoch + (d - 1)
            val spend = spendMap[epoch] ?: 0L
            val count = countMap[epoch] ?: 0
            val isFuture = epoch > todayEpochDay
            val intensity = when {
                isFuture -> -1
                spend <= 0L -> 0
                monthSpends.size <= 2 -> 2
                spend <= p33 -> 1
                spend <= p66 -> 2
                else -> 3
            }
            HeatmapDay(
                epochDay = epoch,
                dayOfMonth = d,
                spendCents = spend,
                txCount = count,
                intensity = intensity,
                isFuture = isFuture,
                isToday = epoch == todayEpochDay
            )
        }

        val activeDays = days.filter { !it.isFuture }
        val noSpendCount = if (nonTransferExpenses.isNotEmpty()) {
            activeDays.count { it.spendCents == 0L }
        } else {
            0
        }

        var bestStreak = 0
        var running = 0
        var currentStreak = 0
        if (nonTransferExpenses.isNotEmpty()) {
            for (day in activeDays) {
                if (day.spendCents == 0L) {
                    running++
                    if (running > bestStreak) bestStreak = running
                } else {
                    running = 0
                }
            }
            // Walk backwards from last non-future day for current streak
            for (day in activeDays.asReversed()) {
                if (day.spendCents == 0L) currentStreak++ else break
            }
        }

        return NoSpendHeatmapState(
            monthKey = monthKey,
            firstDayOffset = firstDayOffset,
            days = days,
            currentNoSpendStreak = currentStreak,
            bestNoSpendStreak = bestStreak,
            noSpendDaysCount = noSpendCount
        )
    }

    fun computeSubscriptionRadar(
        recurringItems: List<RecurringItemEntity>
    ): SubscriptionRadarState {
        val activeBills = recurringItems.filter { it.isActive && it.type == TransactionType.EXPENSE }
        if (activeBills.isEmpty()) {
            return SubscriptionRadarState(emptyList(), 0L, 0L)
        }
        val raw = activeBills.map { item ->
            val monthly = (item.amountCents * item.frequency.monthlyMultiplier).roundToLong()
            val yearly = (item.amountCents * item.frequency.yearlyMultiplier).roundToLong()
            Triple(item, monthly, yearly)
        }.sortedByDescending { it.third }

        val totalMonthly = raw.sumOf { it.second }
        val totalYearly = raw.sumOf { it.third }.coerceAtLeast(1L)

        val entries = raw.map { (item, monthly, yearly) ->
            SubscriptionRadarEntry(
                item = item,
                monthlyCostCents = monthly,
                yearlyCostCents = yearly,
                shareOfYearly = yearly.toFloat() / totalYearly.toFloat()
            )
        }
        return SubscriptionRadarState(
            entries = entries,
            totalMonthlyCents = totalMonthly,
            totalYearlyCents = raw.sumOf { it.third }
        )
    }

    fun computeForecastAndHabits(
        transactions: List<TransactionEntity>,
        selectedMonthKey: String,
        todayEpochDay: Long = LedgerDate.todayEpochDay()
    ): SpendingForecastState {
        val nonTransferExpenses = transactions.filter { it.transferGroupId == null && it.type == TransactionType.EXPENSE }
        val monthExpenses = nonTransferExpenses.filter {
            LedgerDate.monthKeyOf(it.dateEpochDay) == selectedMonthKey
        }
        if (monthExpenses.isEmpty()) {
            return SpendingForecastState(
                hasEnoughData = false,
                projectedMonthExpenseCents = 0L,
                lastMonthExpenseCents = 0L,
                paceDeltaPercent = null,
                peakWeekdayName = null,
                peakWeekdaySpendCents = 0L,
                topCategoryLabel = null,
                topCategoryDeltaCents = 0L,
                insightLines = emptyList()
            )
        }

        val (year, month) = LedgerDate.parseMonthKey(selectedMonthKey)
        val totalDaysInMonth = LedgerDate.daysInMonth(year, month)
        val today = LedgerDate.fromEpochDay(todayEpochDay)
        val elapsedDays = when {
            selectedMonthKey == today.monthKey -> today.day.coerceAtLeast(1)
            selectedMonthKey < today.monthKey -> totalDaysInMonth
            else -> 1
        }

        val currentMonthTotal = monthExpenses.sumOf { it.amountCents }
        val projected = ((currentMonthTotal.toDouble() / elapsedDays.toDouble()) * totalDaysInMonth)
            .roundToLong()

        val prevMonthKey = LedgerDate.shiftMonthKey(selectedMonthKey, -1)
        val prevExpenses = nonTransferExpenses.filter {
            LedgerDate.monthKeyOf(it.dateEpochDay) == prevMonthKey
        }
        val prevTotal = prevExpenses.sumOf { it.amountCents }
        val paceDelta = if (prevTotal > 0L) {
            (((projected - prevTotal).toDouble() / prevTotal.toDouble()) * 100.0).roundToInt()
        } else {
            null
        }

        // Peak spending weekday (across this month or all-time if sparse)
        val weekdaySource = if (monthExpenses.size >= 3) monthExpenses else nonTransferExpenses
        val weekdayTotals = LongArray(7)
        for (tx in weekdaySource) {
            val dow = Math.floorMod(tx.dateEpochDay + 4L, 7L).toInt()
            weekdayTotals[dow] += tx.amountCents
        }
        var peakIdx = 0
        for (i in 1..6) {
            if (weekdayTotals[i] > weekdayTotals[peakIdx]) peakIdx = i
        }
        val peakName = if (weekdayTotals[peakIdx] > 0L) weekdayLabels[peakIdx] else null

        // Largest category increase vs previous month
        val curByCat = monthExpenses.groupBy { it.categoryId }.mapValues { (_, list) -> list.sumOf { it.amountCents } }
        val prevByCat = prevExpenses.groupBy { it.categoryId }.mapValues { (_, list) -> list.sumOf { it.amountCents } }
        val topSpike = curByCat.entries
            .map { (catId, amount) -> catId to (amount - (prevByCat[catId] ?: 0L)) }
            .maxByOrNull { it.second }

        val topCategoryLabel = topSpike?.first?.let { LedgerCategory.byId(it).label }
        val topCategoryDelta = topSpike?.second ?: 0L

        val lines = mutableListOf<String>()
        if (paceDelta != null) {
            if (paceDelta > 5) {
                lines += "Pace is $paceDelta% ahead of last month—trimming non-essentials helps rebalance."
            } else if (paceDelta < -5) {
                lines += "You're pacing ${-paceDelta}% leaner than last month. Strong restraint."
            } else {
                lines += "Spending velocity is closely aligned with last month's rhythm."
            }
        }
        if (peakName != null) {
            lines += "Your heaviest spending tends to land on $peakName."
        }
        if (topCategoryLabel != null && prevTotal > 0L && topCategoryDelta > 0L) {
            lines += "$topCategoryLabel is your biggest upward category shift this month."
        }

        return SpendingForecastState(
            hasEnoughData = true,
            projectedMonthExpenseCents = projected,
            lastMonthExpenseCents = prevTotal,
            paceDeltaPercent = paceDelta,
            peakWeekdayName = peakName,
            peakWeekdaySpendCents = weekdayTotals[peakIdx],
            topCategoryLabel = topCategoryLabel,
            topCategoryDeltaCents = topCategoryDelta,
            insightLines = lines
        )
    }

    fun computeIouSummary(ious: List<IouEntity>): IouSummaryState {
        var owedToMe = 0L
        var iOwe = 0L
        var openCount = 0
        var settledCount = 0
        for (iou in ious) {
            if (iou.isSettled) {
                settledCount++
            } else {
                openCount++
                if (iou.direction == IouDirection.OWED_TO_ME) owedToMe += iou.amountCents
                else iOwe += iou.amountCents
            }
        }
        return IouSummaryState(
            owedToMeCents = owedToMe,
            iOweCents = iOwe,
            netCents = owedToMe - iOwe,
            openCount = openCount,
            settledCount = settledCount
        )
    }

    /**
     * Wallet balances include ALL transactions (including neutral transfers between accounts).
     */
    fun computeAccountBalances(
        accounts: List<AccountEntity>,
        transactions: List<TransactionEntity>
    ): List<AccountBalanceState> {
        val byAccount = transactions.filter { it.accountId != null }.groupBy { it.accountId!! }
        return accounts.map { account ->
            val txs = byAccount[account.id].orEmpty()
            val delta = txs.sumOf { tx ->
                if (tx.type == TransactionType.INCOME) tx.amountCents else -tx.amountCents
            }
            AccountBalanceState(
                account = account,
                balanceCents = account.openingBalanceCents + delta,
                txCount = txs.size
            )
        }
    }

    /**
     * Computes live Assets - Liabilities = Net Worth from wallets plus manual items.
     * Negative balances on Credit Cards (or any overdrawn account) count as liabilities.
     */
    fun computeNetWorthSummary(
        accountBalances: List<AccountBalanceState>,
        netWorthItems: List<NetWorthItemEntity>
    ): NetWorthSummaryState {
        var walletAssets = 0L
        var walletLiabilities = 0L
        for (wb in accountBalances) {
            when {
                wb.account.type == AccountType.CREDIT_CARD && wb.balanceCents < 0L ->
                    walletLiabilities += abs(wb.balanceCents)
                wb.balanceCents >= 0L -> walletAssets += wb.balanceCents
                else -> walletLiabilities += abs(wb.balanceCents)
            }
        }
        val trackedAssets = netWorthItems
            .filter { it.kind == NetWorthKind.ASSET }
            .sumOf { it.valueCents.coerceAtLeast(0L) }
        val trackedLiabilities = netWorthItems
            .filter { it.kind == NetWorthKind.LIABILITY }
            .sumOf { it.valueCents.coerceAtLeast(0L) }

        val totalAssets = walletAssets + trackedAssets
        val totalLiabilities = walletLiabilities + trackedLiabilities
        return NetWorthSummaryState(
            walletAssetsCents = walletAssets,
            walletLiabilitiesCents = walletLiabilities,
            trackedAssetsCents = trackedAssets,
            trackedLiabilitiesCents = trackedLiabilities,
            totalAssetsCents = totalAssets,
            totalLiabilitiesCents = totalLiabilities,
            netWorthCents = totalAssets - totalLiabilities
        )
    }
}
