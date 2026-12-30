package com.example

import com.example.alerts.AlertParseResult
import com.example.alerts.BankAlertParser
import com.example.alerts.CofferNotificationListenerService
import com.example.alerts.RuleMatcher
import com.example.data.AccountEntity
import com.example.data.AccountType
import com.example.data.BudgetEntity
import com.example.data.CurrencyOption
import com.example.data.DefaultMerchantRules
import com.example.data.EntrySource
import com.example.data.IouDirection
import com.example.data.IouEntity
import com.example.data.LedgerCategory
import com.example.data.LedgerDate
import com.example.data.LedgerRepository
import com.example.data.MerchantRuleEntity
import com.example.data.MoneyFormat
import com.example.data.NetWorthItemEntity
import com.example.data.NetWorthKind
import com.example.data.RecurringFrequency
import com.example.data.RecurringItemEntity
import com.example.data.SafeCalculator
import com.example.data.SavingsGoalEntity
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.data.UserPreferences
import com.example.security.SecurityCheckAction
import com.example.security.SecurityHealthEvaluator
import com.example.security.VaultCrypto
import com.example.security.VaultPinManager
import com.example.ui.state.AccountBalanceState
import com.example.ui.state.FlagshipInsights
import com.example.ui.state.InsightsEngine
import com.example.ui.state.LedgerCalculations
import com.example.ui.state.PaycheckBucketInput
import com.example.ui.state.TransactionFilter
import com.example.ui.state.TransactionSourceFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LedgerLogicTest {

    @Test
    fun dateRoundTripAndLeapYearClamping() {
        val jan31 = LedgerDate.toEpochDay(2024, 1, 31)
        val febLeap = LedgerDate.advanceByFrequency(jan31, RecurringFrequency.MONTHLY)
        assertEquals("2024-02-29", LedgerDate.formatIsoDate(febLeap))

        val feb29 = LedgerDate.toEpochDay(2024, 2, 29)
        val nextYear = LedgerDate.advanceByFrequency(feb29, RecurringFrequency.YEARLY)
        assertEquals("2025-02-28", LedgerDate.formatIsoDate(nextYear))

        val sixMonths = LedgerDate.lastSixMonthKeys("2026-02")
        assertEquals(
            listOf("2025-09", "2025-10", "2025-11", "2025-12", "2026-01", "2026-02"),
            sixMonths
        )
    }

    @Test
    fun indianCurrencyAndGlobalFormatting() {
        assertEquals(CurrencyOption.INR, CurrencyOption.fromCode(null))
        assertEquals("₹12,34,567.50", MoneyFormat.formatCents(123_456_750L, CurrencyOption.INR))
        assertEquals("₹1,00,000.00", MoneyFormat.formatCents(10_000_000L, CurrencyOption.INR))
        assertEquals("₹2.5L", MoneyFormat.formatCompactCents(25_000_000L, CurrencyOption.INR))
        assertEquals("$1,234.50", MoneyFormat.formatCents(123_450L, CurrencyOption.USD))
        assertEquals("¥1,500", MoneyFormat.formatCents(150_000L, CurrencyOption.JPY))
    }

    @Test
    fun safeCalculatorHandlesPrecedenceAndDivideByZero() {
        assertEquals("425", SafeCalculator.evaluateFormatted("240+185"))
        assertEquals("14", SafeCalculator.evaluateFormatted("2+3×4"))
        assertEquals("333.33", SafeCalculator.evaluateFormatted("1000÷3"))
        assertNull(SafeCalculator.evaluateFormatted("10÷0"))
        assertEquals(42500L, MoneyFormat.parseAmountToCents("240 + 185"))
        assertNull(MoneyFormat.parseAmountToCents("-10"))
    }

    @Test
    fun emptyLedgerReturnsUnratedHealthScore() {
        val summary = LedgerCalculations.computeDashboardSummary(
            transactions = emptyList(),
            budgets = emptyList(),
            goals = emptyList(),
            recurringItems = emptyList(),
            selectedMonthKey = "2026-12"
        )
        assertTrue(summary.isCompletelyEmpty)
        assertNull(summary.health.score)
        assertEquals("Unrated", summary.health.grade)
    }

    @Test
    fun activeLedgerScoresHeatmapRadarAndIous() {
        val day1 = LedgerDate.toEpochDay(2026, 12, 1)
        val day5 = LedgerDate.toEpochDay(2026, 12, 5)
        val today = LedgerDate.toEpochDay(2026, 12, 10)
        val txs = listOf(
            TransactionEntity(
                id = 1L,
                type = TransactionType.INCOME,
                amountCents = 500_000L,
                categoryId = LedgerCategory.SALARY.id,
                description = "Monthly Salary",
                dateEpochDay = day1
            ),
            TransactionEntity(
                id = 2L,
                type = TransactionType.EXPENSE,
                amountCents = 80_000L,
                categoryId = LedgerCategory.GROCERIES.id,
                description = "Market, Organic \"Fresh\"",
                dateEpochDay = day5,
                receiptPath = "/data/user/0/app/files/receipts/r1.jpg"
            )
        )
        val budgets = listOf(
            BudgetEntity(id = 1L, categoryId = LedgerCategory.GROCERIES.id, monthKey = "2026-12", limitCents = 300_000L)
        )
        val goals = listOf(
            SavingsGoalEntity(id = 1L, name = "Reserve", targetCents = 100_000L, savedCents = 80_000L)
        )
        val recurring = listOf(
            RecurringItemEntity(
                id = 1L, title = "Cloud", type = TransactionType.EXPENSE,
                amountCents = 20_000L, categoryId = LedgerCategory.UTILITIES.id,
                frequency = RecurringFrequency.MONTHLY, nextDueEpochDay = day5
            ),
            RecurringItemEntity(
                id = 2L, title = "Weekly Coffee", type = TransactionType.EXPENSE,
                amountCents = 5_000L, categoryId = LedgerCategory.DINING.id,
                frequency = RecurringFrequency.WEEKLY, nextDueEpochDay = day5
            )
        )
        val ious = listOf(
            IouEntity(id = 1L, personName = "Aarav", direction = IouDirection.OWED_TO_ME, amountCents = 50_000L, description = "Dinner"),
            IouEntity(id = 2L, personName = "Maya", direction = IouDirection.I_OWE, amountCents = 20_000L, description = "Cab")
        )

        val summary = LedgerCalculations.computeDashboardSummary(txs, budgets, goals, recurring, "2026-12")
        assertNotNull(summary.health.score)
        assertEquals(420_000L, summary.totalBalanceCents)

        val safe = InsightsEngine.computeSafeToSpend(txs, budgets, recurring, "2026-12", todayEpochDay = today)
        assertTrue(safe.isAvailable)
        assertEquals(22, safe.daysRemaining)
        assertEquals(220_000L, safe.poolRemainingCents)
        assertEquals(10_000L, safe.dailyAllowanceCents)

        val heatmap = InsightsEngine.computeNoSpendHeatmap(txs, "2026-12", todayEpochDay = today)
        assertEquals(5, heatmap.currentNoSpendStreak) // Dec 6..10 inclusive
        assertEquals(9, heatmap.noSpendDaysCount)

        val radar = InsightsEngine.computeSubscriptionRadar(recurring)
        assertEquals(2, radar.entries.size)
        // Weekly 5000*52 = 260000 > Monthly 20000*12 = 240000
        assertEquals("Weekly Coffee", radar.entries.first().item.title)
        assertEquals(500_000L, radar.totalYearlyCents)

        val iouSum = InsightsEngine.computeIouSummary(ious)
        assertEquals(30_000L, iouSum.netCents)
        assertEquals(2, iouSum.openCount)

        val filtered = LedgerCalculations.filterAndGroupTransactions(
            txs, "organic", TransactionFilter.EXPENSE, null, todayEpochDay = today
        )
        assertEquals(1, filtered.size)

        val csv = LedgerRepository.buildCsvContent(txs, CurrencyOption.INR)
        assertTrue(csv.contains("Amount (INR)"))
        assertTrue(csv.contains("\"Market, Organic \"\"Fresh\"\"\""))
        assertTrue(csv.contains(",Yes,")) // receipt attached
    }

    @Test
    fun bankAlertParserParsesDebitsCreditsSkipsOtpsAndMatchesRules() {
        val rules = DefaultMerchantRules.starterRules
        val day = LedgerDate.toEpochDay(2026, 12, 20)

        val debit = BankAlertParser.parseSingle(
            "INR 450.50 debited from A/c XX1234 on 20-Dec to Swiggy via UPI Ref 998877",
            sourceApp = "HDFC",
            rules = rules,
            epochDay = day
        )
        assertNotNull(debit)
        assertEquals(TransactionType.EXPENSE, debit!!.type)
        assertEquals(45_050L, debit.amountCents)
        assertEquals("1234", debit.accountLast4)
        assertEquals("UPI", debit.channel)
        assertEquals(LedgerCategory.DINING.id, debit.suggestedCategoryId)
        assertTrue(debit.merchant.contains("Swiggy", ignoreCase = true))

        val credit = BankAlertParser.parseSingle(
            "Your A/c XXXX5678 credited with Rs. 65,000.00 towards Salary on 20-Dec",
            sourceApp = "SBI",
            rules = rules,
            epochDay = day
        )
        assertNotNull(credit)
        assertEquals(TransactionType.INCOME, credit!!.type)
        assertEquals(6_500_000L, credit.amountCents)
        assertEquals("5678", credit.accountLast4)
        assertEquals(LedgerCategory.SALARY.id, credit.suggestedCategoryId)

        val otp = BankAlertParser.parseSingle(
            "Your OTP for transaction of INR 500.00 is 445566. Do not share with anyone.",
            rules = rules,
            epochDay = day
        )
        assertNull(otp)

        val batch = BankAlertParser.parseBatch(
            """
            Rs 199 spent on Card XX4321 at Netflix on 20-Dec

            OTP is 992100 for login verification

            Received Rs 250.00 refund from Amazon via UPI
            """.trimIndent(),
            rules = rules,
            epochDay = day
        )
        assertEquals(2, batch.size)

        val fp1 = BankAlertParser.computeFingerprint(day, TransactionType.EXPENSE, 45_050L, "Swiggy")
        val fp2 = BankAlertParser.computeFingerprint(day, TransactionType.EXPENSE, 45_050L, "swiggy!")
        assertEquals(fp1, fp2)
        assertEquals(24, fp1.length)
    }

    @Test
    fun ruleMatcherRespectsEnabledAndTransactionType() {
        val custom = listOf(
            MerchantRuleEntity(id = 1, keyword = "blue tokai", categoryId = LedgerCategory.DINING.id, type = TransactionType.EXPENSE, isEnabled = true, hitCount = 3),
            MerchantRuleEntity(id = 2, keyword = "pausedshop", categoryId = LedgerCategory.SHOPPING.id, type = TransactionType.EXPENSE, isEnabled = false, hitCount = 10)
        )
        assertEquals(LedgerCategory.DINING.id, RuleMatcher.matchCategory("Paid to Blue Tokai Coffee", TransactionType.EXPENSE, custom))
        assertEquals(LedgerCategory.OTHER_EXPENSE.id, RuleMatcher.matchCategory("Paid to pausedshop", TransactionType.EXPENSE, custom))
        assertEquals(LedgerCategory.OTHER_INCOME.id, RuleMatcher.matchCategory("Refund Blue Tokai", TransactionType.INCOME, custom))
    }

    @Test
    fun vaultCryptoEncryptDecryptRoundTripAndTamperRejection() {
        val payload = "{\"schemaVersion\":3,\"note\":\"Coffer offline vault ₹1,000\"}"
        val passphrase = "StrongVaultPassword#2026"

        val sealed = VaultCrypto.encrypt(payload, passphrase)
        assertFalse(sealed.contains("Coffer offline vault"))
        assertEquals(payload, VaultCrypto.decrypt(sealed, passphrase))

        val wrongPassFailed = runCatching { VaultCrypto.decrypt(sealed, "WrongPassword123") }.isFailure
        assertTrue(wrongPassFailed)

        val shortPassFailed = runCatching { VaultCrypto.encrypt(payload, "short") }.isFailure
        assertTrue(shortPassFailed)

        val tampered = sealed.dropLast(2) + if (sealed.endsWith("AA")) "BB" else "AA"
        val tamperFailed = runCatching { VaultCrypto.decrypt(tampered, passphrase) }.isFailure
        assertTrue(tamperFailed)
    }

    @Test
    fun transfersExcludedFromStatsButIncludedInWalletBalancesAndNetWorth() {
        val day = LedgerDate.toEpochDay(2026, 12, 10)
        val bank = AccountEntity(id = 1, name = "HDFC", type = AccountType.BANK, openingBalanceCents = 1_000_000L, last4 = "1234")
        val cash = AccountEntity(id = 2, name = "Cash", type = AccountType.CASH, openingBalanceCents = 50_000L)
        val card = AccountEntity(id = 3, name = "Card", type = AccountType.CREDIT_CARD, openingBalanceCents = 0L)

        val txs = listOf(
            // Real income
            TransactionEntity(id = 1, type = TransactionType.INCOME, amountCents = 500_000L, categoryId = LedgerCategory.SALARY.id, description = "Salary", dateEpochDay = day, accountId = 1),
            // Real expense on credit card
            TransactionEntity(id = 2, type = TransactionType.EXPENSE, amountCents = 120_000L, categoryId = LedgerCategory.DINING.id, description = "Dinner", dateEpochDay = day, accountId = 3),
            // Neutral transfer Bank -> Cash (group "t1")
            TransactionEntity(id = 3, type = TransactionType.EXPENSE, amountCents = 200_000L, categoryId = LedgerCategory.OTHER_EXPENSE.id, description = "Transfer to Cash", dateEpochDay = day, accountId = 1, transferGroupId = "t1"),
            TransactionEntity(id = 4, type = TransactionType.INCOME, amountCents = 200_000L, categoryId = LedgerCategory.OTHER_INCOME.id, description = "Transfer from HDFC", dateEpochDay = day, accountId = 2, transferGroupId = "t1")
        )

        val budgets = listOf(
            BudgetEntity(id = 1, categoryId = LedgerCategory.OTHER_EXPENSE.id, monthKey = "2026-12", limitCents = 100_000L)
        )

        val summary = LedgerCalculations.computeDashboardSummary(txs, budgets, emptyList(), emptyList(), "2026-12")
        assertEquals(500_000L, summary.monthIncomeCents)
        assertEquals(120_000L, summary.monthExpenseCents)
        assertEquals(2, summary.monthTransactionCount)

        val budgetProgress = LedgerCalculations.computeBudgetProgress(budgets, txs, "2026-12")
        assertEquals(0L, budgetProgress.first().spentCents)

        val safe = InsightsEngine.computeSafeToSpend(txs, emptyList(), emptyList(), "2026-12", todayEpochDay = day)
        assertEquals(380_000L, safe.poolRemainingCents)

        val balances = InsightsEngine.computeAccountBalances(listOf(bank, cash, card), txs)
        assertEquals(1_300_000L, balances.first { it.account.id == 1L }.balanceCents) // 10L + 5L - 2L
        assertEquals(250_000L, balances.first { it.account.id == 2L }.balanceCents)   // 0.5L + 2L
        assertEquals(-120_000L, balances.first { it.account.id == 3L }.balanceCents)  // -1.2L due

        val items = listOf(
            NetWorthItemEntity(id = 1, name = "FD", kind = NetWorthKind.ASSET, categoryLabel = "Fixed Deposit", valueCents = 500_000L),
            NetWorthItemEntity(id = 2, name = "Loan", kind = NetWorthKind.LIABILITY, categoryLabel = "Personal Loan", valueCents = 300_000L)
        )
        val nw = InsightsEngine.computeNetWorthSummary(balances, items)
        assertEquals(1_550_000L, nw.walletAssetsCents)
        assertEquals(120_000L, nw.walletLiabilitiesCents)
        assertEquals(2_050_000L, nw.totalAssetsCents)
        assertEquals(420_000L, nw.totalLiabilitiesCents)
        assertEquals(1_630_000L, nw.netWorthCents)
    }

    @Test
    fun parseDiagnosticsAndCustomIgnoreKeywords() {
        val rules = DefaultMerchantRules.starterRules
        val ignored = setOf("loan offer", "pre-approved")

        val parsed = BankAlertParser.parseWithDiagnostics(
            rawInput = "INR 320 debited from A/c XX9876 to Zomato via UPI",
            rules = rules,
            ignoredKeywords = ignored
        )
        assertTrue(parsed is AlertParseResult.Parsed)
        val p = parsed as AlertParseResult.Parsed
        assertEquals("9876", p.alert.accountLast4)
        assertEquals("zomato", p.matchedRuleKeyword)

        val spam = BankAlertParser.parseWithDiagnostics(
            rawInput = "Pre-approved loan offer of Rs. 5,00,000! Paid zero fee when you apply now.",
            rules = rules,
            ignoredKeywords = ignored
        )
        assertTrue(spam is AlertParseResult.Skipped)
        assertTrue((spam as AlertParseResult.Skipped).reason.contains("custom ignore", ignoreCase = true))

        val otp = BankAlertParser.parseWithDiagnostics(
            rawInput = "Your OTP for INR 999 payment is 112233. Do not share.",
            rules = rules,
            ignoredKeywords = ignored
        )
        assertTrue(otp is AlertParseResult.Skipped)
        assertTrue((otp as AlertParseResult.Skipped).reason.contains("OTP", ignoreCase = true))

        val shortMsg = BankAlertParser.parseWithDiagnostics("Hi", rules = rules)
        assertTrue(shortMsg is AlertParseResult.Skipped)

        val batch = BankAlertParser.parseBatch(
            """
            INR 150 paid to Swiggy via UPI

            Pre-approved loan offer Rs 500000 paid instantly
            """.trimIndent(),
            rules = rules,
            ignoredKeywords = ignored
        )
        assertEquals(1, batch.size)
    }

    @Test
    fun entrySourceProvenanceFilteringAndAutoApproveGuards() {
        assertEquals(EntrySource.MANUAL, EntrySource.infer(null, null))
        assertEquals(EntrySource.ALERT_REVIEWED, EntrySource.infer(null, "abc123fingerprint"))
        assertEquals(EntrySource.TRANSFER, EntrySource.infer("grp-1", null))
        assertEquals(EntrySource.TRANSFER, EntrySource.infer("grp-1", "abc123"))

        // Auto-approve stays strictly off by default and never auto-posts duplicates
        assertFalse(LedgerRepository.shouldAutoApprove(allowAutoApprove = false, isPossibleDuplicate = false))
        assertFalse(LedgerRepository.shouldAutoApprove(allowAutoApprove = false, isPossibleDuplicate = true))
        assertFalse(LedgerRepository.shouldAutoApprove(allowAutoApprove = true, isPossibleDuplicate = true))
        assertTrue(LedgerRepository.shouldAutoApprove(allowAutoApprove = true, isPossibleDuplicate = false))

        val accounts = listOf(
            AccountEntity(id = 10L, name = "HDFC", type = AccountType.BANK, last4 = "1234"),
            AccountEntity(id = 20L, name = "ICICI", type = AccountType.CREDIT_CARD, last4 = "9876")
        )
        assertEquals(10L, LedgerRepository.resolveAccountIdByLast4("1234", accounts))
        assertEquals(20L, LedgerRepository.resolveAccountIdByLast4("XX9876", accounts))
        assertNull(LedgerRepository.resolveAccountIdByLast4("5555", accounts))
        assertEquals("UPI · ••1234 · Messages", LedgerRepository.buildAlertNote("UPI", "1234", "Messages"))

        val day = LedgerDate.toEpochDay(2026, 12, 30)
        val txs = listOf(
            TransactionEntity(id = 1, type = TransactionType.EXPENSE, amountCents = 1000L, categoryId = LedgerCategory.DINING.id, description = "Tea", dateEpochDay = day, entrySource = EntrySource.MANUAL),
            TransactionEntity(id = 2, type = TransactionType.EXPENSE, amountCents = 2000L, categoryId = LedgerCategory.DINING.id, description = "Swiggy", dateEpochDay = day, alertFingerprint = "fp1", entrySource = EntrySource.ALERT_REVIEWED),
            TransactionEntity(id = 3, type = TransactionType.INCOME, amountCents = 3000L, categoryId = LedgerCategory.REFUND.id, description = "Cashback", dateEpochDay = day, alertFingerprint = "fp2", entrySource = EntrySource.ALERT_AUTO),
            TransactionEntity(id = 4, type = TransactionType.EXPENSE, amountCents = 4000L, categoryId = LedgerCategory.OTHER_EXPENSE.id, description = "Transfer to Cash", dateEpochDay = day, transferGroupId = "tg1", entrySource = EntrySource.TRANSFER)
        )

        val manualOnly = LedgerCalculations.filterAndGroupTransactions(txs, "", TransactionFilter.ALL, null, TransactionSourceFilter.MANUAL, day)
        assertEquals(listOf(1L), manualOnly.flatMap { it.transactions }.map { it.id })

        val alertOnly = LedgerCalculations.filterAndGroupTransactions(txs, "", TransactionFilter.ALL, null, TransactionSourceFilter.ALERT, day)
        assertEquals(listOf(2L), alertOnly.flatMap { it.transactions }.map { it.id })

        val autoOnly = LedgerCalculations.filterAndGroupTransactions(txs, "", TransactionFilter.ALL, null, TransactionSourceFilter.AUTO, day)
        assertEquals(listOf(3L), autoOnly.flatMap { it.transactions }.map { it.id })

        val transferOnly = LedgerCalculations.filterAndGroupTransactions(txs, "", TransactionFilter.ALL, null, TransactionSourceFilter.TRANSFER, day)
        assertEquals(listOf(4L), transferOnly.flatMap { it.transactions }.map { it.id })

        // Searching by source badge label matches too
        val searchAuto = LedgerCalculations.filterAndGroupTransactions(txs, "auto", TransactionFilter.ALL, null, TransactionSourceFilter.ALL, day)
        assertEquals(listOf(3L), searchAuto.flatMap { it.transactions }.map { it.id })
    }

    @Test
    fun vaultPinManagerHashesVerifiesAndEnforcesCooldowns() {
        assertFalse(VaultPinManager.isValidPinFormat("123"))
        assertFalse(VaultPinManager.isValidPinFormat("1234567"))
        assertFalse(VaultPinManager.isValidPinFormat("12a4"))
        assertTrue(VaultPinManager.isValidPinFormat("1234"))
        assertTrue(VaultPinManager.isValidPinFormat("849201"))

        val hashed = VaultPinManager.hashPin("4829")
        assertTrue(hashed.hashHex.isNotBlank())
        assertTrue(hashed.saltHex.isNotBlank())
        assertFalse(hashed.hashHex.contains("4829"))
        assertTrue(VaultPinManager.verifyPin("4829", hashed.hashHex, hashed.saltHex))
        assertFalse(VaultPinManager.verifyPin("4828", hashed.hashHex, hashed.saltHex))
        assertFalse(VaultPinManager.verifyPin("4829", "invalidhex", hashed.saltHex))
        assertFalse(VaultPinManager.verifyPin("4829", null, null))

        // Different random salts produce different hashes for the same PIN
        val hashed2 = VaultPinManager.hashPin("4829")
        assertFalse(hashed.hashHex == hashed2.hashHex)

        assertEquals(0, VaultPinManager.cooldownSecondsForFailures(4))
        assertEquals(15, VaultPinManager.cooldownSecondsForFailures(5))
        assertEquals(30, VaultPinManager.cooldownSecondsForFailures(6))
        assertEquals(60, VaultPinManager.cooldownSecondsForFailures(7))
        assertEquals(60, VaultPinManager.cooldownSecondsForFailures(12))
    }

    @Test
    fun flagshipInsightsRunwayMerchantsTrendStoryAndExactPaycheckSplit() {
        val day1 = LedgerDate.toEpochDay(2026, 12, 1)
        val day5 = LedgerDate.toEpochDay(2026, 12, 5)
        val day10 = LedgerDate.toEpochDay(2026, 12, 10)
        val bank = AccountEntity(id = 1L, name = "HDFC", type = AccountType.BANK, openingBalanceCents = 0L)
        val card = AccountEntity(id = 2L, name = "Card", type = AccountType.CREDIT_CARD, openingBalanceCents = 0L)

        val txs = listOf(
            TransactionEntity(id = 1L, type = TransactionType.INCOME, amountCents = 1_000_000L, categoryId = LedgerCategory.SALARY.id, description = "Acme Corp", dateEpochDay = day1, accountId = 1L),
            TransactionEntity(id = 2L, type = TransactionType.EXPENSE, amountCents = 50_000L, categoryId = LedgerCategory.DINING.id, description = "Blue Tokai", dateEpochDay = day5, accountId = 1L),
            TransactionEntity(id = 3L, type = TransactionType.EXPENSE, amountCents = 100_000L, categoryId = LedgerCategory.DINING.id, description = "Blue Tokai", dateEpochDay = day10, accountId = 1L),
            TransactionEntity(id = 4L, type = TransactionType.EXPENSE, amountCents = 50_000L, categoryId = LedgerCategory.GROCERIES.id, description = "FreshMart", dateEpochDay = day10, accountId = 2L),
            // Transfers must not appear in recent merchants or burn
            TransactionEntity(id = 5L, type = TransactionType.EXPENSE, amountCents = 200_000L, categoryId = LedgerCategory.OTHER_EXPENSE.id, description = "Transfer to Wallet", dateEpochDay = day10, accountId = 1L, transferGroupId = "tx1", entrySource = EntrySource.TRANSFER)
        )

        val balances = InsightsEngine.computeAccountBalances(listOf(bank, card), txs)
        val recurring = listOf(
            RecurringItemEntity(id = 1L, title = "Internet", type = TransactionType.EXPENSE, amountCents = 10_000L, categoryId = LedgerCategory.UTILITIES.id, frequency = RecurringFrequency.MONTHLY, nextDueEpochDay = day10 + 3L),
            RecurringItemEntity(id = 2L, title = "Annual Domain", type = TransactionType.EXPENSE, amountCents = 99_900L, categoryId = LedgerCategory.UTILITIES.id, frequency = RecurringFrequency.YEARLY, nextDueEpochDay = day10 + 40L)
        )

        val runway = FlagshipInsights.computeCashRunwayAndBills(txs, balances, recurring, todayEpochDay = day10)
        assertTrue(runway.isAvailable)
        assertEquals(650_000L, runway.liquidCashCents) // HDFC: 10L - 0.5L - 1L - 2L transfer = 6.5L
        assertEquals(10_000L, runway.upcomingBills14dCents)
        assertEquals(1, runway.upcomingBills.size)
        assertEquals("In 3d", runway.upcomingBills.first().dueLabel)
        assertNotNull(runway.runwayDays)

        val merchants = FlagshipInsights.computeRecentMerchants(txs, limit = 5)
        assertFalse(merchants.any { it.merchant.contains("Transfer") })
        assertEquals("Blue Tokai", merchants.first().merchant)
        assertEquals(2, merchants.first().useCount)
        assertEquals(100_000L, merchants.first().lastAmountCents)

        val nwSummary = InsightsEngine.computeNetWorthSummary(balances, emptyList())
        val trend = FlagshipInsights.computeNetWorthTrend(txs, nwSummary.netWorthCents, "2026-12")
        assertEquals(6, trend.size)
        assertEquals(nwSummary.netWorthCents, trend.last().netWorthCents)

        val story = FlagshipInsights.computeMonthlyStory(
            transactions = txs,
            budgets = emptyList(),
            recurringItems = recurring,
            netWorthSummary = nwSummary,
            runway = runway,
            monthKey = "2026-12",
            todayEpochDay = day10
        )
        assertTrue(story.hasData)
        assertEquals(1_000_000L, story.incomeCents)
        assertEquals(200_000L, story.expenseCents)
        assertEquals(80, story.savingsRatePercent)
        assertEquals("Blue Tokai", story.topMerchantName)
        assertEquals(150_000L, story.topMerchantCents)

        // Exact integer-cent split with zero rounding drift on awkward odd amount (10,001 cents)
        val splits = FlagshipInsights.computePaycheckSplits(
            totalAmountCents = 10_001L,
            buckets = listOf(
                PaycheckBucketInput(id = "g1", label = "Goal 1", percent = 33, goalId = 1L),
                PaycheckBucketInput(id = "g2", label = "Goal 2", percent = 33, goalId = 2L),
                PaycheckBucketInput(id = "live", label = "Living", percent = 34)
            )
        )
        assertEquals(3, splits.size)
        assertEquals(10_001L, splits.sumOf { it.amountCents })
    }

    @Test
    fun securityHealthEvaluatorAndFinancialNotificationFilter() {
        val now = 1_767_120_000_000L
        val oneDay = 86_400_000L

        // Default prefs on biometric-capable device: isolation + safe review pass (2/5)
        val baseline = SecurityHealthEvaluator.evaluate(
            prefs = UserPreferences(),
            biometricAvailableOnDevice = true,
            nowMillis = now
        )
        assertEquals(2, baseline.passedCount)
        assertEquals(5, baseline.totalCount)
        assertEquals("Needs Attention", baseline.gradeLabel)
        assertTrue(baseline.checks.first { it.id == "vault_pin" }.action == SecurityCheckAction.SETUP_PIN)
        assertTrue(baseline.checks.first { it.id == "backup" }.action == SecurityCheckAction.EXPORT_BACKUP)

        // Fully hardened vault with fresh backup -> 5/5 Vault Fortress
        val fortress = SecurityHealthEvaluator.evaluate(
            prefs = UserPreferences(
                vaultPinHash = "abcd",
                vaultPinSalt = "1234",
                vaultBiometricEnabled = true,
                autoApproveAlertsEnabled = false,
                lastBackupExportedAtMillis = now - (5L * oneDay)
            ),
            biometricAvailableOnDevice = true,
            nowMillis = now
        )
        assertEquals(5, fortress.passedCount)
        assertEquals("Vault Fortress", fortress.gradeLabel)
        assertTrue(fortress.checks.all { it.passed })

        // Stale backup (>30 days) and auto-approve on -> 3/5
        val stale = SecurityHealthEvaluator.evaluate(
            prefs = UserPreferences(
                vaultPinHash = "abcd",
                vaultPinSalt = "1234",
                vaultBiometricEnabled = false,
                autoApproveAlertsEnabled = true,
                lastBackupExportedAtMillis = now - (45L * oneDay)
            ),
            biometricAvailableOnDevice = false, // Bio check passes automatically when unsupported
            nowMillis = now
        )
        assertEquals(3, stale.passedCount)
        assertEquals(SecurityCheckAction.EXPORT_BACKUP, stale.checks.first { it.id == "backup" }.action)
        assertEquals(SecurityCheckAction.REVIEW_AUTO_APPROVE, stale.checks.first { it.id == "safe_review" }.action)

        // Relative time formatting
        assertEquals("Never", SecurityHealthEvaluator.formatRelativeTime(0L, now))
        assertEquals("Just now", SecurityHealthEvaluator.formatRelativeTime(now - 20_000L, now))
        assertEquals("5m ago", SecurityHealthEvaluator.formatRelativeTime(now - 300_000L, now))
        assertEquals("3h ago", SecurityHealthEvaluator.formatRelativeTime(now - 3 * 3_600_000L, now))
        assertEquals("Yesterday", SecurityHealthEvaluator.formatRelativeTime(now - 30 * 3_600_000L, now))
        assertEquals("4d ago", SecurityHealthEvaluator.formatRelativeTime(now - 4 * oneDay, now))

        // Expanded global financial notification signal pre-filter
        assertTrue(CofferNotificationListenerService.looksLikeFinancialNotification("$42.50 charged at Coffee House"))
        assertTrue(CofferNotificationListenerService.looksLikeFinancialNotification("NEFT transfer of 15000 completed"))
        assertTrue(CofferNotificationListenerService.looksLikeFinancialNotification("€19.99 received from Alice"))
        assertTrue(CofferNotificationListenerService.looksLikeFinancialNotification("AED 120 withdrawn via ATM"))
        assertFalse(CofferNotificationListenerService.looksLikeFinancialNotification("Hey! Are we meeting at 6pm?"))
        assertFalse(CofferNotificationListenerService.looksLikeFinancialNotification("Ok"))
    }
}
