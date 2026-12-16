package com.ruzhan.app.calendar.core

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GregorianCalendarCoreTest {

    @Test
    fun knownEpochAndModernAnchors_matchProlepticGregorian() {
        assertEquals(1_721_426L, GregorianCalendarCore.toJdn(1, 1, 1))
        assertEquals(GregorianDate(1, 1, 1), GregorianCalendarCore.fromJdn(1_721_426L))
        assertEquals(2_440_588L, GregorianCalendarCore.toJdn(1970, 1, 1))
        assertEquals(2_451_545L, GregorianCalendarCore.toJdn(2000, 1, 1))
        assertEquals(2_460_756L, GregorianCalendarCore.toJdn(2025, 3, 21))
        assertEquals(GregorianDate(2025, 3, 21), GregorianCalendarCore.fromJdn(2_460_756L))
        assertEquals(5_373_484L, GregorianCalendarCore.toJdn(9999, 12, 31))
        assertEquals(GregorianDate(9999, 12, 31), GregorianCalendarCore.fromJdn(5_373_484L))
    }

    @Test
    fun everyDayInACompleteGregorian400YearCycle_matchesJavaTimeReference() {
        val start = LocalDate.of(2000, 1, 1)
        val totalDays = 146_097 // Gregorian leap-year cycle: 400 years
        for (offset in 0 until totalDays) {
            val expected = start.plusDays(offset.toLong())
            val expectedJdn = expected.toEpochDay() + 2_440_588L
            val actual = GregorianCalendarCore.fromJdn(expectedJdn)

            assertEquals("JDN -> Gregorian mismatch at $expected", 
                GregorianDate(expected.year, expected.monthValue, expected.dayOfMonth), actual)
            assertEquals("Gregorian -> JDN mismatch at $expected", expectedJdn,
                GregorianCalendarCore.toJdn(actual.year, actual.month, actual.day))
        }
    }

    @Test
    fun centuryAndLeapYearRules_areGregorian() {
        assertTrue(GregorianCalendarCore.isLeapYear(2000))
        assertFalse(GregorianCalendarCore.isLeapYear(1900))
        assertTrue(GregorianCalendarCore.isLeapYear(2024))
        assertFalse(GregorianCalendarCore.isLeapYear(2025))
        assertEquals(29, GregorianCalendarCore.daysInMonth(2000, 2))
        assertEquals(28, GregorianCalendarCore.daysInMonth(1900, 2))
    }

    @Test
    fun invalidDatesAndOutOfRangeJdns_areRejected() {
        assertFalse(GregorianCalendarCore.isValidDate(2025, 2, 29))
        assertFalse(GregorianCalendarCore.isValidDate(2024, 4, 31))
        assertFalse(GregorianCalendarCore.isValidDate(2024, 13, 1))
        assertFalse(GregorianCalendarCore.isValidDate(0, 1, 1))
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            GregorianCalendarCore.toJdn(1900, 2, 29)
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            GregorianCalendarCore.fromJdn(1_721_425L)
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            GregorianCalendarCore.fromJdn(Long.MAX_VALUE)
        }
    }
}
