package com.ruzhan.app.calendar.core

/**
 * Converts a supported Jalali civil date to its proleptic Gregorian equivalent.
 * Both calendars use the same integer Julian Day Number as the conversion boundary.
 */
object JalaliGregorianConverter {
    fun toGregorian(date: JalaliDate): GregorianDate {
        val jdn = JalaliCalendarCandidate.toJdn(date.year, date.month, date.day)
        return GregorianCalendarCore.fromJdn(jdn)
    }
}
