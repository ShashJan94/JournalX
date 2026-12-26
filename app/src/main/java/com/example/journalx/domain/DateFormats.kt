package com.example.journalx.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Date and time formatting helpers used across the UI.
 * All formatters use [Locale.ENGLISH] so output is deterministic and testable.
 */
object DateFormats {

    private val dayFormatter = DateTimeFormatter.ofPattern("d", Locale.ENGLISH)
    private val monthShortFormatter = DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH)
    private val fullDateFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH)
    private val shortDateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)

    private fun toLocalDate(epochMillis: Long, zone: ZoneId = ZoneId.systemDefault()): LocalDate =
        Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate()

    /** Day of month, e.g. "26" — used inside the calendar-style date badge. */
    fun dayNumber(epochMillis: Long): String = toLocalDate(epochMillis).format(dayFormatter)

    /** Upper-case short month, e.g. "DEC" — used inside the calendar-style date badge. */
    fun monthShort(epochMillis: Long): String =
        toLocalDate(epochMillis).format(monthShortFormatter).uppercase(Locale.ENGLISH)

    /** Full date, e.g. "Friday, 26 December 2026". */
    fun fullDate(epochMillis: Long): String = toLocalDate(epochMillis).format(fullDateFormatter)

    /** Compact date, e.g. "26 Dec 2026". */
    fun shortDate(epochMillis: Long): String = toLocalDate(epochMillis).format(shortDateFormatter)

    /** 24-hour time, e.g. "14:05". */
    fun time(epochMillis: Long): String =
        Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).format(timeFormatter)

    /**
     * Human-friendly timestamp for cards: "Just now", "12 min ago", "3 h ago",
     * "Yesterday", "4 days ago"; older entries fall back to [shortDate].
     */
    fun relative(epochMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val diff = nowMillis - epochMillis
        val minute = 60_000L
        val hour = 60 * minute
        val day = 24 * hour
        return when {
            diff < minute -> "Just now"
            diff < hour -> "${diff / minute} min ago"
            diff < day -> "${diff / hour} h ago"
            diff < 2 * day -> "Yesterday"
            diff < 7 * day -> "${diff / day} days ago"
            else -> shortDate(epochMillis)
        }
    }
}
