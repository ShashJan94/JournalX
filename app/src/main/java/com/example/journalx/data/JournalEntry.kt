package com.example.journalx.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A single journal entry stored in the local Room database.
 *
 * @property id Auto-generated primary key; `0` means "not inserted yet".
 * @property title Short headline of the memory.
 * @property body The free-text journal content.
 * @property mood Emotional tone picked by the writer.
 * @property tags Free-form labels used for filtering and the tag cloud on the dashboard.
 * @property photos File names of attached photos, stored in the app-private `filesDir/photos` directory.
 * @property createdAt Creation time in epoch milliseconds (UTC).
 * @property updatedAt Last modification time in epoch milliseconds (UTC).
 */
@Entity(tableName = "entries")
data class JournalEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val body: String,
    val mood: EntryMood = EntryMood.REFLECTIVE,
    val tags: List<String> = emptyList(),
    val photos: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)
