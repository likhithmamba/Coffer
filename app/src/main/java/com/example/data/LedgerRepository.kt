package com.example.data

import android.content.ContentResolver
import android.net.Uri
import androidx.room.withTransaction
import com.example.alerts.BankAlertParser
import com.example.alerts.ParsedBankAlert
import com.example.alerts.RuleMatcher
import com.example.security.VaultBackupCodec
import com.example.security.VaultCrypto
import com.example.security.VaultSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.UUID

class LedgerRepository(
    private val database: LedgerDatabase
) {
    private val dao: LedgerDao = database.ledgerDao()

    val transactions: Flow<List<TransactionEntity>> = dao.observeTransactions()
    val budgets: Flow<List<BudgetEntity>> = dao.observeBudgets()
    val goals: Flow<List<SavingsGoalEntity>> = dao.observeGoals()
    val recurringItems: Flow<List<RecurringItemEntity>> = dao.observeRecurringItems()
    val ious: Flow<List<IouEntity>> = dao.observeIous()
    val accounts: Flow<List<AccountEntity>> = dao.observeAccounts()
    val merchantRules: Flow<List<MerchantRuleEntity>> = dao.observeMerchantRules()
    val pendingAlerts: Flow<List<PendingAlertEntity>> = dao.observePendingAlerts()
    val netWorthItems: Flow<List<NetWorthItemEntity>> = dao.observeNetWorthItems()

    suspend fun ensureDefaultRulesSeeded() {
        val existing = dao.getAllMerchantRulesOnce()
        if (existing.isEmpty()) {
            dao.insertMerchantRulesIgnore(DefaultMerchantRules.starterRules)
        }
    }

    suspend fun saveTransaction(entity: TransactionEntity): Long =
        if (entity.id == 0L) {
            dao.insertTransaction(entity)
        } else {
            dao.updateTransaction(entity)
            entity.id
        }

    suspend fun deleteTransaction(entity: TransactionEntity) = dao.deleteTransaction(entity)

    suspend fun restoreTransaction(entity: TransactionEntity) = dao.insertTransaction(entity)

    suspend fun recordTransfer(
        fromAccount: AccountEntity,
        toAccount: AccountEntity,
        amountCents: Long,
        dateEpochDay: Long,
        notes: String
    ) {
        val groupId = UUID.randomUUID().toString()
        database.withTransaction {
            dao.insertTransaction(
                TransactionEntity(
                    type = TransactionType.EXPENSE,
                    amountCents = amountCents,
                    categoryId = LedgerCategory.OTHER_EXPENSE.id,
                    description = "Transfer to ${toAccount.name}",
                    notes = notes,
                    dateEpochDay = dateEpochDay,
                    accountId = fromAccount.id,
                    transferGroupId = groupId,
                    entrySource = EntrySource.TRANSFER
                )
            )
            dao.insertTransaction(
                TransactionEntity(
                    type = TransactionType.INCOME,
                    amountCents = amountCents,
                    categoryId = LedgerCategory.OTHER_INCOME.id,
                    description = "Transfer from ${fromAccount.name}",
                    notes = notes,
                    dateEpochDay = dateEpochDay,
                    accountId = toAccount.id,
                    transferGroupId = groupId,
                    entrySource = EntrySource.TRANSFER
                )
            )
        }
    }

    suspend fun saveBudget(entity: BudgetEntity): Long = dao.upsertBudget(entity)
    suspend fun deleteBudget(entity: BudgetEntity) = dao.deleteBudget(entity)

    suspend fun saveGoal(entity: SavingsGoalEntity): Long = dao.upsertGoal(entity)
    suspend fun deleteGoal(entity: SavingsGoalEntity) = dao.deleteGoal(entity)

    suspend fun contributeToGoal(
        goal: SavingsGoalEntity,
        amountCents: Long,
        alsoLogExpense: Boolean
    ) {
        val updatedGoal = goal.copy(savedCents = (goal.savedCents + amountCents).coerceAtLeast(0L))
        dao.upsertGoal(updatedGoal)
        if (alsoLogExpense && amountCents > 0L) {
            dao.insertTransaction(
                TransactionEntity(
                    type = TransactionType.EXPENSE,
                    amountCents = amountCents,
                    categoryId = LedgerCategory.SAVINGS.id,
                    description = "Contribution · ${goal.name}",
                    notes = "Added toward savings goal",
                    dateEpochDay = LedgerDate.todayEpochDay()
                )
            )
        }
    }

    suspend fun commitPaycheckSplit(
        totalAmountCents: Long,
        sourceTitle: String,
        accountId: Long?,
        goalAllocations: List<Pair<SavingsGoalEntity, Long>>,
        dateEpochDay: Long = LedgerDate.todayEpochDay()
    ) {
        database.withTransaction {
            val summaryNote = if (goalAllocations.isNotEmpty()) {
                "Split across ${goalAllocations.size} goal(s)"
            } else {
                "Allocated via Paycheck Splitter"
            }
            dao.insertTransaction(
                TransactionEntity(
                    type = TransactionType.INCOME,
                    amountCents = totalAmountCents,
                    categoryId = LedgerCategory.SALARY.id,
                    description = sourceTitle.trim().ifBlank { "Paycheck" },
                    notes = summaryNote,
                    dateEpochDay = dateEpochDay,
                    accountId = accountId,
                    entrySource = EntrySource.MANUAL
                )
            )
            for ((goal, amount) in goalAllocations) {
                if (amount > 0L) {
                    dao.upsertGoal(goal.copy(savedCents = (goal.savedCents + amount).coerceAtLeast(0L)))
                }
            }
        }
    }

    suspend fun saveRecurringItem(entity: RecurringItemEntity): Long = dao.upsertRecurringItem(entity)
    suspend fun deleteRecurringItem(entity: RecurringItemEntity) = dao.deleteRecurringItem(entity)

    suspend fun logRecurringNow(item: RecurringItemEntity, logDateEpochDay: Long = item.nextDueEpochDay) {
        dao.insertTransaction(
            TransactionEntity(
                type = item.type,
                amountCents = item.amountCents,
                categoryId = item.categoryId,
                description = item.title,
                notes = item.notes,
                dateEpochDay = logDateEpochDay,
                isRecurring = true,
                recurringRuleId = item.id
            )
        )
        val nextDue = LedgerDate.advanceByFrequency(item.nextDueEpochDay, item.frequency)
        dao.updateRecurringItem(item.copy(nextDueEpochDay = nextDue))
    }

    suspend fun saveIou(entity: IouEntity): Long = dao.upsertIou(entity)
    suspend fun deleteIou(entity: IouEntity) = dao.deleteIou(entity)

    suspend fun settleIou(item: IouEntity, alsoLogTransaction: Boolean) {
        val today = LedgerDate.todayEpochDay()
        dao.updateIou(item.copy(isSettled = true, settledEpochDay = today))
        if (alsoLogTransaction) {
            val isRepaymentIn = item.direction == IouDirection.OWED_TO_ME
            dao.insertTransaction(
                TransactionEntity(
                    type = if (isRepaymentIn) TransactionType.INCOME else TransactionType.EXPENSE,
                    amountCents = item.amountCents,
                    categoryId = if (isRepaymentIn) LedgerCategory.REFUND.id else LedgerCategory.OTHER_EXPENSE.id,
                    description = if (isRepaymentIn) "Settled from ${item.personName}" else "Paid back ${item.personName}",
                    notes = item.description,
                    dateEpochDay = today
                )
            )
        }
    }

    suspend fun reopenIou(item: IouEntity) {
        dao.updateIou(item.copy(isSettled = false, settledEpochDay = null))
    }

    // Accounts / Wallets
    suspend fun saveAccount(entity: AccountEntity): Long = dao.upsertAccount(entity)
    suspend fun deleteAccount(entity: AccountEntity) = dao.deleteAccount(entity)

    // Merchant Rules
    suspend fun saveMerchantRule(entity: MerchantRuleEntity): Long =
        dao.upsertMerchantRule(entity.copy(keyword = entity.keyword.trim().lowercase(Locale.US)))

    suspend fun deleteMerchantRule(entity: MerchantRuleEntity) = dao.deleteMerchantRule(entity)

    // Net Worth Assets & Liabilities
    suspend fun saveNetWorthItem(entity: NetWorthItemEntity): Long = dao.upsertNetWorthItem(entity)
    suspend fun deleteNetWorthItem(entity: NetWorthItemEntity) = dao.deleteNetWorthItem(entity)

    // Smart Alert Parsing & Review Inbox
    suspend fun ingestAlertText(
        rawBlob: String,
        sourceApp: String = "Smart Paste",
        ignoredKeywords: Set<String> = emptySet()
    ): Int {
        val rules = dao.getAllMerchantRulesOnce()
        val parsedList = BankAlertParser.parseBatch(
            rawBlob = rawBlob,
            sourceApp = sourceApp,
            rules = rules,
            ignoredKeywords = ignoredKeywords
        )
        var added = 0
        for (parsed in parsedList) {
            enqueueParsedAlert(parsed)
            added++
        }
        return added
    }

    suspend fun enqueueParsedAlert(parsed: ParsedBankAlert): Long {
        val txHashMatches = dao.countTransactionsWithFingerprint(parsed.fingerprintHash)
        val alertHashMatches = dao.countAlertsWithFingerprint(parsed.fingerprintHash)
        val exactSameDayAmount = dao.countTransactionsMatching(
            day = parsed.detectedEpochDay,
            type = parsed.type,
            amountCents = parsed.amountCents
        )
        val isPossibleDup = txHashMatches > 0 || alertHashMatches > 0 || exactSameDayAmount > 0

        return dao.insertPendingAlert(
            PendingAlertEntity(
                rawText = parsed.rawText,
                sourceApp = parsed.sourceApp,
                merchant = parsed.merchant,
                amountCents = parsed.amountCents,
                type = parsed.type,
                accountLast4 = parsed.accountLast4,
                channel = parsed.channel,
                suggestedCategoryId = parsed.suggestedCategoryId,
                fingerprintHash = parsed.fingerprintHash,
                detectedEpochDay = parsed.detectedEpochDay,
                status = AlertStatus.PENDING,
                isPossibleDuplicate = isPossibleDup
            )
        )
    }

    suspend fun processIncomingAlert(
        parsed: ParsedBankAlert,
        allowAutoApprove: Boolean,
        rules: List<MerchantRuleEntity> = emptyList()
    ): Boolean {
        val txHashMatches = dao.countTransactionsWithFingerprint(parsed.fingerprintHash)
        val alertHashMatches = dao.countAlertsWithFingerprint(parsed.fingerprintHash)
        val exactSameDayAmount = dao.countTransactionsMatching(
            day = parsed.detectedEpochDay,
            type = parsed.type,
            amountCents = parsed.amountCents
        )
        val isPossibleDup = txHashMatches > 0 || alertHashMatches > 0 || exactSameDayAmount > 0

        if (shouldAutoApprove(allowAutoApprove, isPossibleDup)) {
            val matchedAccountId = resolveAccountIdByLast4(parsed.accountLast4, dao.getAllAccountsOnce())
            val channelNote = buildAlertNote(parsed.channel, parsed.accountLast4, parsed.sourceApp)
            val matchedRule = if (rules.isNotEmpty()) {
                RuleMatcher.matchRule(parsed.rawText, parsed.type, rules)
            } else null

            database.withTransaction {
                dao.insertTransaction(
                    TransactionEntity(
                        type = parsed.type,
                        amountCents = parsed.amountCents,
                        categoryId = parsed.suggestedCategoryId,
                        description = parsed.merchant,
                        notes = channelNote,
                        dateEpochDay = parsed.detectedEpochDay,
                        accountId = matchedAccountId,
                        alertFingerprint = parsed.fingerprintHash,
                        entrySource = EntrySource.ALERT_AUTO
                    )
                )
                dao.insertPendingAlert(
                    PendingAlertEntity(
                        rawText = parsed.rawText,
                        sourceApp = parsed.sourceApp,
                        merchant = parsed.merchant,
                        amountCents = parsed.amountCents,
                        type = parsed.type,
                        accountLast4 = parsed.accountLast4,
                        channel = parsed.channel,
                        suggestedCategoryId = parsed.suggestedCategoryId,
                        fingerprintHash = parsed.fingerprintHash,
                        detectedEpochDay = parsed.detectedEpochDay,
                        status = AlertStatus.APPROVED,
                        isPossibleDuplicate = false
                    )
                )
                if (matchedRule != null && matchedRule.id > 0L) {
                    dao.incrementRuleHit(matchedRule.id)
                }
            }
            return true
        }

        dao.insertPendingAlert(
            PendingAlertEntity(
                rawText = parsed.rawText,
                sourceApp = parsed.sourceApp,
                merchant = parsed.merchant,
                amountCents = parsed.amountCents,
                type = parsed.type,
                accountLast4 = parsed.accountLast4,
                channel = parsed.channel,
                suggestedCategoryId = parsed.suggestedCategoryId,
                fingerprintHash = parsed.fingerprintHash,
                detectedEpochDay = parsed.detectedEpochDay,
                status = AlertStatus.PENDING,
                isPossibleDuplicate = isPossibleDup
            )
        )
        return false
    }

    suspend fun approveAlert(
        alert: PendingAlertEntity,
        categoryId: String,
        accountId: Long?,
        learnMerchantRule: Boolean
    ) {
        database.withTransaction {
            val channelNote = buildAlertNote(alert.channel, alert.accountLast4, alert.sourceApp)
            dao.insertTransaction(
                TransactionEntity(
                    type = alert.type,
                    amountCents = alert.amountCents,
                    categoryId = categoryId,
                    description = alert.merchant,
                    notes = channelNote,
                    dateEpochDay = alert.detectedEpochDay,
                    accountId = accountId,
                    alertFingerprint = alert.fingerprintHash,
                    entrySource = EntrySource.ALERT_REVIEWED
                )
            )
            dao.updatePendingAlert(alert.copy(status = AlertStatus.APPROVED))
            if (learnMerchantRule && alert.merchant.length >= 3) {
                val kw = alert.merchant.trim().lowercase(Locale.US).take(24)
                dao.upsertMerchantRule(
                    MerchantRuleEntity(
                        keyword = kw,
                        categoryId = categoryId,
                        type = alert.type,
                        isEnabled = true,
                        hitCount = 1
                    )
                )
            }
        }
    }

    suspend fun ignoreAlert(alert: PendingAlertEntity) {
        dao.updatePendingAlert(alert.copy(status = AlertStatus.IGNORED))
    }

    suspend fun deleteAlert(alert: PendingAlertEntity) {
        dao.deletePendingAlert(alert)
    }

    // CSV Export
    suspend fun exportTransactionsCsv(
        contentResolver: ContentResolver,
        uri: Uri,
        currency: CurrencyOption
    ): Int = withContext(Dispatchers.IO) {
        val rows = dao.getAllTransactionsOnce()
        val csv = buildCsvContent(rows, currency)
        val stream = contentResolver.openOutputStream(uri)
            ?: throw IllegalStateException("Unable to open output stream for selected file")
        stream.bufferedWriter(Charsets.UTF_8).use { it.write(csv) }
        rows.size
    }

    // AES-256-GCM Encrypted Offline Vault Backup & Restore
    suspend fun exportEncryptedVault(
        contentResolver: ContentResolver,
        uri: Uri,
        passphrase: String
    ): Int = withContext(Dispatchers.IO) {
        val snapshot = VaultSnapshot(
            transactions = dao.getAllTransactionsOnce(),
            budgets = dao.getAllBudgetsOnce(),
            goals = dao.getAllGoalsOnce(),
            recurringItems = dao.getAllRecurringOnce(),
            ious = dao.getAllIousOnce(),
            accounts = dao.getAllAccountsOnce(),
            merchantRules = dao.getAllMerchantRulesOnce(),
            alerts = dao.getAllAlertsOnce(),
            netWorthItems = dao.getAllNetWorthOnce()
        )
        val plainJson = VaultBackupCodec.encode(snapshot)
        val encrypted = VaultCrypto.encrypt(plainJson, passphrase)
        val stream = contentResolver.openOutputStream(uri)
            ?: throw IllegalStateException("Unable to open output file")
        stream.bufferedWriter(Charsets.UTF_8).use { it.write(encrypted) }
        snapshot.totalRecordCount
    }

    suspend fun importEncryptedVault(
        contentResolver: ContentResolver,
        uri: Uri,
        passphrase: String
    ): Int = withContext(Dispatchers.IO) {
        val stream = contentResolver.openInputStream(uri)
            ?: throw IllegalStateException("Unable to read selected backup")
        val content = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        require(content.length <= 20_000_000) { "Backup file is too large" }

        // Authenticate and validate completely BEFORE modifying Room database
        val plainJson = VaultCrypto.decrypt(content, passphrase)
        val snapshot = VaultBackupCodec.decode(plainJson)

        database.withTransaction {
            dao.deleteAllTransactions()
            dao.deleteAllBudgets()
            dao.deleteAllGoals()
            dao.deleteAllRecurring()
            dao.deleteAllIous()
            dao.deleteAllAccounts()
            dao.deleteAllMerchantRules()
            dao.deleteAllAlerts()
            dao.deleteAllNetWorth()

            snapshot.accounts.forEach { dao.upsertAccount(it) }
            snapshot.merchantRules.forEach { dao.upsertMerchantRule(it) }
            snapshot.budgets.forEach { dao.upsertBudget(it) }
            snapshot.goals.forEach { dao.upsertGoal(it) }
            snapshot.recurringItems.forEach { dao.upsertRecurringItem(it) }
            snapshot.ious.forEach { dao.upsertIou(it) }
            snapshot.transactions.forEach { dao.insertTransaction(it) }
            snapshot.alerts.forEach { dao.insertPendingAlert(it) }
            snapshot.netWorthItems.forEach { dao.upsertNetWorthItem(it) }
        }
        snapshot.totalRecordCount
    }

    companion object {
        fun shouldAutoApprove(allowAutoApprove: Boolean, isPossibleDuplicate: Boolean): Boolean =
            allowAutoApprove && !isPossibleDuplicate

        fun resolveAccountIdByLast4(last4: String?, accounts: List<AccountEntity>): Long? {
            val digits = last4?.filter { it.isDigit() }?.takeLast(4).orEmpty()
            if (digits.length != 4) return null
            return accounts.firstOrNull { it.last4?.filter { c -> c.isDigit() }?.takeLast(4) == digits }?.id
        }

        fun buildAlertNote(channel: String?, accountLast4: String?, sourceApp: String): String =
            listOfNotNull(
                channel?.takeIf { it.isNotBlank() },
                accountLast4?.takeIf { it.isNotBlank() }?.let { "••$it" },
                sourceApp.takeIf { it.isNotBlank() }
            ).joinToString(" · ")

        fun buildCsvContent(
            transactions: List<TransactionEntity>,
            currency: CurrencyOption
        ): String {
            val sb = StringBuilder()
            sb.appendLine("Date,Type,Category,Description,Amount (${currency.code}),Recurring,Receipt,Notes")
            for (tx in transactions) {
                val category = LedgerCategory.byId(tx.categoryId).label
                val signedCents = if (tx.type == TransactionType.INCOME) tx.amountCents else -tx.amountCents
                sb.append(escapeCsv(LedgerDate.formatIsoDate(tx.dateEpochDay))).append(',')
                sb.append(escapeCsv(tx.type.label)).append(',')
                sb.append(escapeCsv(category)).append(',')
                sb.append(escapeCsv(tx.description)).append(',')
                sb.append(escapeCsv(MoneyFormat.toCsvDecimal(signedCents))).append(',')
                sb.append(if (tx.isRecurring) "Yes" else "No").append(',')
                sb.append(if (!tx.receiptPath.isNullOrBlank()) "Yes" else "No").append(',')
                sb.append(escapeCsv(tx.notes))
                sb.append('\n')
            }
            return sb.toString()
        }

        fun escapeCsv(value: String): String {
            val needsQuoting = value.contains(',') ||
                value.contains('"') ||
                value.contains('\n') ||
                value.contains('\r')
            return if (needsQuoting) "\"${value.replace("\"", "\"\"")}\"" else value
        }
    }
}
