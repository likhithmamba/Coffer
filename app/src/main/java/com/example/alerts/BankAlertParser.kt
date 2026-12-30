package com.example.alerts

import com.example.data.LedgerCategory
import com.example.data.LedgerDate
import com.example.data.MerchantRuleEntity
import com.example.data.TransactionType
import java.security.MessageDigest
import java.util.Locale
import kotlin.math.roundToLong

data class ParsedBankAlert(
    val rawText: String,
    val sourceApp: String,
    val merchant: String,
    val amountCents: Long,
    val type: TransactionType,
    val accountLast4: String?,
    val channel: String?,
    val suggestedCategoryId: String,
    val fingerprintHash: String,
    val detectedEpochDay: Long
)

sealed interface AlertParseResult {
    data class Parsed(
        val alert: ParsedBankAlert,
        val matchedRuleKeyword: String?
    ) : AlertParseResult

    data class Skipped(
        val reason: String
    ) : AlertParseResult
}

/**
 * Pure on-device, bounded linear-time parser for Indian and global bank/UPI/card alerts.
 * Explicitly ignores OTPs, verification codes, custom spam/promo keywords, and non-payment text.
 */
object BankAlertParser {

    private const val MAX_MESSAGE_LENGTH = 2000

    private val otpKeywords = listOf(
        "otp", "one time password", "one-time password", "verification code",
        "verify your", "do not share", "security code", "cvv", "login code", "pin reset"
    )

    private val debitKeywords = listOf(
        "debited", "spent", "paid", "sent", "withdrawn", "purchase", "charged",
        "deducted", "txn of", "payment of", "sent rs", "paid rs", "used for"
    )

    private val creditKeywords = listOf(
        "credited", "received", "deposited", "refund", "cashback", "reversed",
        "salary credit", "sent you", "paid you"
    )

    // Bounded amount capture supporting INR/Rs/$/€/£/AED etc.
    private val amountRegex = Regex(
        """(?i)(?:INR|RS\.?|₹|\$|€|£|AED|SGD|USD|EUR|GBP)\s*([0-9][0-9,]{0,12}(?:\.[0-9]{1,2})?)"""
    )

    private val amountSuffixRegex = Regex(
        """(?i)([0-9][0-9,]{0,12}(?:\.[0-9]{1,2})?)\s*(?:INR|RS\.?|USD|EUR|GBP)"""
    )

    private val last4Regex = Regex(
        """(?i)(?:a/c|acct|account|card|xx|x{2,4})[\s.*\-:]{0,4}([0-9]{4})\b"""
    )

    private val merchantPatterns = listOf(
        Regex("""(?i)\b(?:to|at|towards|for|via|from)\s+(?:vpa\s+)?([A-Za-z0-9&._@'\- ]{2,40})"""),
        Regex("""(?i)\binfo[:\s]+([A-Za-z0-9&._@'\- ]{2,40})""")
    )

    private val trailingNoiseRegex = Regex(
        """(?i)\s+(?:on|ref|upi|avl|avail|bal|balance|not you|if not|call|sms|thru|using|with|via|from|txn|utr|rrn)\b.*$"""
    )

    private val channelKeywords = listOf(
        "UPI" to listOf("upi", "gpay", "google pay", "phonepe", "paytm", "bhim", "vpa"),
        "Card" to listOf("card", "pos", "visa", "mastercard", "rupay", "amex"),
        "IMPS" to listOf("imps"),
        "NEFT" to listOf("neft"),
        "RTGS" to listOf("rtgs"),
        "ATM" to listOf("atm", "withdrawn")
    )

    fun parseWithDiagnostics(
        rawInput: String,
        sourceApp: String = "Manual Paste",
        rules: List<MerchantRuleEntity> = emptyList(),
        ignoredKeywords: Set<String> = emptySet(),
        epochDay: Long = LedgerDate.todayEpochDay()
    ): AlertParseResult {
        val text = rawInput.trim().take(MAX_MESSAGE_LENGTH)
        if (text.length < 10) {
            return AlertParseResult.Skipped("Message is too short to be a payment alert")
        }
        val lower = text.lowercase(Locale.US)

        // Never capture OTPs or verification codes
        val otpHit = otpKeywords.firstOrNull { lower.contains(it) }
        if (otpHit != null) {
            return AlertParseResult.Skipped("OTP / verification message ignored (\"$otpHit\")")
        }

        // Skip user-defined promotional / spam phrases
        val customHit = ignoredKeywords
            .asSequence()
            .map { it.trim().lowercase(Locale.US) }
            .filter { it.length >= 2 }
            .firstOrNull { lower.contains(it) }
        if (customHit != null) {
            return AlertParseResult.Skipped("Skipped by custom ignore keyword (\"$customHit\")")
        }

        val hasDebit = debitKeywords.any { lower.contains(it) }
        val hasCredit = creditKeywords.any { lower.contains(it) }
        if (!hasDebit && !hasCredit) {
            return AlertParseResult.Skipped("No debit or credit payment words detected")
        }

        // Refund/reversal/credited usually indicates inflow unless explicitly spent/paid out
        val type = when {
            lower.contains("credited") || lower.contains("refund") || lower.contains("cashback") || lower.contains("received") ->
                TransactionType.INCOME
            hasDebit -> TransactionType.EXPENSE
            else -> TransactionType.INCOME
        }

        val amountCents = extractAmountCents(text)
            ?: return AlertParseResult.Skipped("No valid currency amount found")
        if (amountCents <= 0L || amountCents > 100_000_000_00L) {
            return AlertParseResult.Skipped("Detected amount is outside supported bounds")
        }

        val merchant = extractMerchant(text, type)
        val last4 = last4Regex.find(text)?.groupValues?.getOrNull(1)
        val channel = channelKeywords.firstOrNull { (_, keys) ->
            keys.any { lower.contains(it) }
        }?.first

        val ruleMatch = RuleMatcher.matchRule(
            text = "$merchant $text",
            type = type,
            rules = rules
        )
        val suggestedCategoryId = ruleMatch?.categoryId ?: if (type == TransactionType.INCOME) {
            LedgerCategory.OTHER_INCOME.id
        } else {
            LedgerCategory.OTHER_EXPENSE.id
        }

        val fingerprint = computeFingerprint(
            epochDay = epochDay,
            type = type,
            amountCents = amountCents,
            merchant = merchant
        )

        return AlertParseResult.Parsed(
            alert = ParsedBankAlert(
                rawText = text,
                sourceApp = sourceApp.take(60),
                merchant = merchant,
                amountCents = amountCents,
                type = type,
                accountLast4 = last4,
                channel = channel,
                suggestedCategoryId = suggestedCategoryId,
                fingerprintHash = fingerprint,
                detectedEpochDay = epochDay
            ),
            matchedRuleKeyword = ruleMatch?.keyword
        )
    }

