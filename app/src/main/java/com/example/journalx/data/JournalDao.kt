package com.example.journalx.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data-access object for journal entries.
 *
 * Read operations return [Flow]s so the UI re-renders automatically whenever the
 * underlying table changes; write operations are suspending and run off the main thread.
 */
@Dao
interface JournalDao {

    /** All entries, newest first. */
    @Query("SELECT * FROM entries ORDER BY createdAt DESC, id DESC")
    fun observeAll(): Flow<List<JournalEntry>>

    /** A single entry as a stream, emitting `null` when it does not exist (any more). */
    @Query("SELECT * FROM entries WHERE id = :id")
    fun observeById(id: Long): Flow<JournalEntry?>

    /** One-shot read used when opening the editor. */
    @Query("SELECT * FROM entries WHERE id = :id")
    suspend fun getById(id: Long): JournalEntry?

    /** Inserts a new entry and returns its generated id. */
    @Insert
    suspend fun insert(entry: JournalEntry): Long

    /** Updates an existing entry. */
    @Update
    suspend fun update(entry: JournalEntry)

    /** Deletes the entry with the given id. */
    @Query("DELETE FROM entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    /** Number of stored entries. */
    @Query("SELECT COUNT(*) FROM entries")
    suspend fun count(): Int
}
