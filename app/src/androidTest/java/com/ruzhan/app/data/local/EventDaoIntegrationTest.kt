package com.ruzhan.app.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ruzhan.app.events.EventDraft
import com.ruzhan.app.events.EventType
import com.ruzhan.app.events.EventValidator
import com.ruzhan.app.events.EventWriteResult
import com.ruzhan.app.events.LocalEventRepository
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EventDaoIntegrationTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private lateinit var database: RuzhanDatabase
    private lateinit var dao: EventDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(context, RuzhanDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.eventDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndQueryOnlyReturnsRowsForRequestedJdn() = runBlocking {
        dao.insert(event(id = "today", date = 100))
        dao.insert(event(id = "tomorrow", date = 101))
        assertEquals(listOf("today"), dao.getForDate(100).map { it.id })
        assertEquals(listOf("tomorrow"), dao.getForDate(101).map { it.id })
    }

    @Test
    fun queryOrdersAllDayBeforeTimedAndTimedByStartMinute() = runBlocking {
        dao.insert(event(id = "late", type = "TIMED", start = 900, created = 1))
        dao.insert(event(id = "all-day", type = "ALL_DAY", start = null, created = 9))
        dao.insert(event(id = "early", type = "TIMED", start = 480, created = 2))
        assertEquals(listOf("all-day", "early", "late"), dao.getForDate(100).map { it.id })
    }

    @Test
    fun updateDeleteAndMissingRowsUseExpectedRowCounts() = runBlocking {
        dao.insert(event(id = "existing"))
        assertEquals(1, dao.update(event(id = "existing", title = "Updated")))
        assertEquals("Updated", dao.findById("existing")?.title)
        assertEquals(0, dao.update(event(id = "missing")))
        assertEquals(1, dao.deleteById("existing"))
        assertEquals(0, dao.deleteById("existing"))
        assertNull(dao.findById("existing"))
    }

    @Test
    fun observedFlowReflectsDatabaseChanges() = runBlocking {
        assertTrue(dao.observeForDate(100).first().isEmpty())
        dao.insert(event(id = "flow-row"))
        assertEquals(listOf("flow-row"), dao.observeForDate(100).first().map { it.id })
        dao.deleteById("flow-row")
        assertTrue(dao.observeForDate(100).first().isEmpty())
    }

    @Test
    fun dataSurvivesClosingAndReopeningDatabase() = runBlocking {
        val databaseName = "ruzhan-room-${UUID.randomUUID()}.db"
        context.deleteDatabase(databaseName)
        val first = Room.databaseBuilder(context, RuzhanDatabase::class.java, databaseName)
            .allowMainThreadQueries()
            .build()
        try {
            first.eventDao().insert(event(id = "durable", title = "Persistent"))
        } finally {
            first.close()
        }

        val reopened = Room.databaseBuilder(context, RuzhanDatabase::class.java, databaseName)
            .allowMainThreadQueries()
            .build()
        try {
            assertEquals("Persistent", reopened.eventDao().findById("durable")?.title)
        } finally {
            reopened.close()
            context.deleteDatabase(databaseName)
        }
    }

    @Test
    fun repositoryCreateUpdateDeleteRoundTripsThroughRoom() = runBlocking {
        val repository = LocalEventRepository(
            dao = dao,
            clock = { 1_000L },
            idFactory = { "repository-event" },
        )
        val date = EventValidator.MIN_DATE_JDN

        val created = repository.create(
            EventDraft(
                title = "  جلسه  ",
                description = "  توضیح  ",
                dateJdn = date,
                type = EventType.ALL_DAY,
            ),
        ) as EventWriteResult.Saved

        assertEquals("جلسه", created.event.title)
        assertEquals("توضیح", created.event.description)
        assertEquals(1, dao.getForDate(date).size)

        val updated = repository.update(
            created.event.id,
            EventDraft(
                title = "جلسه ویرایش‌شده",
                description = null,
                dateJdn = date,
                type = EventType.ALL_DAY,
            ),
        ) as EventWriteResult.Saved

        assertEquals(created.event.id, updated.event.id)
        assertEquals(created.event.createdAt, updated.event.createdAt)
        assertTrue(updated.event.updatedAt > created.event.updatedAt)
        assertEquals("جلسه ویرایش‌شده", dao.findById(created.event.id)?.title)

        assertTrue(repository.delete(created.event.id))
        assertTrue(dao.getForDate(date).isEmpty())
    }

    private fun event(
        id: String,
        date: Int = 100,
        title: String = "Event",
        type: String = "ALL_DAY",
        start: Int? = null,
        created: Long = 1L,
    ) = EventEntity(
        id = id,
        title = title,
        description = null,
        dateJdn = date,
        eventType = type,
        startMinute = start,
        endMinute = null,
        createdAt = created,
        updatedAt = created,
    )
}
