package com.example.data

import java.util.Calendar
import java.util.Locale

/**
 * Pure API 24-safe Gregorian date helpers using epoch days (days since 1970-01-01).
 * Avoids java.time dependencies without requiring core library desugaring.
 */
data class CivilDate(val year: Int, val month: Int, val day: Int) {
    val monthKey: String
        get() = formatMonthKey(year, month)

    fun toEpochDay(): Long = LedgerDate.toEpochDay(year, month, day)

    fun toIsoString(): String = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
}

object LedgerDate {
    private val monthNames = arrayOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    private val shortMonthNames = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )
    private val dayNames = arrayOf(
        "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
    )

    fun todayEpochDay(): Long {
        val cal = Calendar.getInstance()
        return toEpochDay(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun currentMonthKey(): String {
        val cal = Calendar.getInstance()
        return formatMonthKey(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
    }

    /** Howard Hinnant's days_from_civil algorithm (exact for all proleptic Gregorian dates). */
    fun toEpochDay(year: Int, month: Int, day: Int): Long {
        val y = year.toLong() - if (month <= 2) 1L else 0L
        val era = (if (y >= 0) y else y - 399) / 400
        val yoe = y - era * 400
        val mp = month + if (month > 2) -3 else 9
        val doy = (153L * mp + 2L) / 5L + day - 1L
        val doe = yoe * 365L + yoe / 4L - yoe / 100L + doy
        return era * 146097L + doe - 719468L
    }

    /** Howard Hinnant's civil_from_days algorithm. */
    fun fromEpochDay(epochDay: Long): CivilDate {
        val z = epochDay + 719468L
        val era = (if (z >= 0) z else z - 146096L) / 146097L
        val doe = z - era * 146097L
        val yoe = (doe - doe / 1460L + doe / 36524L - doe / 146096L) / 365L
        val y = yoe + era * 400L
        val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
        val mp = (5L * doy + 2L) / 153L
        val d = doy - (153L * mp + 2L) / 5L + 1L
        val m = mp + if (mp < 10L) 3L else -9L
        val year = y + if (m <= 2L) 1L else 0L
        return CivilDate(year.toInt(), m.toInt(), d.toInt())
    }

    fun isLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    fun daysInMonth(year: Int, month: Int): Int = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isLeapYear(year)) 29 else 28
        else -> 30
    }

    fun addDays(epochDay: Long, days: Int): Long = epochDay + days.toLong()

    fun addMonths(epochDay: Long, months: Int): Long {
        val date = fromEpochDay(epochDay)
        val totalMonths = (date.year * 12 + (date.month - 1)) + months
        val newYear = Math.floorDiv(totalMonths, 12)
        val newMonth = Math.floorMod(totalMonths, 12) + 1
        val newDay = date.day.coerceAtMost(daysInMonth(newYear, newMonth))
        return toEpochDay(newYear, newMonth, newDay)
    }

    fun addYears(epochDay: Long, years: Int): Long {
        val date = fromEpochDay(epochDay)
        val newYear = date.year + years
        val newDay = date.day.coerceAtMost(daysInMonth(newYear, date.month))
        return toEpochDay(newYear, date.month, newDay)
    }

    fun advanceByFrequency(epochDay: Long, frequency: RecurringFrequency): Long = when (frequency) {
        RecurringFrequency.WEEKLY -> addDays(epochDay, 7)
        RecurringFrequency.BIWEEKLY -> addDays(epochDay, 14)
        RecurringFrequency.MONTHLY -> addMonths(epochDay, 1)
        RecurringFrequency.YEARLY -> addYears(epochDay, 1)
    }

    fun parseMonthKey(monthKey: String): Pair<Int, Int> {
        val parts = monthKey.split("-")
        val year = parts.getOrNull(0)?.toIntOrNull() ?: fromEpochDay(todayEpochDay()).year
        val month = (parts.getOrNull(1)?.toIntOrNull() ?: fromEpochDay(todayEpochDay()).month)
            .coerceIn(1, 12)
        return year to month
    }

    fun shiftMonthKey(monthKey: String, deltaMonths: Int): String {
        val (y, m) = parseMonthKey(monthKey)
        val total = y * 12 + (m - 1) + deltaMonths
        val ny = Math.floorDiv(total, 12)
        val nm = Math.floorMod(total, 12) + 1
        return formatMonthKey(ny, nm)
    }

    fun lastSixMonthKeys(endMonthKey: String): List<String> =
        (5 downTo 0).map { offset -> shiftMonthKey(endMonthKey, -offset) }

    fun monthKeyOf(epochDay: Long): String = fromEpochDay(epochDay).monthKey

    fun formatMonthHeader(monthKey: String): String {
        val (y, m) = parseMonthKey(monthKey)
        return "${monthNames[m - 1]} $y"
    }

    fun formatMonthShort(monthKey: String): String {
        val (_, m) = parseMonthKey(monthKey)
        return shortMonthNames[m - 1]
    }

    fun formatDateShort(epochDay: Long): String {
        val d = fromEpochDay(epochDay)
        return "${shortMonthNames[d.month - 1]} ${d.day}, ${d.year}"
    }

    fun formatDateCompact(epochDay: Long): String {
        val d = fromEpochDay(epochDay)
        return "${shortMonthNames[d.month - 1]} ${d.day}"
    }

    fun formatDateGroupLabel(epochDay: Long, today: Long = todayEpochDay()): String {
        return when (epochDay) {
            today -> "Today · ${formatDateCompact(epochDay)}"
            today - 1L -> "Yesterday · ${formatDateCompact(epochDay)}"
            else -> {
                val d = fromEpochDay(epochDay)
                // 1970-01-01 was Thursday (index 4)
                val dow = Math.floorMod(epochDay + 4L, 7L).toInt()
                "${dayNames[dow]}, ${shortMonthNames[d.month - 1]} ${d.day}"
            }
        }
    }

    fun formatIsoDate(epochDay: Long): String = fromEpochDay(epochDay).toIsoString()

    fun parseIsoDate(iso: String): Long? {
        val parts = iso.trim().split("-")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        if (y !in 1970..2199 || m !in 1..12 || d !in 1..daysInMonth(y, m)) return null
        return toEpochDay(y, m, d)
    }

    fun epochDayToMillisUtc(epochDay: Long): Long = epochDay * 86_400_000L

    fun millisUtcToEpochDay(millis: Long): Long = Math.floorDiv(millis, 86_400_000L)
}

fun formatMonthKey(year: Int, month: Int): String =
    String.format(Locale.US, "%04d-%02d", year, month)
