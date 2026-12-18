package com.ruzhan.app.notifications

import com.ruzhan.app.data.local.EventReminderEntity
import com.ruzhan.app.data.local.EventReminderSettingsEntity
import com.ruzhan.app.data.local.ReminderPreferencesEntity
import com.ruzhan.app.events.CalendarEvent
import com.ruzhan.app.events.EventType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone

class EventReminderPlannerTest {
    private val zone = TimeZone.getTimeZone("UTC")
    private val now = GregorianCalendar(2026, Calendar.DECEMBER, 18, 8, 0, 0).timeInMillis
    private val dateJdn = com.ruzhan.app.calendar.core.GregorianCalendarCore.toJdn(2026, 12, 18).toInt()
    private val preferences = ReminderPreferencesEntity()

    @Test
    fun timedEventInheritsTenMinuteDefault() {
        val event = event(EventType.TIMED, 9 * 60)
        val result = EventReminderPlanner.plan(event, null, emptyList(), preferences, now, zone)
        assertEquals(1, result.size)
        assertEquals(now + 50 * 60_000L, result.single().triggerAtMillis)
    }

    @Test
    fun allDayEventUsesNineAmLocalDefault() {
        val event = event(EventType.ALL_DAY, null)
        val result = EventReminderPlanner.plan(event, null, emptyList(), preferences, now, zone)
        assertEquals(1, result.size)
        assertEquals(now + 60 * 60_000L, result.single().triggerAtMillis)
    }

    @Test
    fun customTimedEventSupportsMultipleOffsets() {
        // Both triggers must be in the future; a 60-minute reminder for a 9 AM
        // event lands exactly at "now" and is intentionally filtered out.
        val event = event(EventType.TIMED, 10 * 60)
        val reminders = listOf(
            EventReminderEntity("ten", event.id, "OFFSET_BEFORE", 10, null, 0),
            EventReminderEntity("hour", event.id, "OFFSET_BEFORE", 60, null, 1),
        )
        val result = EventReminderPlanner.plan(
            event, EventReminderSettingsEntity(event.id, "CUSTOM"), reminders, preferences, now, zone,
        )
        assertEquals(2, result.size)
        assertTrue(result[0].triggerAtMillis < result[1].triggerAtMillis)
    }

    @Test
    fun disabledEventAndDisabledGlobalPreferenceProduceNoReminders() {
        val event = event(EventType.TIMED, 9 * 60)
        assertTrue(
            EventReminderPlanner.plan(
                event, EventReminderSettingsEntity(event.id, "DISABLED"), emptyList(), preferences, now, zone,
            ).isEmpty(),
        )
        assertTrue(
            EventReminderPlanner.plan(
                event, null, emptyList(), preferences.copy(enabled = false), now, zone,
            ).isEmpty(),
        )
    }

    @Test
    fun remindersInThePastAreNotScheduled() {
        val event = event(EventType.TIMED, 8 * 60 + 5)
        assertTrue(EventReminderPlanner.plan(event, null, emptyList(), preferences, now, zone).isEmpty())
    }

    private fun event(type: EventType, start: Int?) = CalendarEvent(
        id = "event-1", title = "آزمون", description = null, dateJdn = dateJdn,
        type = type, startMinute = start, endMinute = null,
        createdAt = 1, updatedAt = 1,
    )
}
