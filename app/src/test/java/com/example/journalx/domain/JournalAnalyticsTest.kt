package com.example.journalx.domain

import com.example.journalx.data.EntryMood
import com.example.journalx.data.JournalEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

/** Unit tests for [JournalAnalytics]: words, streaks, mood mix, tags and "On this day". */
class JournalAnalyticsTest {

    private val zone: ZoneId = ZoneOffset.UTC

    private fun millis(date: LocalDate): Long =
        date.atStartOfDay(zone).toInstant().toEpochMilli()

    private fun entry(
        date: LocalDate,
        title: String = "Entry",
        body: String = "one two three",
        mood: EntryMood = EntryMood.CALM,
        tags: List<String> = emptyList(),
    ) = JournalEntry(
        id = 0,
        title = title,
        body = body,
        mood = mood,
        tags = tags,
        createdAt = millis(date),
        updatedAt = millis(date),
    )

    // --- wordCount ---------------------------------------------------------

    @Test
    fun wordCountCountsWhitespaceSeparatedWords() {
        assertEquals(0, JournalAnalytics.wordCount("   "))
        assertEquals(1, JournalAnalytics.wordCount("Hello"))
        assertEquals(4, JournalAnalytics.wordCount("Hello wonderful\nworld today"))
        assertEquals(3, JournalAnalytics.wordCount("  spaced   out   text  "))
    }

    // --- currentStreak -----------------------------------------------------

    @Test
    fun currentStreakIsZeroWithNoEntries() {
        assertEquals(0, JournalAnalytics.currentStreak(emptySet(), LocalDate.of(2026, 12, 26)))
    }

    @Test
    fun currentStreakCountsConsecutiveDaysEndingToday() {
        val today = LocalDate.of(2026, 12, 26)
        val days = setOf(today, today.minusDays(1), today.minusDays(2))
        assertEquals(3, JournalAnalytics.currentStreak(days, today))
    }

    @Test
    fun streakSurvivesIfTodayIsNotWrittenYet() {
        val today = LocalDate.of(2026, 12, 26)
        val days = setOf(today.minusDays(1), today.minusDays(2))
        assertEquals(2, JournalAnalytics.currentStreak(days, today))
    }

    @Test
    fun streakIsZeroWhenLastEntryIsOlderThanYesterday() {
        val today = LocalDate.of(2026, 12, 26)
        val days = setOf(today.minusDays(2), today.minusDays(3))
        assertEquals(0, JournalAnalytics.currentStreak(days, today))
    }

    @Test
    fun streakStopsAtGap() {
        val today = LocalDate.of(2026, 12, 26)
        val days = setOf(today, today.minusDays(1), today.minusDays(3))
        assertEquals(2, JournalAnalytics.currentStreak(days, today))
    }

    // --- longestStreak -----------------------------------------------------

    @Test
    fun longestStreakFindsLongestRun() {
        val start = LocalDate.of(2026, 1, 1)
        val days = setOf(
            start, start.plusDays(1),
            start.plusDays(5), start.plusDays(6), start.plusDays(7), start.plusDays(8),
            start.plusDays(12),
        )
        assertEquals(4, JournalAnalytics.longestStreak(days))
    }

    @Test
    fun longestStreakIsZeroWithoutEntries() {
        assertEquals(0, JournalAnalytics.longestStreak(emptySet()))
    }

    @Test
    fun longestStreakWorksForSingleDay() {
        assertEquals(1, JournalAnalytics.longestStreak(setOf(LocalDate.of(2026, 5, 5))))
    }

    // --- moodCounts / topTags ---------------------------------------------

    @Test
    fun moodCountsAreSortedByFrequency() {
        val entries = listOf(
            entry(LocalDate.of(2026, 12, 1), mood = EntryMood.CALM),
            entry(LocalDate.of(2026, 12, 2), mood = EntryMood.JOYFUL),
            entry(LocalDate.of(2026, 12, 3), mood = EntryMood.JOYFUL),
            entry(LocalDate.of(2026, 12, 4), mood = EntryMood.CALM),
            entry(LocalDate.of(2026, 12, 5), mood = EntryMood.JOYFUL),
            entry(LocalDate.of(2026, 12, 6), mood = EntryMood.MELANCHOLY),
        )
        val counts = JournalAnalytics.moodCounts(entries)
        assertEquals(EntryMood.JOYFUL to 3, counts[0])
        assertEquals(EntryMood.CALM to 2, counts[1])
        assertEquals(EntryMood.MELANCHOLY to 1, counts[2])
    }

    @Test
    fun topTagsCountsAndSorts() {
        val entries = listOf(
            entry(LocalDate.of(2026, 12, 1), tags = listOf("travel", "sunset")),
            entry(LocalDate.of(2026, 12, 2), tags = listOf("travel", "food")),
            entry(LocalDate.of(2026, 12, 3), tags = listOf("travel")),
            entry(LocalDate.of(2026, 12, 4), tags = listOf("sunset")),
        )
        val tags = JournalAnalytics.topTags(entries, limit = 3)
        assertEquals(listOf("travel" to 3, "sunset" to 2, "food" to 1), tags)
    }

    @Test
    fun topTagsRespectsLimit() {
        val entries = listOf(entry(LocalDate.of(2026, 12, 1), tags = listOf("a", "b", "c", "d", "e", "f")))
        assertEquals(5, JournalAnalytics.topTags(entries).size)
    }

    // --- stats -------------------------------------------------------------

    @Test
    fun statsAggregateAllNumbers() {
        val today = LocalDate.of(2026, 12, 26)
        val entries = listOf(
            entry(today, body = "one two", mood = EntryMood.JOYFUL, tags = listOf("x")),
            entry(today.minusDays(1), body = "three four five", mood = EntryMood.CALM),
        )
        val stats = JournalAnalytics.stats(entries, today = today, zone = zone)
        assertEquals(2, stats.totalEntries)
        assertEquals(5, stats.totalWords)
        assertEquals(2, stats.currentStreak)
        assertEquals(2, stats.longestStreak)
        assertEquals(listOf("x" to 1), stats.topTags)
        assertEquals(2, stats.moodCounts.sumOf { it.second })
    }

    @Test
    fun statsOfEmptyJournalAreZeroed() {
        val stats = JournalAnalytics.stats(emptyList(), today = LocalDate.of(2026, 12, 26), zone = zone)
        assertEquals(0, stats.totalEntries)
        assertEquals(0, stats.totalWords)
        assertEquals(0, stats.currentStreak)
        assertEquals(0, stats.longestStreak)
        assertTrue(stats.moodCounts.isEmpty())
        assertTrue(stats.topTags.isEmpty())
    }

    // --- onThisDay ---------------------------------------------------------

    @Test
    fun onThisDayFindsPreviousYearsSameDate() {
        val today = LocalDate.of(2026, 12, 26)
        val entries = listOf(
            entry(LocalDate.of(2024, 12, 26), title = "Two years ago"),
            entry(LocalDate.of(2025, 12, 26), title = "Last year"),
            entry(LocalDate.of(2026, 12, 26), title = "Today"),
            entry(LocalDate.of(2025, 12, 27), title = "Tomorrow"),
        )
        val result = JournalAnalytics.onThisDay(entries, today = today, zone = zone)
        assertEquals(listOf("Two years ago", "Last year"), result.map { it.title })
    }

    @Test
    fun onThisDayIsEmptyWhenNothingMatches() {
        val entries = listOf(entry(LocalDate.of(2025, 3, 3)))
        assertTrue(JournalAnalytics.onThisDay(entries, today = LocalDate.of(2026, 12, 26), zone = zone).isEmpty())
    }
}
