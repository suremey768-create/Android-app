package com.ruzhan.app.notifications

import com.ruzhan.app.calendar.core.GregorianCalendarCore
import com.ruzhan.app.data.local.EventReminderEntity
import com.ruzhan.app.data.local.EventReminderSettingsEntity
import com.ruzhan.app.data.local.ReminderPreferencesEntity
import com.ruzhan.app.events.CalendarEvent
import com.ruzhan.app.events.EventType
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone

internal data class PlannedEventReminder(
    val key: String,
    val title: String,
    val dateJdn: Int,
    val triggerAtMillis: Long,
)

internal object EventReminderPlanner {
    fun plan(
        event: CalendarEvent,
        settings: EventReminderSettingsEntity?,
        reminders: List<EventReminderEntity>,
        preferences: ReminderPreferencesEntity,
        nowMillis: Long,
        timeZone: TimeZone,
    ): List<PlannedEventReminder> {
        if (!preferences.enabled || settings?.mode == "DISABLED") return emptyList()
        val mode = settings?.mode ?: "INHERIT"
        val configured = when (mode) {
            "INHERIT" -> emptyList()
            "CUSTOM" -> reminders
            else -> return emptyList()
        }
        val candidates = if (mode == "INHERIT") {
            if (event.type == EventType.TIMED) {
                listOf(Triple("default-timed", "OFFSET_BEFORE", preferences.timedOffsetMinutes))
            } else {
                listOf(Triple("default-all-day", "ALL_DAY_AT", preferences.allDayMinuteOfDay))
            }
        } else {
            configured.map { Triple(it.id, it.triggerKind, it.offsetMinutes ?: it.minuteOfDay ?: -1) }
        }
        return candidates.mapNotNull { (id, kind, value) ->
            val trigger = when {
                event.type == EventType.TIMED && kind == "OFFSET_BEFORE" &&
                    value in 1..525600 && event.startMinute != null ->
                    eventTimeMillis(event.dateJdn, event.startMinute, timeZone) - value * 60_000L
                event.type == EventType.ALL_DAY && kind == "ALL_DAY_AT" && value in 0..1439 ->
                    eventTimeMillis(event.dateJdn, value, timeZone)
                else -> null
            } ?: return@mapNotNull null
            if (trigger <= nowMillis) return@mapNotNull null
            PlannedEventReminder(
                key = "${event.id}:$id",
                title = event.title,
                dateJdn = event.dateJdn,
                triggerAtMillis = trigger,
            )
        }.sortedBy { it.triggerAtMillis }
    }

    private fun eventTimeMillis(dateJdn: Int, minuteOfDay: Int, timeZone: TimeZone): Long {
        val date = GregorianCalendarCore.fromJdn(dateJdn.toLong())
        return GregorianCalendar(timeZone, Locale.ROOT).apply {
            isLenient = false
            clear()
            set(Calendar.YEAR, date.year)
            set(Calendar.MONTH, date.month - 1)
            set(Calendar.DAY_OF_MONTH, date.day)
            set(Calendar.HOUR_OF_DAY, minuteOfDay / 60)
            set(Calendar.MINUTE, minuteOfDay % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}
