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
import com.ruzhan.app.ui.calendar.CalendarScreen
import com.ruzhan.app.ui.theme.RuzhanTheme

class MainActivity : ComponentActivity() {
    private var today by mutableStateOf<JalaliDate?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        refreshToday()
        setContent {
            today?.let { currentDate ->
                androidx.compose.runtime.CompositionLocalProvider(
                    LocalLayoutDirection provides LayoutDirection.Rtl,
                ) {
                    RuzhanTheme {
                        CalendarScreen(today = currentDate)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshToday()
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
