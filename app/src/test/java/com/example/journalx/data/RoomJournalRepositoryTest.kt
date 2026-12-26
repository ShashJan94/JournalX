package com.example.journalx.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * In-memory fake of [JournalDao] so the repository layer can be unit tested on the JVM
 * without Room or an Android device.
 */
private class FakeJournalDao : JournalDao {
    private val entries = MutableStateFlow<List<JournalEntry>>(emptyList())
    private var nextId = 1L

    override fun observeAll(): Flow<List<JournalEntry>> = entries.map { list ->
        list.sortedWith(compareByDescending<JournalEntry> { it.createdAt }.thenByDescending { it.id })
    }

    override fun observeById(id: Long): Flow<JournalEntry?> =
        entries.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun getById(id: Long): JournalEntry? = entries.value.firstOrNull { it.id == id }

    override suspend fun insert(entry: JournalEntry): Long {
        val id = nextId++
        entries.value = entries.value + entry.copy(id = id)
        return id
    }

    override suspend fun update(entry: JournalEntry) {
        entries.value = entries.value.map { if (it.id == entry.id) entry else it }
    }

    override suspend fun deleteById(id: Long) {
        entries.value = entries.value.filterNot { it.id == id }
    }

    override suspend fun count(): Int = entries.value.size
}

/** Unit tests for [RoomJournalRepository]: CRUD wiring and timestamp handling. */
class RoomJournalRepositoryTest {

    private val dao = FakeJournalDao()
    private var now = 1_000L
    private val repository = RoomJournalRepository(dao, clock = { now })

    private fun entry(title: String = "Title", body: String = "Body") =
        JournalEntry(title = title, body = body)

    @Test
    fun addStampsTimestampsAndIgnoresSuppliedId() = runTest {
        val id = repository.add(entry().copy(id = 99, createdAt = 5, updatedAt = 5))
        assertEquals(1L, id)
        val stored = repository.getEntry(id)
        assertNotNull(stored)
        assertEquals(1_000L, stored!!.createdAt)
        assertEquals(1_000L, stored.updatedAt)
    }

    @Test
    fun addReturnsIncreasingIds() = runTest {
        val first = repository.add(entry())
        val second = repository.add(entry())
        assertEquals(1L, first)
        assertEquals(2L, second)
    }

    @Test
    fun updateRefreshesUpdatedAtOnly() = runTest {
        val id = repository.add(entry())
        now = 5_000L
        val stored = repository.getEntry(id)!!
        repository.update(stored.copy(title = "Changed", mood = EntryMood.JOYFUL))

        val updated = repository.getEntry(id)!!
        assertEquals("Changed", updated.title)
        assertEquals(EntryMood.JOYFUL, updated.mood)
        assertEquals(1_000L, updated.createdAt)
        assertEquals(5_000L, updated.updatedAt)
        assertEquals(1, dao.count())
    }

    @Test
    fun deleteRemovesEntry() = runTest {
        val id = repository.add(entry())
        repository.delete(id)
        assertNull(repository.getEntry(id))
        assertEquals(0, dao.count())
    }

    @Test
    fun observeEntriesOrdersNewestFirst() = runTest {
        now = 100L
        repository.add(entry("oldest"))
        now = 300L
        repository.add(entry("newest"))
        now = 200L
        repository.add(entry("middle"))

        val titles = repository.observeEntries().first().map { it.title }
        assertEquals(listOf("newest", "middle", "oldest"), titles)
    }

    @Test
    fun observeEntryEmitsNullAfterDelete() = runTest {
        val id = repository.add(entry())
        assertEquals("Title", repository.observeEntry(id).first()?.title)

        repository.delete(id)
        assertNull(repository.observeEntry(id).first())
    }

    @Test
    fun observeEntryEmitsNullForMissingId() = runTest {
        assertNull(repository.observeEntry(42L).first())
    }

    @Test
    fun observeEntriesEmitsUpdates() = runTest {
        val id = repository.add(entry("Before"))
        val collected = mutableListOf<String>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) {
            repository.observeEntries().collect { list -> list.forEach { collected.add(it.title) } }
        }
        repository.update(repository.getEntry(id)!!.copy(title = "After"))
        job.cancel()

        assertEquals("Before", collected.first())
        assertEquals("After", collected.last())
    }
}
