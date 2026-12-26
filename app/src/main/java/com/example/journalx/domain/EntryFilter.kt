package com.example.journalx.domain

import com.example.journalx.data.EntryMood
import com.example.journalx.data.JournalEntry

/**
 * In-memory search and mood filter applied to the entry stream on the overview screen.
 * Keeping it pure makes the behaviour easy to unit test and instant for typical journal sizes.
 */
object EntryFilter {

    /**
     * @param entries Entries in display order.
     * @param query Case-insensitive text matched against title, body and tags.
     * @param mood When non-null, only entries with exactly this mood are kept.
     * @return Entries matching both criteria while preserving their original order.
     */
    fun apply(
        entries: List<JournalEntry>,
        query: String = "",
        mood: EntryMood? = null,
    ): List<JournalEntry> {
        val needle = query.trim().lowercase()
        return entries.filter { entry ->
            val matchesMood = mood == null || entry.mood == mood
            val matchesQuery = needle.isEmpty() ||
                entry.title.lowercase().contains(needle) ||
                entry.body.lowercase().contains(needle) ||
                entry.tags.any { it.contains(needle) }
            matchesMood && matchesQuery
        }
    }
}
