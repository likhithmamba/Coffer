package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

class LedgerTypeConverters {
    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType =
        TransactionType.entries.firstOrNull { it.name == value } ?: TransactionType.EXPENSE

    @TypeConverter
    fun fromEntrySource(value: EntrySource): String = value.name

    @TypeConverter
    fun toEntrySource(value: String): EntrySource =
        EntrySource.entries.firstOrNull { it.name == value } ?: EntrySource.MANUAL

    @TypeConverter
    fun fromRecurringFrequency(value: RecurringFrequency): String = value.name

    @TypeConverter
    fun toRecurringFrequency(value: String): RecurringFrequency =
        RecurringFrequency.entries.firstOrNull { it.name == value } ?: RecurringFrequency.MONTHLY

    @TypeConverter
    fun fromAccentTone(value: AccentTone): String = value.name

    @TypeConverter
    fun toAccentTone(value: String): AccentTone =
        AccentTone.entries.firstOrNull { it.name == value } ?: AccentTone.SAGE

    @TypeConverter
    fun fromIouDirection(value: IouDirection): String = value.name

    @TypeConverter
    fun toIouDirection(value: String): IouDirection =
        IouDirection.entries.firstOrNull { it.name == value } ?: IouDirection.OWED_TO_ME

    @TypeConverter
    fun fromAccountType(value: AccountType): String = value.name

    @TypeConverter
    fun toAccountType(value: String): AccountType =
        AccountType.entries.firstOrNull { it.name == value } ?: AccountType.BANK

    @TypeConverter
    fun fromAlertStatus(value: AlertStatus): String = value.name

    @TypeConverter
    fun toAlertStatus(value: String): AlertStatus =
        AlertStatus.entries.firstOrNull { it.name == value } ?: AlertStatus.PENDING

    @TypeConverter
    fun fromNetWorthKind(value: NetWorthKind): String = value.name

    @TypeConverter
    fun toNetWorthKind(value: String): NetWorthKind =
        NetWorthKind.entries.firstOrNull { it.name == value } ?: NetWorthKind.ASSET
}

@Database(
    entities = [
        TransactionEntity::class,
        BudgetEntity::class,
        SavingsGoalEntity::class,
        RecurringItemEntity::class,
        IouEntity::class,
        AccountEntity::class,
        MerchantRuleEntity::class,
        PendingAlertEntity::class,
        NetWorthItemEntity::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(LedgerTypeConverters::class)
abstract class LedgerDatabase : RoomDatabase() {
    abstract fun ledgerDao(): LedgerDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transactions ADD COLUMN receiptPath TEXT")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ious` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `personName` TEXT NOT NULL,
                        `direction` TEXT NOT NULL,
                        `amountCents` INTEGER NOT NULL,
                        `description` TEXT NOT NULL,
                        `splitCount` INTEGER,
                        `createdEpochDay` INTEGER NOT NULL,
                        `dueEpochDay` INTEGER,
                        `isSettled` INTEGER NOT NULL,
                        `settledEpochDay` INTEGER
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ious_isSettled` ON `ious` (`isSettled`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ious_direction` ON `ious` (`direction`)")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transactions ADD COLUMN accountId INTEGER")
                db.execSQL("ALTER TABLE transactions ADD COLUMN transferGroupId TEXT")
                db.execSQL("ALTER TABLE transactions ADD COLUMN alertFingerprint TEXT")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_alertFingerprint` ON `transactions` (`alertFingerprint`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `accounts` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `type` TEXT NOT NULL,
                        `openingBalanceCents` INTEGER NOT NULL,
                        `last4` TEXT,
                        `accentTone` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `merchant_rules` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `keyword` TEXT NOT NULL,
                        `categoryId` TEXT NOT NULL,
                        `type` TEXT NOT NULL,
                        `isEnabled` INTEGER NOT NULL,
                        `hitCount` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_merchant_rules_keyword_type` ON `merchant_rules` (`keyword`, `type`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `pending_alerts` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `rawText` TEXT NOT NULL,
                        `sourceApp` TEXT NOT NULL,
                        `merchant` TEXT NOT NULL,
                        `amountCents` INTEGER NOT NULL,
                        `type` TEXT NOT NULL,
                        `accountLast4` TEXT,
                        `channel` TEXT,
                        `suggestedCategoryId` TEXT NOT NULL,
                        `fingerprintHash` TEXT NOT NULL,
                        `detectedEpochDay` INTEGER NOT NULL,
                        `status` TEXT NOT NULL,
                        `isPossibleDuplicate` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_pending_alerts_status` ON `pending_alerts` (`status`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_pending_alerts_fingerprintHash` ON `pending_alerts` (`fingerprintHash`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `net_worth_items` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `kind` TEXT NOT NULL,
                        `categoryLabel` TEXT NOT NULL,
                        `valueCents` INTEGER NOT NULL,
                        `notes` TEXT NOT NULL,
                        `updatedEpochDay` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transactions ADD COLUMN entrySource TEXT NOT NULL DEFAULT 'MANUAL'")
                db.execSQL("UPDATE transactions SET entrySource = 'TRANSFER' WHERE transferGroupId IS NOT NULL AND transferGroupId != ''")
                db.execSQL("UPDATE transactions SET entrySource = 'ALERT_REVIEWED' WHERE (transferGroupId IS NULL OR transferGroupId = '') AND alertFingerprint IS NOT NULL AND alertFingerprint != ''")
            }
        }

        @Volatile
        private var instance: LedgerDatabase? = null

        fun getInstance(context: Context): LedgerDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LedgerDatabase::class.java,
                    "ledger_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { instance = it }
            }
    }
}
