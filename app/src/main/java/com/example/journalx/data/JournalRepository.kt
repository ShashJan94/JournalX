package com.example.journalx.data

import kotlinx.coroutines.flow.Flow

/**
 * Single point of access to journal entries for the UI and view-model layers.
 *
 * The interface hides Room behind a small, mockable contract: unit tests can
 * substitute a fake [JournalDao] without an Android device.
 */
interface JournalRepository {

    /** Stream of all entries, newest first. */
    fun observeEntries(): Flow<List<JournalEntry>>

    /** Stream of one entry, or `null` if it was deleted. */
    fun observeEntry(id: Long): Flow<JournalEntry?>

    /** One-shot read of one entry. */
    suspend fun getEntry(id: Long): JournalEntry?

    /** Stores a new entry, stamping it with the current time, and returns its id. */
    suspend fun add(entry: JournalEntry): Long

    /** Stores changes to an existing entry and refreshes `updatedAt`. */
    suspend fun update(entry: JournalEntry)

    /** Deletes the entry with the given id. */
    suspend fun delete(id: Long)
}

/**
 * Room-backed [JournalRepository].
 *
 * @param dao Persistence gateway.
 * @param clock Time source; injectable so tests can pin timestamps.
 */
class RoomJournalRepository(
    private val dao: JournalDao,
    private val clock: () -> Long = System::currentTimeMillis,
) : JournalRepository {

    override fun observeEntries(): Flow<List<JournalEntry>> = dao.observeAll()

    override fun observeEntry(id: Long): Flow<JournalEntry?> = dao.observeById(id)

    override suspend fun getEntry(id: Long): JournalEntry? = dao.getById(id)

    override suspend fun add(entry: JournalEntry): Long {
        val now = clock()
        return dao.insert(entry.copy(id = 0, createdAt = now, updatedAt = now))
    }

    override suspend fun update(entry: JournalEntry) {
        dao.update(entry.copy(updatedAt = clock()))
    }

    override suspend fun delete(id: Long) = dao.deleteById(id)
}
