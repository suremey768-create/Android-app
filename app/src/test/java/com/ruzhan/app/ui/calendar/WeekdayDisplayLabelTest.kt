package com.ruzhan.app.ui.calendar

import org.junit.Assert.assertEquals
import org.junit.Test

class WeekdayDisplayLabelTest {
    @Test
    fun compoundWeekdayNames_breakAtReadableWordBoundary() {
        assertEquals("یک\nشنبه", weekdayDisplayLabel("یکشنبه"))
        assertEquals("دو\nشنبه", weekdayDisplayLabel("دوشنبه"))
        assertEquals("سه\nشنبه", weekdayDisplayLabel("سه‌شنبه"))
        assertEquals("چهار\nشنبه", weekdayDisplayLabel("چهارشنبه"))
        assertEquals("پنج\nشنبه", weekdayDisplayLabel("پنجشنبه"))
    }

    @Test
    fun singlePartWeekdayNamesRemainOnOneLine() {
        assertEquals("شنبه", weekdayDisplayLabel("شنبه"))
        assertEquals("جمعه", weekdayDisplayLabel("جمعه"))
    }

    @Test
    fun unknownWeekdayTextIsPreserved() {
        assertEquals("روز نامشخص", weekdayDisplayLabel("روز نامشخص"))
    }
}
