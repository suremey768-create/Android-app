package com.ruzhan.app.calendar.core

import org.junit.Assert.assertEquals
import org.junit.Test

class JalaliGregorianConverterTest {

    @Test
    fun knownNowruzAnchor_convertsToGregorianMarchTwentyFirst() {
        assertEquals(
            GregorianDate(2025, 3, 21),
            JalaliGregorianConverter.toGregorian(JalaliDate(1404, 1, 1)),
        )
    }

    @Test
    fun leapYearEnd_convertsToGregorianMarchTwentieth() {
        assertEquals(
            GregorianDate(2025, 3, 20),
            JalaliGregorianConverter.toGregorian(JalaliDate(1403, 12, 30)),
        )
    }

    @Test
    fun convertedDatesPreserveTheSharedJulianDayNumber() {
        val dates = listOf(
            JalaliDate(1178, 1, 1),
            JalaliDate(1400, 7, 15),
            JalaliDate(1403, 12, 30),
            JalaliDate(1404, 1, 1),
            JalaliDate(3000, 12, 29),
        )

        dates.forEach { jalali ->
            val gregorian = JalaliGregorianConverter.toGregorian(jalali)
            assertEquals(
                JalaliCalendarCandidate.toJdn(jalali.year, jalali.month, jalali.day),
                GregorianCalendarCore.toJdn(gregorian.year, gregorian.month, gregorian.day),
            )
        }
    }

    @Test
    fun invalidJalaliDateIsRejected() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            JalaliGregorianConverter.toGregorian(JalaliDate(1403, 13, 1))
        }
    }
}
