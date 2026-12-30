package com.example.security

import com.example.data.AccentTone
import com.example.data.AccountEntity
import com.example.data.AccountType
import com.example.data.AlertStatus
import com.example.data.BudgetEntity
import com.example.data.EntrySource
import com.example.data.IouDirection
import com.example.data.IouEntity
import com.example.data.MerchantRuleEntity
import com.example.data.NetWorthItemEntity
import com.example.data.NetWorthKind
import com.example.data.PendingAlertEntity
import com.example.data.RecurringFrequency
import com.example.data.RecurringItemEntity
import com.example.data.SavingsGoalEntity
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import org.json.JSONArray
import org.json.JSONObject

data class VaultSnapshot(
    val transactions: List<TransactionEntity>,
    val budgets: List<BudgetEntity>,
    val goals: List<SavingsGoalEntity>,
    val recurringItems: List<RecurringItemEntity>,
    val ious: List<IouEntity>,
    val accounts: List<AccountEntity>,
    val merchantRules: List<MerchantRuleEntity>,
    val alerts: List<PendingAlertEntity>,
    val netWorthItems: List<NetWorthItemEntity>
) {
    val totalRecordCount: Int
        get() = transactions.size + budgets.size + goals.size + recurringItems.size +
            ious.size + accounts.size + merchantRules.size + alerts.size + netWorthItems.size
}

/**
 * Safe org.json serializer/deserializer for encrypted Coffer vault backups.
 * Validates schema version, enum names, and numeric bounds before restoring.
 */
object VaultBackupCodec {
    private const val SCHEMA_VERSION = 4
    private const val MAX_ITEMS_PER_TABLE = 50_000

    fun encode(snapshot: VaultSnapshot): String {
        return JSONObject().apply {
            put("schemaVersion", SCHEMA_VERSION)
            put("exportedAtMillis", System.currentTimeMillis())

            put("transactions", JSONArray().apply {
                snapshot.transactions.forEach { tx ->
                    put(JSONObject().apply {
                        put("id", tx.id)
                        put("type", tx.type.name)
                        put("amountCents", tx.amountCents)
                        put("categoryId", tx.categoryId)
                        put("description", tx.description)
                        put("notes", tx.notes)
                        put("dateEpochDay", tx.dateEpochDay)
                        put("isRecurring", tx.isRecurring)
                        if (tx.recurringRuleId != null) put("recurringRuleId", tx.recurringRuleId)
                        put("createdAtMillis", tx.createdAtMillis)
                        if (tx.accountId != null) put("accountId", tx.accountId)
                        if (tx.transferGroupId != null) put("transferGroupId", tx.transferGroupId)
                        if (tx.alertFingerprint != null) put("alertFingerprint", tx.alertFingerprint)
                        put("entrySource", tx.entrySource.name)
                    })
                }
            })

            put("budgets", JSONArray().apply {
                snapshot.budgets.forEach { b ->
                    put(JSONObject().apply {
                        put("id", b.id)
                        put("categoryId", b.categoryId)
                        put("monthKey", b.monthKey)
                        put("limitCents", b.limitCents)
                    })
                }
            })

            put("goals", JSONArray().apply {
                snapshot.goals.forEach { g ->
                    put(JSONObject().apply {
                        put("id", g.id)
                        put("name", g.name)
                        put("emoji", g.emoji)
                        put("targetCents", g.targetCents)
                        put("savedCents", g.savedCents)
                        if (g.targetDateEpochDay != null) put("targetDateEpochDay", g.targetDateEpochDay)
                        put("accentTone", g.accentTone.name)
                        put("createdAtMillis", g.createdAtMillis)
                    })
                }
            })

            put("recurring", JSONArray().apply {
                snapshot.recurringItems.forEach { r ->
                    put(JSONObject().apply {
                        put("id", r.id)
                        put("title", r.title)
                        put("type", r.type.name)
                        put("amountCents", r.amountCents)
                        put("categoryId", r.categoryId)
                        put("frequency", r.frequency.name)
                        put("nextDueEpochDay", r.nextDueEpochDay)
                        put("isActive", r.isActive)
                        put("notes", r.notes)
                    })
                }
            })

            put("ious", JSONArray().apply {
                snapshot.ious.forEach { i ->
                    put(JSONObject().apply {
                        put("id", i.id)
                        put("personName", i.personName)
                        put("direction", i.direction.name)
                        put("amountCents", i.amountCents)
                        put("description", i.description)
                        if (i.splitCount != null) put("splitCount", i.splitCount)
                        put("createdEpochDay", i.createdEpochDay)
                        if (i.dueEpochDay != null) put("dueEpochDay", i.dueEpochDay)
                        put("isSettled", i.isSettled)
                        if (i.settledEpochDay != null) put("settledEpochDay", i.settledEpochDay)
                    })
                }
            })

            put("accounts", JSONArray().apply {
                snapshot.accounts.forEach { a ->
                    put(JSONObject().apply {
                        put("id", a.id)
                        put("name", a.name)
                        put("type", a.type.name)
                        put("openingBalanceCents", a.openingBalanceCents)
                        if (a.last4 != null) put("last4", a.last4)
                        put("accentTone", a.accentTone.name)
                        put("createdAtMillis", a.createdAtMillis)
                    })
                }
            })

            put("merchantRules", JSONArray().apply {
                snapshot.merchantRules.forEach { m ->
                    put(JSONObject().apply {
                        put("id", m.id)
                        put("keyword", m.keyword)
                        put("categoryId", m.categoryId)
                        put("type", m.type.name)
                        put("isEnabled", m.isEnabled)
                        put("hitCount", m.hitCount)
                    })
                }
            })

            put("pendingAlerts", JSONArray().apply {
                snapshot.alerts.forEach { p ->
                    put(JSONObject().apply {
                        put("id", p.id)
                        put("rawText", p.rawText)
                        put("sourceApp", p.sourceApp)
                        put("merchant", p.merchant)
                        put("amountCents", p.amountCents)
                        put("type", p.type.name)
                        if (p.accountLast4 != null) put("accountLast4", p.accountLast4)
                        if (p.channel != null) put("channel", p.channel)
                        put("suggestedCategoryId", p.suggestedCategoryId)
                        put("fingerprintHash", p.fingerprintHash)
                        put("detectedEpochDay", p.detectedEpochDay)
                        put("status", p.status.name)
                        put("isPossibleDuplicate", p.isPossibleDuplicate)
                        put("createdAtMillis", p.createdAtMillis)
                    })
                }
            })

            put("netWorthItems", JSONArray().apply {
                snapshot.netWorthItems.forEach { n ->
                    put(JSONObject().apply {
                        put("id", n.id)
                        put("name", n.name)
                        put("kind", n.kind.name)
                        put("categoryLabel", n.categoryLabel)
                        put("valueCents", n.valueCents)
                        put("notes", n.notes)
                        put("updatedEpochDay", n.updatedEpochDay)
                    })
                }
            })
        }.toString()
    }

