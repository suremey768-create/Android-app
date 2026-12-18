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
import android.os.Build
import com.ruzhan.app.MainActivity
import com.ruzhan.app.calendar.core.DeviceLocalDateProvider
import com.ruzhan.app.calendar.core.GregorianCalendarCore
import com.ruzhan.app.calendar.core.JalaliCalendarCandidate
import com.ruzhan.app.calendar.core.JalaliDate
import java.util.Calendar
import java.util.TimeZone

object JalaliDateNotification {
    private const val PREFERENCES = "ruzhan_preferences"
    private const val ENABLED_KEY = "jalali_date_notification_enabled"
    private const val CHANNEL_ID = "jalali_date_status"
    private const val NOTIFICATION_ID = 1405
    private const val REFRESH_ACTION = "com.ruzhan.app.action.REFRESH_JALALI_DATE"

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .getBoolean(ENABLED_KEY, false)

    fun enable(context: Context) {
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .edit().putBoolean(ENABLED_KEY, true).apply()
        refresh(context)
    }

    fun disable(context: Context) {
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .edit().putBoolean(ENABLED_KEY, false).apply()
        notificationManager(context).cancel(NOTIFICATION_ID)
        alarmManager(context).cancel(refreshPendingIntent(context))
    }

    fun refresh(context: Context) {
        if (!isEnabled(context)) return
        if (!hasNotificationPermission(context)) {
            notificationManager(context).cancel(NOTIFICATION_ID)
            alarmManager(context).cancel(refreshPendingIntent(context))
            return
        }
        createChannel(context)
        showNotification(context)
        scheduleNextRefresh(context)
    }

    internal fun hasNotificationPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    private fun showNotification(context: Context) {
        val gregorian = DeviceLocalDateProvider.today()
        val jdn = GregorianCalendarCore.toJdn(gregorian.year, gregorian.month, gregorian.day)
        val jalali = JalaliCalendarCandidate.fromJdn(jdn)
        val dateText = JalaliDateNotificationFormatter.format(jalali)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context, NOTIFICATION_ID, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, CHANNEL_ID)
        } else {
            Notification.Builder(context).setPriority(Notification.PRIORITY_LOW)
        }
        builder.setSmallIcon(android.R.drawable.ic_menu_my_calendar)
            .setContentTitle("تاریخ شمسی امروز")
            .setContentText(dateText)
            .setStyle(Notification.BigTextStyle().bigText(dateText))
            .setContentIntent(contentIntent)
            .setOngoing(true)
            .setAutoCancel(false)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setDefaults(0)
            .setSound(null)
            .setVibrate(longArrayOf(0))
        notificationManager(context).notify(NOTIFICATION_ID, builder.build())
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(CHANNEL_ID, "تاریخ شمسی", NotificationManager.IMPORTANCE_LOW).apply {
            description = "نمایش بی‌صدای تاریخ و روز هفته شمسی"
            setSound(null, null)
            enableVibration(false)
            enableLights(false)
            setShowBadge(false)
        }
        notificationManager(context).createNotificationChannel(channel)
    }

    private fun scheduleNextRefresh(context: Context) {
        val nextMidnight = NextLocalMidnight.calculate(System.currentTimeMillis(), TimeZone.getDefault())
        alarmManager(context).setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP, nextMidnight, refreshPendingIntent(context),
        )
    }

    private fun refreshPendingIntent(context: Context): PendingIntent =
        PendingIntent.getBroadcast(
            context, NOTIFICATION_ID,
            Intent(context, JalaliDateNotificationReceiver::class.java).setAction(REFRESH_ACTION),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    private fun notificationManager(context: Context) =
        context.getSystemService(NotificationManager::class.java)

    private fun alarmManager(context: Context) =
        context.getSystemService(AlarmManager::class.java)
}

class JalaliDateNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        JalaliDateNotification.refresh(context)
    }
}

internal object NextLocalMidnight {
    fun calculate(nowMillis: Long, timeZone: TimeZone): Long {
        val calendar = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }
}

internal object JalaliDateNotificationFormatter {
    fun format(date: JalaliDate): String {
        val weekday = JalaliCalendarCandidate.WEEKDAY_NAMES_FA[
            JalaliCalendarCandidate.dayOfWeek(date.year, date.month, date.day)
        ]
        val month = JalaliCalendarCandidate.MONTH_NAMES_FA[date.month - 1]
        return "$weekday، ${persianDigits(date.day)} $month ${persianDigits(date.year)}"
    }

    private fun persianDigits(value: Int): String =
        value.toString().map { char ->
            if (char in '0'..'9') ('۰'.code + char.code - '0'.code).toChar() else char
        }.joinToString("")
}
