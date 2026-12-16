package com.ruzhan.app.ui.calendar

import org.junit.Assert.assertEquals
import org.junit.Test

class PersianNumberFormatterTest {
    @Test
    fun digits_areContiguousWithoutSeparators() {
        assertEquals("۱۴۰۵", PersianNumberFormatter.digits(1405))
        assertEquals("۱۲۳", PersianNumberFormatter.digits(123))
    }

    @Test
    fun isolate_keepsNumericSequenceLeftToRightInsideRtlText() {
        assertEquals("\u2066۱۴۰۵\u2069", PersianNumberFormatter.isolate(1405))
    }
}