    fun decode(json: String): VaultSnapshot {
        val root = JSONObject(json)
        val version = root.getInt("schemaVersion")
        require(version in 1..SCHEMA_VERSION) { "Unsupported vault schema version: $version" }

        val txs = readArray(root, "transactions") { o ->
            val transferGroupId = if (o.has("transferGroupId")) o.getString("transferGroupId").take(64) else null
            val alertFingerprint = if (o.has("alertFingerprint")) o.getString("alertFingerprint").take(64) else null
            val inferredSource = EntrySource.infer(transferGroupId, alertFingerprint)
            TransactionEntity(
                id = o.optLong("id", 0L),
                type = enumOrDefault(o.getString("type"), TransactionType.EXPENSE),
                amountCents = o.getLong("amountCents").coerceAtLeast(0L),
                categoryId = o.getString("categoryId").take(40),
                description = o.getString("description").take(200),
                notes = o.optString("notes", "").take(1000),
                dateEpochDay = o.getLong("dateEpochDay"),
                isRecurring = o.optBoolean("isRecurring", false),
                recurringRuleId = if (o.has("recurringRuleId")) o.getLong("recurringRuleId") else null,
                createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis()),
                accountId = if (o.has("accountId")) o.getLong("accountId") else null,
                transferGroupId = transferGroupId,
                alertFingerprint = alertFingerprint,
                entrySource = if (o.has("entrySource")) {
                    enumOrDefault(o.optString("entrySource"), inferredSource)
                } else {
                    inferredSource
                }
            )
        }

        val budgets = readArray(root, "budgets") { o ->
            BudgetEntity(
                id = o.optLong("id", 0L),
                categoryId = o.getString("categoryId").take(40),
                monthKey = o.getString("monthKey").take(10),
                limitCents = o.getLong("limitCents").coerceAtLeast(0L)
            )
        }

        val goals = readArray(root, "goals") { o ->
            SavingsGoalEntity(
                id = o.optLong("id", 0L),
                name = o.getString("name").take(100),
                emoji = o.optString("emoji", "🌿").take(8),
                targetCents = o.getLong("targetCents").coerceAtLeast(1L),
                savedCents = o.optLong("savedCents", 0L).coerceAtLeast(0L),
                targetDateEpochDay = if (o.has("targetDateEpochDay")) o.getLong("targetDateEpochDay") else null,
                accentTone = enumOrDefault(o.optString("accentTone"), AccentTone.SAGE),
                createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
            )
        }

