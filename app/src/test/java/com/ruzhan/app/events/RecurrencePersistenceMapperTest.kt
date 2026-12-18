package com.ruzhan.app.events

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class RecurrencePersistenceMapperTest {
    @Test
    fun weeklyRuleRoundTripsSelectedWeekdaysAndLimits() {
        val original = RecurrenceRule(
            frequency = RecurrenceFrequency.WEEKLY,
            interval = 2,
            weekdays = setOf(0, 2, 6),
            endDateJdn = 2461000,
            occurrenceCount = 25,
        )
        val stored = original.toEntity("series-id")
        assertEquals(0b1000101, stored.weekdaysMask)
        assertEquals(original, stored.toDomainRule())
    }

    @Test
    fun nonWeeklyRulesPersistNoWeekdayMask() {
        val original = RecurrenceRule(RecurrenceFrequency.MONTHLY, interval = 3)
        assertEquals(0, original.toEntity("series-id").weekdaysMask)
        assertEquals(original, original.toEntity("series-id").toDomainRule())
    }

    @Test
    fun invalidPersistedWeekdayMaskIsRejected() {
        val stored = RecurrenceRule(RecurrenceFrequency.DAILY).toEntity("series-id")
            .copy(weekdaysMask = 128)
        assertThrows(IllegalArgumentException::class.java) { stored.toDomainRule() }
    }
}
