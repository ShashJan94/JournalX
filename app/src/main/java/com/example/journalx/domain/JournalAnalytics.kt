package com.example.journalx.domain

import com.example.journalx.data.EntryMood
import com.example.journalx.data.JournalEntry
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Aggregate numbers derived from all journal entries, shown on the overview header
 * and the insights dashboard.
 */
data class JournalStats(
    val totalEntries: Int = 0,
    val totalWords: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val moodCounts: List<Pair<EntryMood, Int>> = emptyList(),
    val topTags: List<Pair<String, Int>> = emptyList(),
)

/**
 * Pure analytics over a list of entries: word counts, writing streaks, mood distribution
 * and tag frequencies. No Android dependencies, so everything here is covered by JVM unit tests.
 */
object JournalAnalytics {

    /**
     * Computes all dashboard statistics.
     *
     * @param entries All stored entries.
     * @param today "Today" used as the anchor for the streak; injectable for tests.
     * @param zone Time zone used to map timestamps to calendar days.
     */
    fun stats(
        entries: List<JournalEntry>,
        today: LocalDate = LocalDate.now(),
        zone: ZoneId = ZoneId.systemDefault(),
    ): JournalStats {
        val days = entries.map { Instant.ofEpochMilli(it.createdAt).atZone(zone).toLocalDate() }.toSet()
        return JournalStats(
            totalEntries = entries.size,
            totalWords = entries.sumOf { wordCount(it.body) },
            currentStreak = currentStreak(days, today),
            longestStreak = longestStreak(days),
            moodCounts = moodCounts(entries),
            topTags = topTags(entries),
        )
    }

    /** Number of whitespace-separated words in [text]. */
    fun wordCount(text: String): Int =
        text.trim().split(Regex("\\s+")).count { it.isNotEmpty() }

    /**
     * Length of the current writing streak in days.
     *
     * The streak ends on the last day with an entry; it survives until the end of the
     * following day, so a writer who has not yet written today keeps yesterday's streak.
     */
    fun currentStreak(days: Set<LocalDate>, today: LocalDate): Int {
        var cursor = if (today in days) today else today.minusDays(1)
        if (cursor !in days) return 0
        var streak = 0
        while (cursor in days) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    /** Length of the longest run of consecutive days that contain at least one entry. */
    fun longestStreak(days: Set<LocalDate>): Int {
        var longest = 0
        for (day in days) {
            if (day.minusDays(1) in days) continue // not the start of a run
            var run = 0
            var cursor = day
            while (cursor in days) {
                run++
                cursor = cursor.plusDays(1)
            }
            if (run > longest) longest = run
        }
        return longest
    }

    /** Entry count per mood, most frequent first (ties broken by declaration order). */
    fun moodCounts(entries: List<JournalEntry>): List<Pair<EntryMood, Int>> =
        entries.groupingBy { it.mood }.eachCount()
            .toList()
            .sortedWith(compareByDescending<Pair<EntryMood, Int>> { it.second }.thenBy { it.first.ordinal })

    /** Most used tags, highest count first (ties alphabetical), capped at [limit]. */
    fun topTags(entries: List<JournalEntry>, limit: Int = 5): List<Pair<String, Int>> =
        entries.flatMap { it.tags }.groupingBy { it }.eachCount()
            .toList()
            .sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first })
            .take(limit)

    /**
     * Returns entries written on the same calendar day-of-year as [today] in previous years,
     * powering the "On this day" flashback section.
     */
    fun onThisDay(
        entries: List<JournalEntry>,
        today: LocalDate = LocalDate.now(),
        zone: ZoneId = ZoneId.systemDefault(),
    ): List<JournalEntry> = entries.filter { entry ->
        val date = Instant.ofEpochMilli(entry.createdAt).atZone(zone).toLocalDate()
        date.month == today.month && date.dayOfMonth == today.dayOfMonth && date.year < today.year
    }
}
