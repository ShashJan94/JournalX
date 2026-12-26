package com.example.journalx.domain

import com.example.journalx.data.Converters

/**
 * Result of validating the editable fields of an entry.
 *
 * @property titleError Message for the title field, or `null` when valid.
 * @property bodyError Message for the body field, or `null` when valid.
 */
data class ValidationResult(
    val titleError: String? = null,
    val bodyError: String? = null,
) {
    val isValid: Boolean get() = titleError == null && bodyError == null
}

/**
 * Pure validation and normalisation rules shared by the editor UI and the unit tests.
 */
object EntryValidator {

    const val MAX_TITLE_LENGTH = 80
    const val MAX_BODY_LENGTH = 10_000
    const val MAX_TAGS = 8
    const val MAX_TAG_LENGTH = 24
    const val MAX_PHOTOS = 4

    /**
     * Checks that an entry has a usable title and body.
     *
     * @param title Raw title input.
     * @param body Raw body input.
     * @return Per-field error messages; both `null` when the entry can be saved.
     */
    fun validate(title: String, body: String): ValidationResult {
        val trimmedTitle = title.trim()
        val trimmedBody = body.trim()

        val titleError = when {
            trimmedTitle.isEmpty() -> "Give your entry a title"
            trimmedTitle.length > MAX_TITLE_LENGTH -> "Title must be at most $MAX_TITLE_LENGTH characters"
            else -> null
        }
        val bodyError = when {
            trimmedBody.isEmpty() -> "Write a few words before saving"
            trimmedBody.length > MAX_BODY_LENGTH -> "Entry must be at most $MAX_BODY_LENGTH characters"
            else -> null
        }
        return ValidationResult(titleError, bodyError)
    }

    /**
     * Turns the free-text tag field ("travel, #food, sunset") into a clean tag list:
     * lower-cased, trimmed, `#` stripped, blanks and duplicates removed,
     * limited to [MAX_TAGS] tags of at most [MAX_TAG_LENGTH] characters.
     */
    fun parseTags(raw: String): List<String> =
        raw.split(',', '#', '，')
            .map { it.trim().lowercase().replace(Regex("\\s+"), " ") }
            .map { it.replace(Converters.SEPARATOR, "") }
            .filter { it.isNotEmpty() && it.length <= MAX_TAG_LENGTH }
            .distinct()
            .take(MAX_TAGS)

    /** Renders a stored tag list back into the comma-separated editor input. */
    fun formatTags(tags: List<String>): String = tags.joinToString(", ")
}
