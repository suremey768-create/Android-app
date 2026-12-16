package com.ruzhan.app.calendar.core

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

class DeviceLocalDateProviderTest {

    @Test
    fun sameInstantProducesDifferentCivilDatesAcrossTimezones() {
        val instant = Instant.parse("2025-03-20T21:00:00Z").toEpochMilli()

        assertEquals(
            GregorianDate(2025, 3, 20),
            DeviceLocalDateProvider.today(instant, TimeZone.getTimeZone("UTC")),
        )
        assertEquals(
            GregorianDate(2025, 3, 21),
            DeviceLocalDateProvider.today(instant, TimeZone.getTimeZone("Asia/Tehran")),
        )
        assertEquals(
            GregorianDate(2025, 3, 20),
            DeviceLocalDateProvider.today(instant, TimeZone.getTimeZone("America/Los_Angeles")),
        )
    }

    @Test
    fun deviceDateProviderMatchesJavaTimeForModernInstantsAndZones() {
        val instants = listOf(
            "2024-02-29T23:59:59Z",
            "2025-03-20T21:00:00Z",
            "2025-12-31T23:30:00Z",
            "2026-01-01T00:30:00Z",
        )
        val zones = listOf("UTC", "Asia/Tehran", "Europe/London", "America/Los_Angeles", "Pacific/Auckland")

        for (instantText in instants) {
            val millis = Instant.parse(instantText).toEpochMilli()
            for (zoneId in zones) {
                val expected = LocalDate.ofInstant(Instant.ofEpochMilli(millis), ZoneId.of(zoneId))
                val actual = DeviceLocalDateProvider.today(millis, TimeZone.getTimeZone(zoneId))
                assertEquals("$instantText in $zoneId",
                    GregorianDate(expected.year, expected.monthValue, expected.dayOfMonth), actual)
            }
        }
    }
}
