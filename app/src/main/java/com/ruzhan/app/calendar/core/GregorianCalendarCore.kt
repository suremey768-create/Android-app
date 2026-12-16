package com.ruzhan.app.calendar.core

/**
 * Proleptic Gregorian date conversion for the app's civil-date adapter.
 *
 * Uses integer Julian Day Number arithmetic and has no java.time dependency,
 * so this core is usable on Android API 24+. Supported Gregorian years are 1..9999.
 * Weekday conventions are intentionally not included here.
 */
data class GregorianDate(val year: Int, val month: Int, val day: Int)

object GregorianCalendarCore {
    const val MIN_YEAR = 1
    const val MAX_YEAR = 9999

    private const val MIN_JDN = 1_721_426L // 0001-01-01, proleptic Gregorian
    private const val MAX_JDN = 5_373_484L // 9999-12-31, proleptic Gregorian

    fun isLeapYear(year: Int): Boolean {
        require(year in MIN_YEAR..MAX_YEAR) { "year out of range [$MIN_YEAR, $MAX_YEAR]: $year" }
        return year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)
    }

    fun daysInMonth(year: Int, month: Int): Int {
        require(year in MIN_YEAR..MAX_YEAR) { "year out of range [$MIN_YEAR, $MAX_YEAR]: $year" }
        return when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isLeapYear(year)) 29 else 28
            else -> throw IllegalArgumentException("month out of range [1, 12]: $month")
        }
    }

    fun isValidDate(year: Int, month: Int, day: Int): Boolean =
        year in MIN_YEAR..MAX_YEAR && month in 1..12 &&
            day >= 1 && day <= daysInMonth(year, month)

    /** Returns the integer JDN at Gregorian noon for a proleptic Gregorian civil date. */
    fun toJdn(year: Int, month: Int, day: Int): Long {
        require(isValidDate(year, month, day)) { "invalid Gregorian date: $year-$month-$day" }
        val a = (14 - month) / 12
        val y = year.toLong() + 4800L - a
        val m = month + 12 * a - 3
        return day + (153L * m + 2L) / 5L + 365L * y + y / 4L - y / 100L + y / 400L - 32_045L
    }

    /** Converts an integer JDN to a proleptic Gregorian date in years 1..9999. */
    fun fromJdn(jdn: Long): GregorianDate {
        require(jdn in MIN_JDN..MAX_JDN) { "jdn out of Gregorian range [$MIN_JDN, $MAX_JDN]: $jdn" }
        val a = jdn + 32_044L
        val b = (4L * a + 3L) / 146_097L
        val c = a - (146_097L * b) / 4L
        val d = (4L * c + 3L) / 1_461L
        val e = c - (1_461L * d) / 4L
        val m = (5L * e + 2L) / 153L
        val day = e - (153L * m + 2L) / 5L + 1L
        val month = m + 3L - 12L * (m / 10L)
        val year = 100L * b + d - 4_800L + m / 10L
        return GregorianDate(year.toInt(), month.toInt(), day.toInt())
    }
}
