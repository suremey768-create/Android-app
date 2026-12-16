package com.ruzhan.app.calendar.core

import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone

/**
 * Reads the current civil date in an explicitly supplied timezone.
 *
 * The default timezone is fetched at call time, not cached, so a timezone change
 * made in Android settings is reflected by the next call. This adapter is for
 * the device's current modern date; historical Gregorian conversion belongs
 * to [GregorianCalendarCore], which uses a proleptic Gregorian calendar.
 */
object DeviceLocalDateProvider {

    fun today(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): GregorianDate {
        val calendar = GregorianCalendar(timeZone, Locale.ROOT).apply {
            isLenient = false
            timeInMillis = nowMillis
        }
        return GregorianDate(
            year = calendar.get(Calendar.YEAR),
            month = calendar.get(Calendar.MONTH) + 1,
            day = calendar.get(Calendar.DAY_OF_MONTH),
        )
    }
}
