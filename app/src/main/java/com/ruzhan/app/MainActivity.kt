package com.ruzhan.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.ruzhan.app.calendar.core.DeviceLocalDateProvider
import com.ruzhan.app.calendar.core.GregorianCalendarCore
import com.ruzhan.app.calendar.core.JalaliCalendarCandidate
import com.ruzhan.app.calendar.core.JalaliDate
import com.ruzhan.app.data.local.RuzhanDatabaseProvider
import com.ruzhan.app.events.HolidayRepository
import com.ruzhan.app.events.LocalEventRepository
import com.ruzhan.app.events.LocalCategoryRepository
import com.ruzhan.app.notifications.JalaliDateNotification
import com.ruzhan.app.notifications.EventReminderScheduler
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.ruzhan.app.ui.calendar.CalendarScreen
import com.ruzhan.app.ui.theme.RuzhanTheme
import com.ruzhan.app.ui.theme.RuzhanThemeMode

class MainActivity : ComponentActivity() {
    private companion object {
        const val PREFERENCES_NAME = "ruzhan_preferences"
        const val THEME_MODE_KEY = "theme_mode"
    }

    private var today by mutableStateOf<JalaliDate?>(null)
    private var themeMode by mutableStateOf(RuzhanThemeMode.SYSTEM)
    private var dateNotificationEnabled by mutableStateOf(false)
    private var eventReminderPermissionGranted by mutableStateOf(false)

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                JalaliDateNotification.enable(applicationContext)
                dateNotificationEnabled = true
            } else {
                JalaliDateNotification.disable(applicationContext)
                dateNotificationEnabled = false
            }
        }
    private val eventReminderPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            eventReminderPermissionGranted = granted
            if (granted) rescheduleEventReminders()
        }

    private lateinit var eventRepository: LocalEventRepository
    private lateinit var categoryRepository: LocalCategoryRepository
    private lateinit var holidayRepository: HolidayRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        refreshToday()
        themeMode = loadThemeMode()
        dateNotificationEnabled = JalaliDateNotification.isEnabled(this)
        eventReminderPermissionGranted = hasEventReminderPermission()
        JalaliDateNotification.refresh(this)
        val database = RuzhanDatabaseProvider.get(applicationContext)
        eventRepository = LocalEventRepository(database.eventDao(), recurrenceDao = database.recurrenceDao())
        categoryRepository = LocalCategoryRepository(database.categoryDao())
        holidayRepository = HolidayRepository(database.holidayDao())
        setContent {
            today?.let { currentDate ->
                androidx.compose.runtime.CompositionLocalProvider(
                    LocalLayoutDirection provides LayoutDirection.Rtl,
                ) {
                    RuzhanTheme(mode = themeMode) {
                        CalendarScreen(
                            today = currentDate,
                            themeMode = themeMode,
                            onThemeModeChange = ::saveThemeMode,
                            eventRepository = eventRepository,
                            categoryRepository = categoryRepository,
                            holidayRepository = holidayRepository,
                            dateNotificationEnabled = dateNotificationEnabled,
                            onDateNotificationToggle = ::applyDateNotificationToggle,
                            onReminderScheduleChanged = ::rescheduleEventReminders,
                            reminderDao = database.reminderDao(),
                            notificationPermissionGranted = eventReminderPermissionGranted,
                            onRequestReminderNotificationPermission = ::requestEventReminderPermission,
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshToday()
        dateNotificationEnabled = JalaliDateNotification.isEnabled(this)
        eventReminderPermissionGranted = hasEventReminderPermission()
        JalaliDateNotification.refresh(this)
        lifecycleScope.launch(Dispatchers.IO) {
            EventReminderScheduler.reschedule(applicationContext, RuzhanDatabaseProvider.get(applicationContext))
        }
    }

    private fun hasEventReminderPermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    private fun requestEventReminderPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasEventReminderPermission()) {
            eventReminderPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun rescheduleEventReminders() {
        lifecycleScope.launch(Dispatchers.IO) {
            EventReminderScheduler.reschedule(applicationContext, RuzhanDatabaseProvider.get(applicationContext))
        }
    }

    private fun applyDateNotificationToggle(enabled: Boolean) {
        if (!enabled) {
            JalaliDateNotification.disable(applicationContext)
            dateNotificationEnabled = false
            return
        }
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            return
        }
        JalaliDateNotification.enable(applicationContext)
        dateNotificationEnabled = true
    }

    private fun loadThemeMode(): RuzhanThemeMode {
        val storedValue = getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE)
            .getString(THEME_MODE_KEY, null)
        return RuzhanThemeMode.fromStoredValue(storedValue)
    }

    private fun saveThemeMode(mode: RuzhanThemeMode) {
        getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE)
            .edit()
            .putString(THEME_MODE_KEY, mode.storageValue)
            .apply()
        themeMode = mode
    }

    private fun refreshToday() {
        val gregorianToday = DeviceLocalDateProvider.today()
        val todayJdn = GregorianCalendarCore.toJdn(
            gregorianToday.year,
            gregorianToday.month,
            gregorianToday.day,
        )
        today = JalaliCalendarCandidate.fromJdn(todayJdn)
    }
}
