package com.example.journalx.data

import org.junit.Assert.assertEquals
import org.junit.Test

/** Unit tests for [Converters] and [EntryMood.fromName]. */
class ConvertersTest {

    private val converters = Converters()

    @Test
    fun moodRoundTripsThroughItsName() {
        EntryMood.entries.forEach { mood ->
            assertEquals(mood, converters.stringToMood(converters.moodToString(mood)))
        }
    }

    @Test
    fun unknownMoodFallsBackToReflective() {
        assertEquals(EntryMood.REFLECTIVE, converters.stringToMood("NOSTALGIC"))
    }

    @Test
    fun nullMoodFallsBackToReflective() {
        assertEquals(EntryMood.REFLECTIVE, converters.stringToMood(null))
    }

    @Test
    fun listRoundTrips() {
        val tags = listOf("travel", "sunset walk", "food")
        assertEquals(tags, converters.stringToList(converters.listToString(tags)))
    }

    @Test
    fun emptyListRoundTrips() {
        assertEquals(emptyList<String>(), converters.stringToList(converters.listToString(emptyList())))
    }

    @Test
    fun nullListBecomesEmpty() {
        assertEquals(emptyList<String>(), converters.stringToList(null))
    }

    @Test
    fun listEncodingUsesUnitSeparator() {
        assertEquals("a\u001Fb", converters.listToString(listOf("a", "b")))
    }
}
