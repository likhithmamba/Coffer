package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LedgerDao {
    // Transactions
    @Query("SELECT * FROM transactions ORDER BY dateEpochDay DESC, createdAtMillis DESC, id DESC")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY dateEpochDay DESC, createdAtMillis DESC, id DESC")
    suspend fun getAllTransactionsOnce(): List<TransactionEntity>

    @Query("SELECT COUNT(*) FROM transactions WHERE alertFingerprint = :hash")
    suspend fun countTransactionsWithFingerprint(hash: String): Int

    @Query("SELECT COUNT(*) FROM transactions WHERE dateEpochDay = :day AND type = :type AND amountCents = :amountCents")
    suspend fun countTransactionsMatching(day: Long, type: TransactionType, amountCents: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(entity: TransactionEntity): Long

    @Update
    suspend fun updateTransaction(entity: TransactionEntity)

    @Delete
    suspend fun deleteTransaction(entity: TransactionEntity)

    @Query("DELETE FROM transactions")
    suspend fun deleteAllTransactions()

    // Budgets
    @Query("SELECT * FROM budgets ORDER BY monthKey DESC, categoryId ASC")
    fun observeBudgets(): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets")
    suspend fun getAllBudgetsOnce(): List<BudgetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudget(entity: BudgetEntity): Long

    @Delete
    suspend fun deleteBudget(entity: BudgetEntity)

    @Query("DELETE FROM budgets")
    suspend fun deleteAllBudgets()

    // Savings Goals
    @Query("SELECT * FROM savings_goals ORDER BY createdAtMillis DESC, id DESC")
    fun observeGoals(): Flow<List<SavingsGoalEntity>>

    @Query("SELECT * FROM savings_goals")
    suspend fun getAllGoalsOnce(): List<SavingsGoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGoal(entity: SavingsGoalEntity): Long

    @Delete
    suspend fun deleteGoal(entity: SavingsGoalEntity)

    @Query("DELETE FROM savings_goals")
    suspend fun deleteAllGoals()

    // Recurring Items
    @Query("SELECT * FROM recurring_items ORDER BY isActive DESC, nextDueEpochDay ASC, id ASC")
    fun observeRecurringItems(): Flow<List<RecurringItemEntity>>

    @Query("SELECT * FROM recurring_items")
    suspend fun getAllRecurringOnce(): List<RecurringItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecurringItem(entity: RecurringItemEntity): Long

    @Update
    suspend fun updateRecurringItem(entity: RecurringItemEntity)

    @Delete
    suspend fun deleteRecurringItem(entity: RecurringItemEntity)

    @Query("DELETE FROM recurring_items")
    suspend fun deleteAllRecurring()

    // IOUs & Splits
    @Query("SELECT * FROM ious ORDER BY isSettled ASC, createdEpochDay DESC, id DESC")
    fun observeIous(): Flow<List<IouEntity>>

    @Query("SELECT * FROM ious")
    suspend fun getAllIousOnce(): List<IouEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIou(entity: IouEntity): Long

    @Update
    suspend fun updateIou(entity: IouEntity)

    @Delete
    suspend fun deleteIou(entity: IouEntity)

    @Query("DELETE FROM ious")
    suspend fun deleteAllIous()

    // Accounts / Wallets
    @Query("SELECT * FROM accounts ORDER BY createdAtMillis ASC, id ASC")
    fun observeAccounts(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts")
    suspend fun getAllAccountsOnce(): List<AccountEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccount(entity: AccountEntity): Long

    @Delete
    suspend fun deleteAccount(entity: AccountEntity)

    @Query("DELETE FROM accounts")
    suspend fun deleteAllAccounts()

    // Merchant Auto-Categorization Rules
    @Query("SELECT * FROM merchant_rules ORDER BY hitCount DESC, keyword ASC")
    fun observeMerchantRules(): Flow<List<MerchantRuleEntity>>

    @Query("SELECT * FROM merchant_rules")
    suspend fun getAllMerchantRulesOnce(): List<MerchantRuleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMerchantRule(entity: MerchantRuleEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMerchantRulesIgnore(entities: List<MerchantRuleEntity>)

    @Delete
    suspend fun deleteMerchantRule(entity: MerchantRuleEntity)

    @Query("UPDATE merchant_rules SET hitCount = hitCount + 1 WHERE id = :id")
    suspend fun incrementRuleHit(id: Long)

    @Query("DELETE FROM merchant_rules")
    suspend fun deleteAllMerchantRules()

    // Pending Alerts / Review Inbox
    @Query("SELECT * FROM pending_alerts WHERE status = 'PENDING' ORDER BY createdAtMillis DESC, id DESC")
    fun observePendingAlerts(): Flow<List<PendingAlertEntity>>

    @Query("SELECT * FROM pending_alerts")
    suspend fun getAllAlertsOnce(): List<PendingAlertEntity>

    @Query("SELECT COUNT(*) FROM pending_alerts WHERE fingerprintHash = :hash")
    suspend fun countAlertsWithFingerprint(hash: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPendingAlert(entity: PendingAlertEntity): Long

    @Update
    suspend fun updatePendingAlert(entity: PendingAlertEntity)

    @Delete
    suspend fun deletePendingAlert(entity: PendingAlertEntity)

    @Query("DELETE FROM pending_alerts")
    suspend fun deleteAllAlerts()

    // Net Worth Assets & Liabilities
    @Query("SELECT * FROM net_worth_items ORDER BY kind ASC, valueCents DESC, id DESC")
    fun observeNetWorthItems(): Flow<List<NetWorthItemEntity>>

    @Query("SELECT * FROM net_worth_items")
    suspend fun getAllNetWorthOnce(): List<NetWorthItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNetWorthItem(entity: NetWorthItemEntity): Long

    @Delete
    suspend fun deleteNetWorthItem(entity: NetWorthItemEntity)

    @Query("DELETE FROM net_worth_items")
    suspend fun deleteAllNetWorth()
}