    fun parseSingle(
        rawInput: String,
        sourceApp: String = "Manual Paste",
        rules: List<MerchantRuleEntity> = emptyList(),
        ignoredKeywords: Set<String> = emptySet(),
        epochDay: Long = LedgerDate.todayEpochDay()
    ): ParsedBankAlert? = when (
        val result = parseWithDiagnostics(rawInput, sourceApp, rules, ignoredKeywords, epochDay)
    ) {
        is AlertParseResult.Parsed -> result.alert
        is AlertParseResult.Skipped -> null
    }

    /** Parses a batch of pasted alerts separated by blank lines or single-line entries. */
    fun parseBatch(
        rawBlob: String,
        sourceApp: String = "Smart Paste",
        rules: List<MerchantRuleEntity> = emptyList(),
        ignoredKeywords: Set<String> = emptySet(),
        epochDay: Long = LedgerDate.todayEpochDay()
    ): List<ParsedBankAlert> {
        val clipped = rawBlob.take(MAX_MESSAGE_LENGTH * 20)
        val chunks = clipped
            .split(Regex("""\n\s*\n+"""))
            .flatMap { block ->
                val trimmed = block.trim()
                if (trimmed.lines().size > 2 && trimmed.lines().count { amountRegex.containsMatchIn(it) } > 1) {
                    trimmed.lines()
                } else {
                    listOf(trimmed)
                }
            }
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .take(50)

        return chunks.mapNotNull { parseSingle(it, sourceApp, rules, ignoredKeywords, epochDay) }
    }

    private fun extractAmountCents(text: String): Long? {
        val match = amountRegex.find(text) ?: amountSuffixRegex.find(text) ?: return null
        val numberStr = match.groupValues.getOrNull(1)?.replace(",", "") ?: return null
        val parsed = numberStr.toDoubleOrNull() ?: return null
        if (parsed.isNaN() || parsed.isInfinite() || parsed <= 0.0) return null
        return (parsed * 100.0).roundToLong()
    }

    private fun extractMerchant(text: String, type: TransactionType): String {
        val sanitized = text.replace('\n', ' ').replace('\r', ' ')
        for (pattern in merchantPatterns) {
            val match = pattern.find(sanitized) ?: continue
            var candidate = match.groupValues[1]
                .replace(trailingNoiseRegex, "")
                .replace(Regex("""\s+"""), " ")
                .trim(' ', '.', ',', '-', ':', ';', '*')
            if (candidate.startsWith("Rs", ignoreCase = true) || candidate.startsWith("INR", ignoreCase = true)) {
                continue
            }
            if (candidate.length >= 2) {
                return candidate.take(40)
            }
        }
        return if (type == TransactionType.INCOME) "Bank Credit" else "Bank Payment"
    }

    fun computeFingerprint(
        epochDay: Long,
        type: TransactionType,
        amountCents: Long,
        merchant: String
    ): String {
        val normalizedMerchant = merchant.lowercase(Locale.US)
            .replace(Regex("""[^a-z0-9]"""), "")
            .take(24)
        val payload = "$epochDay|${type.name}|$amountCents|$normalizedMerchant"
        val digest = MessageDigest.getInstance("SHA-256").digest(payload.toByteArray(Charsets.UTF_8))
        return digest.take(12).joinToString("") { "%02x".format(it) }
    }
}

object RuleMatcher {
    fun matchRule(
        text: String,
        type: TransactionType,
        rules: List<MerchantRuleEntity>
    ): MerchantRuleEntity? {
        val lower = text.lowercase(Locale.US)
        return rules
            .filter { it.isEnabled && it.type == type }
            .sortedByDescending { it.hitCount }
            .firstOrNull { rule ->
                val kw = rule.keyword.trim().lowercase(Locale.US)
                kw.length >= 2 && lower.contains(kw)
            }
    }

    fun matchCategory(
        text: String,
        type: TransactionType,
        rules: List<MerchantRuleEntity>
    ): String = matchRule(text, type, rules)?.categoryId ?: if (type == TransactionType.INCOME) {
        LedgerCategory.OTHER_INCOME.id
    } else {
        LedgerCategory.OTHER_EXPENSE.id
    }
}
