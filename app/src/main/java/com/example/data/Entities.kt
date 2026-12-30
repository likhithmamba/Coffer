package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class TransactionType(val label: String) {
    INCOME("Income"),
    EXPENSE("Expense")
}

enum class EntrySource(val label: String, val badgeLabel: String) {
    MANUAL("Manual Entry", "Manual"),
    ALERT_REVIEWED("Reviewed Alert", "Alert"),
    ALERT_AUTO("Auto-Posted Alert", "Auto"),
    TRANSFER("Internal Transfer", "Transfer");

    companion object {
        fun infer(transferGroupId: String?, alertFingerprint: String?): EntrySource = when {
            !transferGroupId.isNullOrBlank() -> TRANSFER
            !alertFingerprint.isNullOrBlank() -> ALERT_REVIEWED
            else -> MANUAL
        }
    }
}

enum class RecurringFrequency(val label: String, val monthlyMultiplier: Double, val yearlyMultiplier: Double) {
    WEEKLY("Weekly", 52.0 / 12.0, 52.0),
    BIWEEKLY("Bi-weekly", 26.0 / 12.0, 26.0),
    MONTHLY("Monthly", 1.0, 12.0),
    YEARLY("Yearly", 1.0 / 12.0, 1.0)
}

enum class IouDirection(val label: String) {
    OWED_TO_ME("Owed to me"),
    I_OWE("I owe")
}

enum class AccountType(val label: String) {
    BANK("Bank"),
    CASH("Cash"),
    UPI_WALLET("UPI Wallet"),
    CREDIT_CARD("Credit Card"),
    SAVINGS("Savings")
}

enum class AlertStatus {
    PENDING,
    APPROVED,
    IGNORED
}

enum class NetWorthKind(val label: String) {
    ASSET("Asset"),
    LIABILITY("Liability")
}

enum class ThemeMode {
    LIGHT,
    DARK
}

@Entity(
    tableName = "transactions",
    indices = [Index("dateEpochDay"), Index("categoryId"), Index("alertFingerprint")]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val type: TransactionType,
    val amountCents: Long,
    val categoryId: String,
    val description: String,
    val notes: String = "",
    val dateEpochDay: Long,
    val isRecurring: Boolean = false,
    val recurringRuleId: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val receiptPath: String? = null,
    val accountId: Long? = null,
    val transferGroupId: String? = null,
    val alertFingerprint: String? = null,
    val entrySource: EntrySource = EntrySource.MANUAL
)

@Entity(
    tableName = "budgets",
    indices = [Index(value = ["categoryId", "monthKey"], unique = true)]
)
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val categoryId: String,
    val monthKey: String,
    val limitCents: Long
)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val emoji: String = "🌿",
    val targetCents: Long,
    val savedCents: Long = 0L,
    val targetDateEpochDay: Long? = null,
    val accentTone: AccentTone = AccentTone.SAGE,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "recurring_items")
data class RecurringItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val type: TransactionType,
    val amountCents: Long,
    val categoryId: String,
    val frequency: RecurringFrequency,
    val nextDueEpochDay: Long,
    val isActive: Boolean = true,
    val notes: String = ""
)

@Entity(
    tableName = "ious",
    indices = [Index("isSettled"), Index("direction")]
)
data class IouEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val personName: String,
    val direction: IouDirection,
    val amountCents: Long,
    val description: String,
    val splitCount: Int? = null,
    val createdEpochDay: Long = LedgerDate.todayEpochDay(),
    val dueEpochDay: Long? = null,
    val isSettled: Boolean = false,
    val settledEpochDay: Long? = null
)

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val type: AccountType,
    val openingBalanceCents: Long = 0L,
    val last4: String? = null,
    val accentTone: AccentTone = AccentTone.SAGE,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "merchant_rules",
    indices = [Index(value = ["keyword", "type"], unique = true)]
)
data class MerchantRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val keyword: String,
    val categoryId: String,
    val type: TransactionType = TransactionType.EXPENSE,
    val isEnabled: Boolean = true,
    val hitCount: Int = 0
)

@Entity(
    tableName = "pending_alerts",
    indices = [Index("status"), Index("fingerprintHash")]
)
data class PendingAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val rawText: String,
    val sourceApp: String,
    val merchant: String,
    val amountCents: Long,
    val type: TransactionType,
    val accountLast4: String? = null,
    val channel: String? = null,
    val suggestedCategoryId: String,
    val fingerprintHash: String,
    val detectedEpochDay: Long,
    val status: AlertStatus = AlertStatus.PENDING,
    val isPossibleDuplicate: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "net_worth_items")
data class NetWorthItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val kind: NetWorthKind,
    val categoryLabel: String,
    val valueCents: Long,
    val notes: String = "",
    val updatedEpochDay: Long = LedgerDate.todayEpochDay()
)
