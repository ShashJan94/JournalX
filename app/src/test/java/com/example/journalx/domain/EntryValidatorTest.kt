package com.example.journalx.domain

import com.example.journalx.data.Converters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit tests for [EntryValidator]: field validation and tag normalisation. */
class EntryValidatorTest {

    @Test
    fun validEntryHasNoErrors() {
        val result = EntryValidator.validate("Sunset at the river", "The sky turned orange.")
        assertTrue(result.isValid)
        assertNull(result.titleError)
        assertNull(result.bodyError)
    }

    @Test
    fun blankTitleIsRejected() {
        val result = EntryValidator.validate("   ", "Some body")
        assertFalse(result.isValid)
        assertEquals("Give your entry a title", result.titleError)
        assertNull(result.bodyError)
    }

    @Test
    fun tooLongTitleIsRejected() {
        val result = EntryValidator.validate("a".repeat(EntryValidator.MAX_TITLE_LENGTH + 1), "Body")
        assertFalse(result.isValid)
        assertEquals("Title must be at most 80 characters", result.titleError)
    }

    @Test
    fun blankBodyIsRejected() {
        val result = EntryValidator.validate("Title", " \n ")
        assertFalse(result.isValid)
        assertNull(result.titleError)
        assertEquals("Write a few words before saving", result.bodyError)
    }

    @Test
    fun tooLongBodyIsRejected() {
        val result = EntryValidator.validate("Title", "b".repeat(EntryValidator.MAX_BODY_LENGTH + 1))
        assertFalse(result.isValid)
        assertEquals("Entry must be at most 10000 characters", result.bodyError)
    }

    @Test
    fun bothErrorsAreReportedTogether() {
        val result = EntryValidator.validate("", "")
        assertFalse(result.isValid)
        assertEquals("Give your entry a title", result.titleError)
        assertEquals("Write a few words before saving", result.bodyError)
    }

    @Test
    fun parseTagsNormalisesInput() {
        val tags = EntryValidator.parseTags("  Travel, #FOOD ,  sunset   walk , travel ")
        assertEquals(listOf("travel", "food", "sunset walk"), tags)
    }

    @Test
    fun parseTagsDropsBlanksAndOverlongEntries() {
        val raw = " , #, " + "x".repeat(EntryValidator.MAX_TAG_LENGTH + 1) + ", ok"
        assertEquals(listOf("ok"), EntryValidator.parseTags(raw))
    }

    @Test
    fun parseTagsStripsListSeparatorCharacter() {
        val tags = EntryValidator.parseTags("a${Converters.SEPARATOR}b")
        assertEquals(listOf("ab"), tags)
    }

    @Test
    fun parseTagsIsCappedAtMaxTags() {
        val raw = (1..20).joinToString(",") { "tag$it" }
        assertEquals(EntryValidator.MAX_TAGS, EntryValidator.parseTags(raw).size)
    }

    @Test
    fun parseTagsHandlesFullWidthComma() {
        assertEquals(listOf("one", "two"), EntryValidator.parseTags("one，two"))
    }

    @Test
    fun formatTagsRoundTrips() {
        val tags = listOf("travel", "sunset walk")
        assertEquals("travel, sunset walk", EntryValidator.formatTags(tags))
        assertEquals(tags, EntryValidator.parseTags(EntryValidator.formatTags(tags)))
    }

    @Test
    fun emptyTagInputProducesNoTags() {
        assertTrue(EntryValidator.parseTags("   ").isEmpty())
    }
}