        val recurring = readArray(root, "recurring") { o ->
            RecurringItemEntity(
                id = o.optLong("id", 0L),
                title = o.getString("title").take(120),
                type = enumOrDefault(o.getString("type"), TransactionType.EXPENSE),
                amountCents = o.getLong("amountCents").coerceAtLeast(0L),
                categoryId = o.getString("categoryId").take(40),
                frequency = enumOrDefault(o.optString("frequency"), RecurringFrequency.MONTHLY),
                nextDueEpochDay = o.getLong("nextDueEpochDay"),
                isActive = o.optBoolean("isActive", true),
                notes = o.optString("notes", "").take(500)
            )
        }

        val ious = readArray(root, "ious") { o ->
            IouEntity(
                id = o.optLong("id", 0L),
                personName = o.getString("personName").take(100),
                direction = enumOrDefault(o.getString("direction"), IouDirection.OWED_TO_ME),
                amountCents = o.getLong("amountCents").coerceAtLeast(0L),
                description = o.optString("description", "").take(200),
                splitCount = if (o.has("splitCount")) o.getInt("splitCount") else null,
                createdEpochDay = o.getLong("createdEpochDay"),
                dueEpochDay = if (o.has("dueEpochDay")) o.getLong("dueEpochDay") else null,
                isSettled = o.optBoolean("isSettled", false),
                settledEpochDay = if (o.has("settledEpochDay")) o.getLong("settledEpochDay") else null
            )
        }

        val accounts = readArray(root, "accounts") { o ->
            AccountEntity(
                id = o.optLong("id", 0L),
                name = o.getString("name").take(80),
                type = enumOrDefault(o.optString("type"), AccountType.BANK),
                openingBalanceCents = o.optLong("openingBalanceCents", 0L),
                last4 = if (o.has("last4")) o.getString("last4").take(4) else null,
                accentTone = enumOrDefault(o.optString("accentTone"), AccentTone.SAGE),
                createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
            )
        }

        val rules = readArray(root, "merchantRules") { o ->
            MerchantRuleEntity(
                id = o.optLong("id", 0L),
                keyword = o.getString("keyword").take(60),
                categoryId = o.getString("categoryId").take(40),
                type = enumOrDefault(o.optString("type"), TransactionType.EXPENSE),
                isEnabled = o.optBoolean("isEnabled", true),
                hitCount = o.optInt("hitCount", 0).coerceAtLeast(0)
            )
        }

        val alerts = readArray(root, "pendingAlerts") { o ->
            PendingAlertEntity(
                id = o.optLong("id", 0L),
                rawText = o.getString("rawText").take(2000),
                sourceApp = o.optString("sourceApp", "Imported").take(60),
                merchant = o.getString("merchant").take(60),
                amountCents = o.getLong("amountCents").coerceAtLeast(0L),
                type = enumOrDefault(o.getString("type"), TransactionType.EXPENSE),
                accountLast4 = if (o.has("accountLast4")) o.getString("accountLast4").take(4) else null,
                channel = if (o.has("channel")) o.getString("channel").take(20) else null,
                suggestedCategoryId = o.getString("suggestedCategoryId").take(40),
                fingerprintHash = o.getString("fingerprintHash").take(64),
                detectedEpochDay = o.getLong("detectedEpochDay"),
                status = enumOrDefault(o.optString("status"), AlertStatus.PENDING),
                isPossibleDuplicate = o.optBoolean("isPossibleDuplicate", false),
                createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
            )
        }

        val netWorth = readArray(root, "netWorthItems") { o ->
            NetWorthItemEntity(
                id = o.optLong("id", 0L),
                name = o.getString("name").take(100),
                kind = enumOrDefault(o.optString("kind"), NetWorthKind.ASSET),
                categoryLabel = o.optString("categoryLabel", "Other").take(40),
                valueCents = o.getLong("valueCents").coerceAtLeast(0L),
                notes = o.optString("notes", "").take(500),
                updatedEpochDay = o.getLong("updatedEpochDay")
            )
        }

        return VaultSnapshot(txs, budgets, goals, recurring, ious, accounts, rules, alerts, netWorth)
    }

    private inline fun <T> readArray(
        root: JSONObject,
        key: String,
        mapper: (JSONObject) -> T
    ): List<T> {
        val arr = root.optJSONArray(key) ?: return emptyList()
        require(arr.length() <= MAX_ITEMS_PER_TABLE) { "Backup table '$key' exceeds safety limit" }
        val result = ArrayList<T>(arr.length())
        for (i in 0 until arr.length()) {
            result.add(mapper(arr.getJSONObject(i)))
        }
        return result
    }

    private inline fun <reified E : Enum<E>> enumOrDefault(value: String?, default: E): E =
        enumValues<E>().firstOrNull { it.name == value } ?: default
}
