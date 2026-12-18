package com.ruzhan.app.events
import com.ruzhan.app.data.local.EventDao
import com.ruzhan.app.data.local.EventEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class LocalEventRepositoryTest {
    private class FakeDao : EventDao {
        private val data = linkedMapOf<String, EventEntity>()
        private val streams = mutableMapOf<Int, MutableStateFlow<List<EventEntity>>>()
        private val allEvents = MutableStateFlow(sortedAll())

        override fun observeForDate(dateJdn: Int): Flow<List<EventEntity>> =
            streams.getOrPut(dateJdn) { MutableStateFlow(list(dateJdn)) }

        override fun observeAll(): Flow<List<EventEntity>> = allEvents

        override fun observeFiltered(
            query: String,
            categoryId: String?,
            fromJdn: Int?,
            throughJdn: Int?,
        ): Flow<List<EventEntity>> = observeAll().map { events ->
            events.filter { event ->
                (query.isEmpty() || normalizePersianSearchText(event.title).contains(query, ignoreCase = true)) &&
                    (categoryId == null || event.categoryId == categoryId) &&
                    (fromJdn == null || event.dateJdn >= fromJdn) &&
                    (throughJdn == null || event.dateJdn <= throughJdn)
            }
        }

        override suspend fun getForDate(dateJdn: Int) = list(dateJdn)
        override suspend fun findById(id: String) = data[id]
        override suspend fun insert(event: EventEntity) {
            check(event.id !in data)
            data[event.id] = event
            publish(event.dateJdn)
        }
        override suspend fun update(event: EventEntity): Int {
            val old = data[event.id] ?: return 0
            data[event.id] = event
            publish(old.dateJdn)
            publish(event.dateJdn)
            return 1
        }
        override suspend fun deleteById(id: String): Int {
            val old = data.remove(id) ?: return 0
            publish(old.dateJdn)
            return 1
        }
        private fun sortedAll() = data.values.sortedWith(
            compareBy<EventEntity> { it.dateJdn }
                .thenBy { if (it.eventType == "ALL_DAY") 0 else 1 }
                .thenBy { it.startMinute ?: -1 }
                .thenBy { it.createdAt }
                .thenBy { it.id },
        )

        private fun list(day: Int) = sortedAll().filter { it.dateJdn == day }

        private fun publish(day: Int) {
            streams[day]?.value = list(day)
            allEvents.value = sortedAll()
        }
    }

    private val day = EventValidator.MIN_DATE_JDN
    private val dao = FakeDao()
    private var now = 100L
    private var serial = 0
    private val repo = LocalEventRepository(dao, { now }, { "id-" + (++serial) })
    private fun draft(title: String = "رویداد", type: EventType = EventType.ALL_DAY,
                      start: Int? = null, day: Int = this.day) =
        EventDraft(title, null, day, type, start, null)

    @Test fun createPersistsTrimmedTitleAndMetadata() = runBlocking {
        val saved = (repo.create(draft(" عنوان ")) as EventWriteResult.Saved).event
        assertEquals("عنوان", saved.title)
        assertEquals("id-1", saved.id)
        assertEquals(100L, saved.createdAt)
        assertEquals(100L, saved.updatedAt)
        assertNotNull(dao.findById(saved.id))
    }
    @Test fun invalidCreateDoesNotInsert() = runBlocking {
        assertEquals(EventWriteResult.Rejected(EventValidationError.EMPTY_TITLE), repo.create(draft(" ")))
        assertTrue(repo.getForDate(day).isEmpty())
    }
    @Test fun updatePreservesIdAndCreationTimestamp() = runBlocking {
        val created = (repo.create(draft()) as EventWriteResult.Saved).event
        now = 50L
        val changed = (repo.update(created.id, draft("تغییر")) as EventWriteResult.Saved).event
        assertEquals(created.id, changed.id)
        assertEquals(created.createdAt, changed.createdAt)
        assertEquals(101L, changed.updatedAt)
    }
    @Test fun updateDoesNotUpsertMissingId() = runBlocking {
        assertEquals(EventWriteResult.NotFound, repo.update("missing", draft()))
        assertTrue(repo.getForDate(day).isEmpty())
    }
    @Test fun invalidUpdateLeavesExistingValueUntouched() = runBlocking {
        val created = (repo.create(draft()) as EventWriteResult.Saved).event
        assertEquals(EventWriteResult.Rejected(EventValidationError.EMPTY_TITLE), repo.update(created.id, draft(" ")))
        assertEquals("رویداد", dao.findById(created.id)?.title)
    }
    @Test fun updateTimestampIsMonotonic() = runBlocking {
        val created = (repo.create(draft()) as EventWriteResult.Saved).event
        now = 500L
        val first = (repo.update(created.id, draft("اول")) as EventWriteResult.Saved).event
        now = 200L
        val second = (repo.update(created.id, draft("دوم")) as EventWriteResult.Saved).event
        assertEquals(first.updatedAt + 1, second.updatedAt)
    }
    @Test fun deleteExistingReturnsTrue() = runBlocking {
        val event = (repo.create(draft()) as EventWriteResult.Saved).event
        assertTrue(repo.delete(event.id))
        assertNull(dao.findById(event.id))
    }
    @Test fun deleteMissingReturnsFalse() = runBlocking { assertFalse(repo.delete("missing")) }
    @Test fun queryOnlyReturnsRequestedDate() = runBlocking {
        repo.create(draft(day = day))
        repo.create(draft(day = day + 1))
        assertEquals(1, repo.getForDate(day).size)
    }
    @Test fun allDaySortsBeforeTimedAndTimedSortsByStart() = runBlocking {
        repo.create(draft("دیرتر", EventType.TIMED, 600))
        repo.create(draft("تمام‌روز"))
        repo.create(draft("زودتر", EventType.TIMED, 540))
        assertEquals(listOf("تمام‌روز", "زودتر", "دیرتر"), repo.getForDate(day).map { it.title })
    }
    @Test fun flowPublishesInsertedRows() = runBlocking {
        val emissions = mutableListOf<List<CalendarEvent>>()
        val job = launch(start = CoroutineStart.UNDISPATCHED) {
            repo.observeForDate(day).take(2).toList(emissions)
        }
        repo.create(draft())
        job.join()
        assertEquals(2, emissions.size)
        assertEquals(0, emissions[0].size)
        assertEquals(1, emissions[1].size)
    }
    @Test fun generatedIdsAreDistinct() = runBlocking {
        val a = (repo.create(draft()) as EventWriteResult.Saved).event
        val b = (repo.create(draft()) as EventWriteResult.Saved).event
        assertNotEquals(a.id, b.id)
    }

    @Test fun searchNormalizesArabicYehAndPersianHalfSpace() = runBlocking {
        val saved = (repo.create(draft("يادداشت‌کاری")) as EventWriteResult.Saved).event
        val results = repo.observeFiltered("یادداشت کاری", null, null, null).first()
        assertEquals(listOf(saved.id), results.map { it.id })
    }

    @Test fun storageFailureFallbackPropagatesCoroutineCancellation() = runBlocking {
        val cancellation = CancellationException("test cancellation")
        val thrown = try {
            withStorageFailureFallback(
                onFailure = { "storage fallback" },
                operation = { throw cancellation },
            )
            null
        } catch (error: CancellationException) {
            error
        }
        assertSame(cancellation, thrown)
    }

    @Test fun storageFailureFallbackConvertsOrdinaryStorageErrors() = runBlocking {
        val result = withStorageFailureFallback(
            onFailure = { "storage fallback" },
            operation = { throw IllegalStateException("database unavailable") },
        )
        assertEquals("storage fallback", result)
    }
}
