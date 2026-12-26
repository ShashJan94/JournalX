package com.example.journalx.data

import androidx.room.TypeConverter

/**
 * Room type converters for the non-primitive columns of [JournalEntry].
 *
 * Lists are flattened with the ASCII "unit separator" character (U+001F), which
 * [com.example.journalx.domain.EntryValidator] strips from user input, so the
 * encoding is loss-free and easier to inspect than JSON.
 */
class Converters {

    @TypeConverter
    fun moodToString(mood: EntryMood): String = mood.name

    @TypeConverter
    fun stringToMood(value: String?): EntryMood = EntryMood.fromName(value)

    @TypeConverter
    fun listToString(values: List<String>): String = values.joinToString(SEPARATOR)

    @TypeConverter
    fun stringToList(value: String?): List<String> =
        if (value.isNullOrEmpty()) emptyList() else value.split(SEPARATOR).filter { it.isNotEmpty() }

    companion object {
        const val SEPARATOR = "\u001F"
    }
}
