package com.ruzhan.app.calendar.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JalaliMonthGridTest {

    @Test
    fun firstFarvardin1404StartsOnSaturday() {
        val grid = JalaliMonthGrid.create(JalaliMonth(1404, 1))

        assertEquals(0, grid.firstWeekday)
        assertEquals(31, grid.daysInMonth)
        assertEquals(1, grid.cells.first())
        assertEquals(31, grid.cells[30])
        assertNull(grid.cells[31])
    }

    @Test
    fun monthGridHasSixWeeksAndExactlyOneCellPerDay() {
        for (year in listOf(1178, 1206, 1403, 1404, 1405, 1498, 3000)) {
            for (month in 1..12) {
                val grid = JalaliMonthGrid.create(JalaliMonth(year, month))
                val visibleDays = grid.cells.filterNotNull()

                assertEquals(42, grid.cells.size)
                assertEquals(grid.daysInMonth, visibleDays.size)
                assertEquals((1..grid.daysInMonth).toList(), visibleDays)
                assertTrue(grid.firstWeekday in 0..6)
                assertTrue(grid.cells.take(grid.firstWeekday).all { it == null })
            }
        }
    }

    @Test
    fun monthNavigationCrossesYearBoundariesCorrectly() {
        assertEquals(JalaliMonth(1404, 12), JalaliMonth(1405, 1).shiftedBy(-1))
        assertEquals(JalaliMonth(1405, 1), JalaliMonth(1404, 12).shiftedBy(1))
        assertEquals(JalaliMonth(1404, 1), JalaliMonth(1404, 2).shiftedBy(-1))
        assertEquals(JalaliMonth(1404, 3), JalaliMonth(1404, 2).shiftedBy(1))
    }

    @Test
    fun monthNavigationCannotLeaveVerifiedEngineRange() {
        assertNull(JalaliMonth(1178, 1).shiftedBy(-1))
        assertNull(JalaliMonth(3000, 12).shiftedBy(1))
        assertEquals(JalaliMonth(1178, 2), JalaliMonth(1178, 1).shiftedBy(1))
        assertEquals(JalaliMonth(3000, 11), JalaliMonth(3000, 12).shiftedBy(-1))
    }

    @Test
    fun invalidMonthValuesAreRejected() {
        assertFalse(runCatching { JalaliMonth(1404, 0) }.isSuccess)
        assertFalse(runCatching { JalaliMonth(1404, 13) }.isSuccess)
        assertFalse(runCatching { JalaliMonth(1177, 1) }.isSuccess)
        assertFalse(runCatching { JalaliMonth(3001, 1) }.isSuccess)
    }
}
