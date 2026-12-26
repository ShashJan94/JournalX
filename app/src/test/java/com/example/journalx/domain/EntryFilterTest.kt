package com.example.journalx.domain

import com.example.journalx.data.EntryMood
import com.example.journalx.data.JournalEntry
import org.junit.Assert.assertEquals
import org.junit.Test

/** Unit tests for [EntryFilter]: free-text search and mood filtering. */
class EntryFilterTest {

    private val entries = listOf(
        entry(1, "Sunset at the river", "The sky turned orange over the water.", EntryMood.JOYFUL, listOf("nature", "sunset")),
        entry(2, "Morning run", "Five kilometres before breakfast.", EntryMood.EXCITED, listOf("sport")),
        entry(3, "Slow Sunday", "Tea, a book and rain on the window.", EntryMood.CALM, listOf("books")),
    )

    private fun entry(
        id: Long,
        title: String,
        body: String,
        mood: EntryMood,
        tags: List<String>,
    ) = JournalEntry(id = id, title = title, body = body, mood = mood, tags = tags, createdAt = id, updatedAt = id)

    @Test
    fun blankQueryReturnsEverything() {
        assertEquals(entries, EntryFilter.apply(entries, query = "   ", mood = null))
    }

    @Test
    fun queryMatchesTitleCaseInsensitively() {
        val result = EntryFilter.apply(entries, query = "SUNSET")
        assertEquals(listOf(1L), result.map { it.id })
    }

    @Test
    fun queryMatchesBody() {
        val result = EntryFilter.apply(entries, query = "rain")
        assertEquals(listOf(3L), result.map { it.id })
    }

    @Test
    fun queryMatchesTags() {
        val result = EntryFilter.apply(entries, query = "sport")
        assertEquals(listOf(2L), result.map { it.id })
    }

    @Test
    fun moodFilterKeepsOnlySelectedMood() {
        val result = EntryFilter.apply(entries, mood = EntryMood.CALM)
        assertEquals(listOf(3L), result.map { it.id })
    }

    @Test
    fun queryAndMoodFilterCombine() {
        val result = EntryFilter.apply(entries, query = "sky", mood = EntryMood.CALM)
        assertEquals(emptyList<Long>(), result.map { it.id })

        val match = EntryFilter.apply(entries, query = "sky", mood = EntryMood.JOYFUL)
        assertEquals(listOf(1L), match.map { it.id })
    }

    @Test
    fun noMatchReturnsEmptyList() {
        assertEquals(emptyList<JournalEntry>(), EntryFilter.apply(entries, query = "volcano"))
    }

    @Test
    fun emptyInputReturnsEmptyList() {
        assertEquals(emptyList<JournalEntry>(), EntryFilter.apply(emptyList(), query = "anything"))
    }

    @Test
    fun orderIsPreserved() {
        val result = EntryFilter.apply(entries, query = "e")
        assertEquals(entries.map { it.id }, result.map { it.id })
    }
}
