package com.ruzhan.app.notifications

import com.ruzhan.app.calendar.core.JalaliDate
import java.time.Instant
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JalaliDateNotificationTest {
    @Test
    fun formatterUsesJalaliWeekdayMonthAndPersianDigits() {
        assertEquals("جمعه، ۲۷ آذر ۱۴۰۵", JalaliDateNotificationFormatter.format(JalaliDate(1405, 9, 27)))
    }

    @Test
    fun nextRefreshIsNextLocalMidnightInRequestedTimezone() {
        val now = Instant.parse("2025-01-02T10:15:00Z").toEpochMilli()
        val expected = Instant.parse("2025-01-03T00:00:00Z").toEpochMilli()
        assertEquals(expected, NextLocalMidnight.calculate(now, TimeZone.getTimeZone("UTC")))
    }

    @Test
    fun nextMidnightRespectsDaylightSavingTransition() {
        val now = Instant.parse("2025-03-29T22:30:00Z").toEpochMilli()
        val expected = Instant.parse("2025-03-29T23:00:00Z").toEpochMilli()
        assertEquals(expected, NextLocalMidnight.calculate(now, TimeZone.getTimeZone("Europe/Berlin")))
    }

    @Test
    fun nextMidnightIsAlwaysInTheFuture() {
        val now = Instant.parse("2025-10-26T01:30:00Z").toEpochMilli()
        assertTrue(NextLocalMidnight.calculate(now, TimeZone.getTimeZone("Europe/Berlin")) > now)
    }
}
