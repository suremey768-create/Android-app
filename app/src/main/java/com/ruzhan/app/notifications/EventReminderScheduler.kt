package com.ruzhan.app.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import com.ruzhan.app.MainActivity
import com.ruzhan.app.calendar.core.DeviceLocalDateProvider
import com.ruzhan.app.calendar.core.GregorianCalendarCore
import com.ruzhan.app.data.local.EventEntity
import com.ruzhan.app.data.local.ReminderPreferencesEntity
import com.ruzhan.app.data.local.RuzhanDatabase
import com.ruzhan.app.events.CalendarEvent
import com.ruzhan.app.events.EventType
import com.ruzhan.app.events.RecurrenceCalculator
import com.ruzhan.app.events.toDomainRule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.TimeZone

object EventReminderScheduler {
    private const val PREFS = "ruzhan_event_reminders"
    private const val SCHEDULED_KEYS = "scheduled_keys"
    private const val CHANNEL_ID = "event_reminders"
    private const val NOTIFICATION_ID_BASE = 42000
    private const val ACTION_SHOW = "com.ruzhan.app.action.SHOW_EVENT_REMINDER"
    private const val ACTION_MAINTENANCE = "com.ruzhan.app.action.REFRESH_EVENT_REMINDERS"
    private const val MAX_PENDING_ALARMS = 400
    private const val HORIZON_DAYS = 366
    private val rescheduleMutex = Mutex()

    suspend fun reschedule(context: Context, database: RuzhanDatabase, nowMillis: Long = System.currentTimeMillis()) {
        rescheduleMutex.withLock {
            rescheduleLocked(context, database, nowMillis)
        }
    }

