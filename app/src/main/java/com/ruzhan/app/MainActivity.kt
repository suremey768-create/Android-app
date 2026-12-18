package com.ruzhan.app

import android.os.Bundle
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
import com.ruzhan.app.events.LocalEventRepository
import com.ruzhan.app.events.LocalCategoryRepository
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
    private lateinit var eventRepository: LocalEventRepository
    private lateinit var categoryRepository: LocalCategoryRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        refreshToday()
        themeMode = loadThemeMode()
        val database = RuzhanDatabaseProvider.get(applicationContext)
        eventRepository = LocalEventRepository(database.eventDao())
        categoryRepository = LocalCategoryRepository(database.categoryDao())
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
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshToday()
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
