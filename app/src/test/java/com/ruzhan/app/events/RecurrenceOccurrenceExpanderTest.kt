package com.ruzhan.app.events

import com.ruzhan.app.data.local.EventEntity
import com.ruzhan.app.data.local.RecurrenceExceptionEntity
import com.ruzhan.app.data.local.RecurrenceSeriesEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecurrenceOccurrenceExpanderTest {
    private val master = EventEntity(
        id = "series-1", title = "جلسه", description = null,
        dateJdn = 2_460_000, eventType = "ALL_DAY",
        startMinute = null, endMinute = null, createdAt = 10L, updatedAt = 10L,
    )
    private val series = RecurrenceSeriesEntity(
        eventId = master.id, frequency = "DAILY", interval = 1,
        weekdaysMask = 0, endDateJdn = null, occurrenceCount = null,
    )

    @Test fun expandsMasterIntoStableVirtualOccurrence() {
        val events = RecurrenceOccurrenceExpander.forDate(master, series, emptyList(), master.dateJdn + 2)
        assertEquals(1, events.size)
        assertEquals("جلسه", events.single().title)
        assertEquals("${master.id}@${master.dateJdn + 2}", events.single().id)
        assertEquals(master.id, events.single().recurrenceSeriesId)
        assertEquals(master.dateJdn + 2, events.single().originalOccurrenceJdn)
    }

    @Test fun cancellationSuppressesOnlyItsOriginalOccurrence() {
        val cancelled = exception(master.dateJdn + 1, "CANCELLED")
        assertTrue(RecurrenceOccurrenceExpander.forDate(master, series, listOf(cancelled), master.dateJdn + 1).isEmpty())
        assertEquals(1, RecurrenceOccurrenceExpander.forDate(master, series, listOf(cancelled), master.dateJdn + 2).size)
    }

    @Test fun movedOverrideAppearsOnNewDateAndKeepsOriginalKey() {
        val original = master.dateJdn + 1
        val movedTo = master.dateJdn + 4
        val override = exception(original, "OVERRIDE").copy(
            title = "جلسه جابه‌جا شده",
            dateJdn = movedTo,
            eventType = "ALL_DAY",
            createdAt = 20L,
            updatedAt = 21L,
        )
        val events = RecurrenceOccurrenceExpander.forDate(master, series, listOf(override), movedTo)
        // The moved occurrence coexists with the independently scheduled occurrence on movedTo.
        assertEquals(2, events.size)
        val moved = events.single { it.isRecurrenceOverride }
        assertEquals(movedTo, moved.dateJdn)
        assertEquals(original, moved.originalOccurrenceJdn)
        assertEquals("جلسه جابه‌جا شده", moved.title)
        assertTrue(events.any { !it.isRecurrenceOverride && it.originalOccurrenceJdn == movedTo })
    }

    @Test fun movedOverrideDoesNotRemainOnOriginalDate() {
        val original = master.dateJdn + 1
        val override = exception(original, "OVERRIDE").copy(
            title = "جابجا", dateJdn = master.dateJdn + 4, eventType = "ALL_DAY",
        )
        assertTrue(RecurrenceOccurrenceExpander.forDate(master, series, listOf(override), original).isEmpty())
    }

    private fun exception(day: Int, type: String) = RecurrenceExceptionEntity(
        seriesEventId = master.id,
        originalOccurrenceJdn = day,
        exceptionType = type,
        title = null, description = null, dateJdn = null, eventType = null,
        startMinute = null, endMinute = null, categoryId = null,
        createdAt = null, updatedAt = null,
    )
}