    private suspend fun rescheduleLocked(context: Context, database: RuzhanDatabase, nowMillis: Long) {
        val app = context.applicationContext
        if (!hasPermission(app)) {
            cancelPrevious(app)
            cancelMaintenance(app)
            return
        }
        createChannel(app)
        val reminderDao = database.reminderDao()
        val preferences = reminderDao.getPreferences() ?: ReminderPreferencesEntity().also {
            reminderDao.putPreferences(it)
        }
        if (!preferences.enabled) {
            cancelPrevious(app)
            cancelMaintenance(app)
            return
        }
        scheduleMaintenance(app, nowMillis)

        val allEvents = database.eventDao().observeAll().first()
        val settings = reminderDao.getAllSettings().associateBy { it.eventId }
        val reminders = reminderDao.getAllReminders().groupBy { it.eventId }
        val zone = TimeZone.getDefault()
        val today = DeviceLocalDateProvider.today(nowMillis, zone)
        val todayJdn = GregorianCalendarCore.toJdn(today.year, today.month, today.day).toInt()
        val throughJdn = todayJdn + HORIZON_DAYS
        val series = database.recurrenceDao().getAllSeries().associateBy { it.eventId }
        val eventsById = allEvents.associateBy { it.id }
        val expanded = mutableMapOf<String, CalendarEvent>()

        allEvents.filter { it.id !in series }.forEach { row ->
            if (row.dateJdn in todayJdn..throughJdn) expanded[row.id] = row.toCalendarEvent()
        }

        series.values.forEach { ruleEntity ->
            val master = eventsById[ruleEntity.eventId] ?: return@forEach
            val rule = runCatching { ruleEntity.toDomainRule() }.getOrNull() ?: return@forEach
            val exceptions = database.recurrenceDao().getExceptions(master.id)
            val occurrenceDates = runCatching {
                RecurrenceCalculator.occurrencesBetween(master.dateJdn, rule, todayJdn, throughJdn)
            }.getOrDefault(emptyList())
            val movedOverrideDates = exceptions.asSequence()
                .filter { it.exceptionType == "OVERRIDE" }
                .mapNotNull { it.dateJdn }
                .filter { it in todayJdn..throughJdn }
                .toList()
            (occurrenceDates + movedOverrideDates).distinct().forEach { day ->
                val occurrences = runCatching {
                    com.ruzhan.app.events.RecurrenceOccurrenceExpander.forDate(master, ruleEntity, exceptions, day)
                }.getOrDefault(emptyList())
                occurrences.forEach { expanded[it.id] = it }
            }
        }

        val planned = expanded.values.flatMap { event ->
            val ownerId = event.recurrenceSeriesId ?: event.id
            EventReminderPlanner.plan(
                event = event,
                settings = settings[ownerId],
                reminders = reminders[ownerId].orEmpty(),
                preferences = preferences,
                nowMillis = nowMillis,
                timeZone = zone,
            )
        }.sortedBy { it.triggerAtMillis }.take(MAX_PENDING_ALARMS)

        val manager = app.getSystemService(AlarmManager::class.java)
        val preferencesStore = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val previousKeys = preferencesStore.getStringSet(SCHEDULED_KEYS, emptySet()).orEmpty().toSet()
        val scheduled = ReminderScheduleReplacement.replace(
            previousKeys = previousKeys,
            items = planned,
            keyOf = { item -> "${item.key}:${item.triggerAtMillis}" },
            schedule = { item, generationKey ->
                // Include the trigger in the PendingIntent identity. A changed reminder
                // can be installed before its previous alarm is cancelled.
                val pending = alarmPendingIntent(app, generationKey, item.title, item.dateJdn)
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, item.triggerAtMillis, pending)
            },
            cancel = { key -> manager.cancel(alarmPendingIntent(app, key, "", 0)) },
        )
        preferencesStore.edit().putStringSet(SCHEDULED_KEYS, scheduled).apply()
    }

    /**
     * Rolls the 366-day scheduling window forward even when the user does not reopen the app.
     * This is intentionally inexact and does not require the exact-alarm permission.
     */
    private fun scheduleMaintenance(context: Context, nowMillis: Long) {
        val nextMidnight = NextLocalMidnight.calculate(nowMillis, TimeZone.getDefault())
        context.getSystemService(AlarmManager::class.java).setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP, nextMidnight, maintenancePendingIntent(context),
        )
    }

    private fun cancelMaintenance(context: Context) {
        context.getSystemService(AlarmManager::class.java)
            .cancel(maintenancePendingIntent(context))
    }

    private fun maintenancePendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, EventReminderReceiver::class.java)
            .setAction(ACTION_MAINTENANCE)
            .setData(Uri.parse("ruzhan://event-reminder-maintenance"))
        return PendingIntent.getBroadcast(
            context, 41999, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun cancelPrevious(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val keys = prefs.getStringSet(SCHEDULED_KEYS, emptySet()).orEmpty().toList()
        val manager = context.getSystemService(AlarmManager::class.java)
        keys.forEach { key -> manager.cancel(alarmPendingIntent(context, key, "", 0)) }
        prefs.edit().remove(SCHEDULED_KEYS).apply()
    }

    private fun alarmPendingIntent(context: Context, key: String, title: String, dateJdn: Int): PendingIntent {
        val intent = Intent(context, EventReminderReceiver::class.java)
            .setAction(ACTION_SHOW)
            .setData(Uri.parse("ruzhan://event-reminder/$key"))
            .putExtra("reminder_key", key)
            .putExtra("event_title", title)
            .putExtra("event_date_jdn", dateJdn)
        return PendingIntent.getBroadcast(
            context, key.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    internal fun show(context: Context, intent: Intent) {
        if (!hasPermission(context)) return
        createChannel(context)
        val title = intent.getStringExtra("event_title").orEmpty().ifBlank { "یادآور رویداد" }
        val dateJdn = intent.getIntExtra("event_date_jdn", 0)
        val notificationContent = EventReminderNotificationContentFormatter.format(dateJdn, title)
        val open = PendingIntent.getActivity(
            context, NOTIFICATION_ID_BASE + title.hashCode(),
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, CHANNEL_ID)
        } else {
            Notification.Builder(context).setPriority(Notification.PRIORITY_DEFAULT)
        }
        builder.setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(notificationContent.dateHeading)
            .setContentText(notificationContent.eventTitle)
            .setStyle(Notification.BigTextStyle().bigText(notificationContent.eventTitle))
            .setContentIntent(open)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        runCatching {
            NotificationManagerCompat.from(context).notify(
                NOTIFICATION_ID_BASE + intent.getStringExtra("reminder_key").hashCode(),
                builder.build(),
            )
        }
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(CHANNEL_ID, "یادآور رویدادها", NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "اعلان‌های یادآوری رویدادهای تقویم"
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun hasPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    private fun EventEntity.toCalendarEvent() = CalendarEvent(
        id = id, title = title, description = description, dateJdn = dateJdn,
        type = EventType.valueOf(eventType), startMinute = startMinute, endMinute = endMinute,
        createdAt = createdAt, updatedAt = updatedAt, categoryId = categoryId,
    )
}

class EventReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val received = intent ?: return
        if (received.action == "com.ruzhan.app.action.SHOW_EVENT_REMINDER") {
            EventReminderScheduler.show(context, received)
        }
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val database = com.ruzhan.app.data.local.RuzhanDatabaseProvider.get(context)
                EventReminderScheduler.reschedule(context, database)
            } finally {
                pending.finish()
            }
        }
    }
}


internal data class EventReminderNotificationContent(
    val dateHeading: String,
    val eventTitle: String,
)

internal object EventReminderNotificationContentFormatter {
    fun format(dateJdn: Int, eventTitle: String): EventReminderNotificationContent {
        val dateHeading = runCatching {
            val date = com.ruzhan.app.calendar.core.JalaliCalendarCandidate.fromJdn(dateJdn.toLong())
            JalaliDateNotificationFormatter.format(date)
        }.getOrDefault("یادآور رویداد")
        return EventReminderNotificationContent(
            dateHeading = dateHeading,
            eventTitle = eventTitle,
        )
    }
}
