package com.example.data

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

enum class CurrencyOption(
    val code: String,
    val symbol: String,
    val label: String,
    val hasDecimals: Boolean = true,
    val useIndianGrouping: Boolean = false
) {
    INR("INR", "₹", "Indian Rupee (₹)", true, true),
    USD("USD", "$", "US Dollar ($)", true, false),
    EUR("EUR", "€", "Euro (€)", true, false),
    GBP("GBP", "£", "British Pound (£)", true, false),
    AED("AED", "د.إ", "UAE Dirham (د.إ)", true, false),
    SGD("SGD", "S$", "Singapore Dollar (S$)", true, false),
    CAD("CAD", "C$", "Canadian Dollar (C$)", true, false),
    AUD("AUD", "A$", "Australian Dollar (A$)", true, false),
    CHF("CHF", "CHF", "Swiss Franc", true, false),
    JPY("JPY", "¥", "Japanese Yen (¥)", false, false);

    companion object {
        fun fromCode(code: String?): CurrencyOption =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: INR
    }
}

object MoneyFormat {
    private val usSymbols = DecimalFormatSymbols(Locale.US)

    fun formatCents(
        cents: Long,
        currency: CurrencyOption,
        includeDecimalsWhenWhole: Boolean = true
    ): String {
        val negative = cents < 0
        val absCents = abs(cents)
        val body = if (!currency.hasDecimals) {
            val units = (absCents / 100.0).roundToLong()
            formatInteger(units, currency.useIndianGrouping)
        } else {
            val whole = absCents / 100L
            val frac = absCents % 100L
            val wholeFormatted = formatInteger(whole, currency.useIndianGrouping)
            if (!includeDecimalsWhenWhole && frac == 0L) {
                wholeFormatted
            } else {
                "$wholeFormatted.${String.format(Locale.US, "%02d", frac)}"
            }
        }
        val prefix = if (currency.code == "CHF") "${currency.symbol} " else currency.symbol
        return if (negative) "-$prefix$body" else "$prefix$body"
    }

    /** Exact Indian lakh/crore grouping (e.g., 12,34,567) or Western 3-digit grouping. */
    private fun formatInteger(value: Long, indian: Boolean): String {
        if (!indian) {
            return DecimalFormat("#,##0", usSymbols).format(value)
        }
        val digits = value.toString()
        if (digits.length <= 3) return digits
        val lastThree = digits.takeLast(3)
        val rest = digits.dropLast(3)
        val sb = StringBuilder()
        var idx = 0
        val firstGroupLen = if (rest.length % 2 == 0) 2 else 1
        sb.append(rest.substring(0, firstGroupLen))
        idx = firstGroupLen
        while (idx < rest.length) {
            sb.append(',').append(rest.substring(idx, idx + 2))
            idx += 2
        }
        sb.append(',').append(lastThree)
        return sb.toString()
    }

    fun formatSignedCents(cents: Long, currency: CurrencyOption): String = when {
        cents > 0L -> "+${formatCents(cents, currency)}"
        cents < 0L -> formatCents(cents, currency)
        else -> formatCents(0L, currency)
    }

    /** Compact rounded format ideal for tight calendar tiles or badges (e.g., 1.2k, 2.5L). */
    fun formatCompactCents(cents: Long, currency: CurrencyOption): String {
        val absUnits = abs(cents) / 100.0
        val sign = if (cents < 0) "-" else ""
        val num = if (currency.useIndianGrouping) {
            when {
                absUnits >= 10_000_000 -> String.format(Locale.US, "%.1fCr", absUnits / 10_000_000.0)
                absUnits >= 100_000 -> String.format(Locale.US, "%.1fL", absUnits / 100_000.0)
                absUnits >= 1_000 -> String.format(Locale.US, "%.1fk", absUnits / 1_000.0)
                else -> String.format(Locale.US, "%.0f", absUnits)
            }
        } else {
            when {
                absUnits >= 1_000_000 -> String.format(Locale.US, "%.1fM", absUnits / 1_000_000.0)
                absUnits >= 1_000 -> String.format(Locale.US, "%.1fk", absUnits / 1_000.0)
                else -> String.format(Locale.US, "%.0f", absUnits)
            }
        }.replace(".0", "")
        return "$sign${currency.symbol}$num"
    }

    fun formatEditableAmount(cents: Long, currency: CurrencyOption): String {
        if (cents <= 0L) return ""
        return if (!currency.hasDecimals) {
            (cents / 100L).toString()
        } else {
            val whole = cents / 100L
            val frac = cents % 100L
            if (frac == 0L) whole.toString()
            else String.format(Locale.US, "%d.%02d", whole, frac)
        }
    }

    fun parseAmountToCents(raw: String): Long? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        // Support inline calculator expressions seamlessly if user hits Save without pressing '='
        if (trimmed.any { it == '+' || it == '×' || it == '÷' || it == '*' || it == '/' || (it == '-' && trimmed.indexOf(it) > 0) }) {
            val eval = SafeCalculator.evaluate(trimmed) ?: return null
            if (eval <= 0.0 || eval > 1_000_000_000.0) return null
            return (eval * 100.0).roundToLong()
        }
        val cleaned = trimmed
            .replace(",", "")
            .replace("₹", "")
            .replace("$", "")
            .replace("€", "")
            .replace("£", "")
            .replace("د.إ", "")
            .replace("S$", "")
            .replace("C$", "")
            .replace("A$", "")
            .replace("CHF", "")
            .replace("¥", "")
            .trim()
        val parsed = cleaned.toDoubleOrNull() ?: return null
        if (parsed.isNaN() || parsed.isInfinite() || parsed <= 0.0 || parsed > 1_000_000_000.0) {
            return null
        }
        return (parsed * 100.0).roundToLong()
    }

    fun toCsvDecimal(cents: Long): String {
        val sign = if (cents < 0) "-" else ""
        val absCents = abs(cents)
        return String.format(Locale.US, "%s%d.%02d", sign, absCents / 100L, absCents % 100L)
    }
}
