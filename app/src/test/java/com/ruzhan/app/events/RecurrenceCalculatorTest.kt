package com.ruzhan.app.events

import com.ruzhan.app.calendar.core.JalaliCalendarCandidate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class RecurrenceCalculatorTest {
    private fun jdn(year: Int, month: Int, day: Int) =
        JalaliCalendarCandidate.toJdn(year, month, day).toInt()

    @Test
    fun dailyInterval_isAnchoredToOriginalStartDate() {
        val start = jdn(1405, 1, 1)
        val actual = RecurrenceCalculator.occurrencesBetween(
            start, RecurrenceRule(RecurrenceFrequency.DAILY, interval = 3),
            jdn(1405, 1, 2), jdn(1405, 1, 10),
        )
        assertEquals(listOf(jdn(1405, 1, 4), jdn(1405, 1, 7), jdn(1405, 1, 10)), actual)
    }

    @Test
    fun weeklySupportsMultipleSelectedJalaliWeekdays() {
        val start = jdn(1405, 1, 1)
        val actual = RecurrenceCalculator.occurrencesBetween(
            start, RecurrenceRule(RecurrenceFrequency.WEEKLY, weekdays = setOf(0, 2, 4)),
            start, start + 14,
        )
        assertEquals(
            listOf(start, start + 2, start + 4, start + 7, start + 9, start + 11, start + 14),
            actual,
        )
    }

    @Test
    fun monthlyDay31_skipsShortMonthsAndResumesAtNextValidMonth() {
        val start = jdn(1405, 5, 31)
        val actual = RecurrenceCalculator.occurrencesBetween(
            start, RecurrenceRule(RecurrenceFrequency.MONTHLY),
            start, jdn(1406, 2, 31),
        )
        assertEquals(
            listOf(jdn(1405, 5, 31), jdn(1405, 6, 31), jdn(1406, 1, 31), jdn(1406, 2, 31)),
            actual,
        )
    }

    @Test
    fun yearlyEsfand30_skipsNonLeapYearAndResumesWithoutClamping() {
        val leapYear = (JalaliCalendarCandidate.MIN_YEAR until JalaliCalendarCandidate.MAX_YEAR)
            .first { JalaliCalendarCandidate.isLeapYear(it) && !JalaliCalendarCandidate.isLeapYear(it + 1) }
        val nextLeapYear = (leapYear + 1..JalaliCalendarCandidate.MAX_YEAR)
            .first { JalaliCalendarCandidate.isLeapYear(it) }
        val start = jdn(leapYear, 12, 30)
        val actual = RecurrenceCalculator.occurrencesBetween(
            start, RecurrenceRule(RecurrenceFrequency.YEARLY),
            start, jdn(nextLeapYear, 12, 30),
        )
        assertEquals(listOf(jdn(leapYear, 12, 30), jdn(nextLeapYear, 12, 30)), actual)
    }

    @Test
    fun endDateAndOccurrenceCountAreInclusiveAndBounded() {
        val start = jdn(1405, 1, 1)
        val actual = RecurrenceCalculator.occurrencesBetween(
            start,
            RecurrenceRule(RecurrenceFrequency.DAILY, endDateJdn = start + 5, occurrenceCount = 3),
            start, start + 10,
        )
        assertEquals(listOf(start, start + 1, start + 2), actual)
    }

    @Test
    fun occurrenceCountUsesOriginalSeriesOrdinalForFarFutureWindows() {
        val start = jdn(1400, 1, 1)
        val lastAllowed = start + 499_999
        val actual = RecurrenceCalculator.occurrencesBetween(
            start,
            RecurrenceRule(RecurrenceFrequency.DAILY, occurrenceCount = 500_000),
            lastAllowed,
            lastAllowed + 10,
        )
        assertEquals(listOf(lastAllowed), actual)
    }

    @Test
    fun occurrenceCountExcludesWindowAfterSeriesLimit() {
        val start = jdn(1400, 1, 1)
        val firstExcluded = start + 500_000
        val actual = RecurrenceCalculator.occurrencesBetween(
            start,
            RecurrenceRule(RecurrenceFrequency.DAILY, occurrenceCount = 500_000),
            firstExcluded,
            firstExcluded + 10,
        )
        assertEquals(emptyList<Int>(), actual)
    }

    @Test
    fun rejectsInvalidWeeklySelectionAndUnboundedOutput() {
        val start = jdn(1405, 1, 1)
        assertThrows(IllegalArgumentException::class.java) {
            RecurrenceCalculator.occurrencesBetween(
                start, RecurrenceRule(RecurrenceFrequency.WEEKLY), start, start + 7,
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            RecurrenceCalculator.occurrencesBetween(
                start, RecurrenceRule(RecurrenceFrequency.DAILY), start, start + 10,
                maxOccurrences = 2,
            )
        }
    }
}
