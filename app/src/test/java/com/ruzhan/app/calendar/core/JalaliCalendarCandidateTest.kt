package com.ruzhan.app.calendar.core

import com.ibm.icu.util.Calendar as IcuCalendar
import com.ibm.icu.util.PersianCalendar
import com.ibm.icu.util.ULocale
import java.time.LocalDate
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JalaliCalendarCandidateTest {

    private fun resourceLines(path: String): List<String> =
        requireNotNull(javaClass.classLoader?.getResourceAsStream(path)) { "Missing test resource: $path" }
            .bufferedReader()
            .useLines { lines -> lines.toList() }

    @Test
    fun astronomicalReferenceDataset_matchesEveryDayFrom1178Through3000() {
        val rows = resourceLines("calendar/years.csv").drop(1).filter { it.isNotBlank() }
        assertEquals("Expected the complete 1178..3000 reference range", 1823, rows.size)

        var checkedDays = 0
        for (row in rows) {
            val fields = row.split(',')
            val year = fields[0].toInt()
            val isLeap = fields[1] == "1"
            val daysInYear = fields[2].toInt()
            val expectedNowruzJdn = fields[4].toLong()
            val expectedWeekday = fields[5].toInt()

            assertEquals("Leap-year mismatch in $year", isLeap, JalaliCalendarCandidate.isLeapYear(year))
            assertEquals("Year length mismatch in $year", daysInYear, if (isLeap) 366 else 365)
            assertEquals("Nowruz JDN mismatch in $year", expectedNowruzJdn, JalaliCalendarCandidate.toJdn(year, 1, 1))
            assertEquals("Nowruz weekday mismatch in $year", expectedWeekday, JalaliCalendarCandidate.dayOfWeek(year, 1, 1))

            for (dayOfYear in 0 until daysInYear) {
                val month = if (dayOfYear < 186) dayOfYear / 31 + 1 else (dayOfYear - 186) / 30 + 7
                val day = if (dayOfYear < 186) dayOfYear % 31 + 1 else (dayOfYear - 186) % 30 + 1
                val expectedJdn = expectedNowruzJdn + dayOfYear
                val expectedDate = JalaliDate(year, month, day)
                val actualDate = JalaliCalendarCandidate.fromJdn(expectedJdn)

                assertEquals("JDN -> Jalali mismatch at $expectedJdn", expectedDate, actualDate)
                assertEquals("Jalali -> JDN mismatch at $expectedDate", expectedJdn,
                    JalaliCalendarCandidate.toJdn(expectedDate.year, expectedDate.month, expectedDate.day))
                checkedDays++
            }
        }
        assertEquals("Reference dataset should cover 665,837 days", 665_837, checkedDays)
    }

    @Test
    fun icu4j79_1_matchesCandidateForEverySupportedCivilDay() {
        val icu = PersianCalendar(TimeZone.getTimeZone("UTC"), ULocale("fa_IR"))
        val millisPerDay = 86_400_000L
        val unixEpochJdn = 2_440_588L
        val utcNoonOffset = 43_200_000L

        for (jdn in JalaliCalendarCandidate.MIN_JDN..JalaliCalendarCandidate.MAX_JDN) {
            val expected = JalaliCalendarCandidate.fromJdn(jdn)
            // Use UTC noon to avoid any midnight or timezone-boundary ambiguity.
            icu.timeInMillis = (jdn - unixEpochJdn) * millisPerDay + utcNoonOffset

            assertEquals("ICU4J year mismatch at JDN $jdn", expected.year, icu.get(IcuCalendar.YEAR))
            assertEquals("ICU4J month mismatch at JDN $jdn", expected.month, icu.get(IcuCalendar.MONTH) + 1)
            assertEquals("ICU4J day mismatch at JDN $jdn", expected.day, icu.get(IcuCalendar.DATE))
        }
    }

    @Test
    fun officialUniversityOfTehranLeapTable_matchesYearStartsAndLeapFlags() {
        val rows = resourceLines("calendar/kabise-1206-1498.txt")
            .filter { it.isNotBlank() && !it.startsWith("#") }

        assertEquals("Expected all 293 years in the official table", 293, rows.size)
        for (row in rows) {
            val fields = row.trim().split(Regex("\\s+"))
            val yearToken = fields[0]
            val year = yearToken.takeWhile { it.isDigit() }.toInt()
            val expectedLeap = yearToken.contains('*')
            val expectedGregorianNowruz = LocalDate.parse(fields[1])
            val actualNowruz = LocalDate.ofEpochDay(
                JalaliCalendarCandidate.toJdn(year, 1, 1) - 2_440_588L
            )

            assertEquals("Official leap flag mismatch in $year", expectedLeap,
                JalaliCalendarCandidate.isLeapYear(year))
            assertEquals("Official Nowruz mismatch in $year", expectedGregorianNowruz, actualNowruz)
        }
    }

    @Test
    fun knownModernAndHistoricalAnchors_areStable() {
        assertEquals(2460756L, JalaliCalendarCandidate.toJdn(1404, 1, 1))
        assertEquals(JalaliDate(1404, 1, 1), JalaliCalendarCandidate.fromJdn(2460756L))
        assertEquals(JalaliDate(1178, 1, 1), JalaliCalendarCandidate.fromJdn(JalaliCalendarCandidate.MIN_JDN))
        assertEquals(JalaliDate(3000, 12, 30), JalaliCalendarCandidate.fromJdn(JalaliCalendarCandidate.MAX_JDN))
        assertTrue(JalaliCalendarCandidate.isLeapYear(1403))
        assertFalse(JalaliCalendarCandidate.isLeapYear(1404))
    }

    @Test
    fun jalaliAndGregorianCores_shareTheSameJdnEpoch() {
        assertEquals(
            GregorianDate(2025, 3, 21),
            GregorianCalendarCore.fromJdn(JalaliCalendarCandidate.toJdn(1404, 1, 1)),
        )
        assertEquals(
            GregorianDate(1979, 2, 11),
            GregorianCalendarCore.fromJdn(JalaliCalendarCandidate.toJdn(1357, 11, 22)),
        )
        assertEquals(
            JalaliDate(1404, 1, 1),
            JalaliCalendarCandidate.fromJdn(GregorianCalendarCore.toJdn(2025, 3, 21)),
        )
    }

    @Test
    fun invalidDatesAndOutOfRangeInputs_areRejected() {
        assertTrue(JalaliCalendarCandidate.isValidDate(1403, 12, 30))
        assertFalse(JalaliCalendarCandidate.isValidDate(1404, 12, 30))
        assertFalse(JalaliCalendarCandidate.isValidDate(1404, 7, 31))
        assertFalse(JalaliCalendarCandidate.isValidDate(1404, 13, 1))
        assertFalse(JalaliCalendarCandidate.isValidDate(1404, 0, 1))
        assertFalse(JalaliCalendarCandidate.isValidDate(1404, 1, 0))
        assertFalse(JalaliCalendarCandidate.isValidDate(Int.MAX_VALUE, 1, 1))

        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            JalaliCalendarCandidate.toJdn(1404, 12, 30)
        }
        assertTrue(JalaliCalendarCandidate.isValidDate(1404, 6, 31))
        assertEquals(187, JalaliCalendarCandidate.dayOfYear(1404, 7, 1))
        assertEquals(1, JalaliCalendarCandidate.dayOfWeek(1404, 1, 3))

        assertEquals(JalaliCalendarCandidate.MIN_JDN,
            JalaliCalendarCandidate.toJdn(JalaliCalendarCandidate.MIN_YEAR, 1, 1))
        assertEquals(JalaliCalendarCandidate.MAX_JDN,
            JalaliCalendarCandidate.toJdn(JalaliCalendarCandidate.MAX_YEAR, 12, 30))
        assertEquals(JalaliDate(1178, 1, 1),
            JalaliCalendarCandidate.fromJdn(JalaliCalendarCandidate.MIN_JDN))
        assertEquals(JalaliDate(3000, 12, 30),
            JalaliCalendarCandidate.fromJdn(JalaliCalendarCandidate.MAX_JDN))

        for (badJdn in listOf(
            JalaliCalendarCandidate.MIN_JDN - 1,
            JalaliCalendarCandidate.MAX_JDN + 1,
            Long.MAX_VALUE,
            Long.MIN_VALUE,
            1L shl 53
        )) {
            org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
                JalaliCalendarCandidate.fromJdn(badJdn)
            }
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            JalaliCalendarCandidate.toJdn(JalaliCalendarCandidate.MIN_YEAR - 1, 1, 1)
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            JalaliCalendarCandidate.toJdn(JalaliCalendarCandidate.MAX_YEAR + 1, 1, 1)
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            JalaliCalendarCandidate.isLeapYear(Int.MAX_VALUE)
        }
    }
}
