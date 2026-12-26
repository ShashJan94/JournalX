package com.example.journalx.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/** Unit tests for [DateFormats]: deterministic formatting and relative timestamps. */
class DateFormatsTest {

    private fun millisOf(dateTime: LocalDateTime): Long =
        dateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    private val sample = millisOf(LocalDateTime.of(2026, 12, 26, 12, 0))

    @Test
    fun dayNumberFormatsDayOfMonth() {
        assertEquals("26", DateFormats.dayNumber(sample))
    }

    @Test
    fun monthShortIsUpperCaseThreeLetters() {
        assertEquals("DEC", DateFormats.monthShort(sample))
    }

    @Test
    fun fullDateUsesWeekdayDayMonthYear() {
        assertEquals("Saturday, 26 December 2026", DateFormats.fullDate(sample))
    }

    @Test
    fun shortDateIsCompact() {
        assertEquals("26 Dec 2026", DateFormats.shortDate(sample))
    }

    @Test
    fun timeIsTwentyFourHour() {
        assertEquals("12:00", DateFormats.time(sample))
    }

    @Test
    fun relativeTimestampsWithinTheLastWeek() {
        val now = sample
        assertEquals("Just now", DateFormats.relative(now - 30_000, now))
        assertEquals("5 min ago", DateFormats.relative(now - 5 * 60_000, now))
        assertEquals("3 h ago", DateFormats.relative(now - 3 * 60 * 60_000, now))
        assertEquals("Yesterday", DateFormats.relative(now - 30 * 60 * 60_000, now))
        assertEquals("4 days ago", DateFormats.relative(now - 4 * 24 * 60 * 60_000, now))
    }

    @Test
    fun relativeTimestampFallsBackToShortDateForOlderEntries() {
        val now = sample
        assertEquals("26 Nov 2026", DateFormats.relative(now - 30L * 24 * 60 * 60_000, now))
    }

    @Test
    fun relativeTimestampOfNowIsJustNow() {
        assertEquals("Just now", DateFormats.relative(sample, sample))
    }
}
