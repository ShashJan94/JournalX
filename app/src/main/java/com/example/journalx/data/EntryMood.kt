package com.example.journalx.data

/**
 * The emotional tone a writer attaches to a journal entry.
 *
 * The enum is persisted by [name] (see [Converters]) so that new moods can be added
 * later without breaking existing rows; unknown stored values fall back to [REFLECTIVE].
 */
enum class EntryMood(val label: String) {
    JOYFUL("Joyful"),
    GRATEFUL("Grateful"),
    CALM("Calm"),
    EXCITED("Excited"),
    REFLECTIVE("Reflective"),
    MELANCHOLY("Melancholy");

    companion object {
        /** Safely resolves a stored mood name, falling back to [REFLECTIVE] for unknown values. */
        fun fromName(name: String?): EntryMood =
            entries.firstOrNull { it.name == name } ?: REFLECTIVE
    }
}
