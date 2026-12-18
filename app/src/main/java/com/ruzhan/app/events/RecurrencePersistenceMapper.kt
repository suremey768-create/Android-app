package com.ruzhan.app.events

import com.ruzhan.app.data.local.RecurrenceSeriesEntity

/** Converts the domain rule to normalized Room columns without storing JSON. */
fun RecurrenceRule.toEntity(eventId: String): RecurrenceSeriesEntity {
    require(eventId.isNotBlank())
    require(interval in 1..365)
    require(occurrenceCount == null || occurrenceCount > 0)
    require(endDateJdn == null ||
        endDateJdn.toLong() in com.ruzhan.app.calendar.core.JalaliCalendarCandidate.MIN_JDN..
            com.ruzhan.app.calendar.core.JalaliCalendarCandidate.MAX_JDN)
    if (frequency == RecurrenceFrequency.WEEKLY) {
        require(weekdays.isNotEmpty() && weekdays.all { it in 0..6 })
    } else {
        require(weekdays.isEmpty())
    }
    val mask = weekdays.fold(0) { result, day -> result or (1 shl day) }
    return RecurrenceSeriesEntity(
        eventId = eventId,
        frequency = frequency.name,
        interval = interval,
        weekdaysMask = mask,
        endDateJdn = endDateJdn,
        occurrenceCount = occurrenceCount,
    )
}

/** Rejects malformed persisted rules rather than silently changing their meaning. */
fun RecurrenceSeriesEntity.toDomainRule(): RecurrenceRule {
    val parsedFrequency = RecurrenceFrequency.valueOf(frequency)
    require(interval in 1..365)
    require(weekdaysMask in 0..0b1111111)
    require(occurrenceCount == null || occurrenceCount > 0)
    require(endDateJdn == null ||
        endDateJdn.toLong() in com.ruzhan.app.calendar.core.JalaliCalendarCandidate.MIN_JDN..
            com.ruzhan.app.calendar.core.JalaliCalendarCandidate.MAX_JDN)
    val selectedDays = (0..6).filterTo(linkedSetOf()) { weekdaysMask and (1 shl it) != 0 }
    if (parsedFrequency == RecurrenceFrequency.WEEKLY) {
        require(selectedDays.isNotEmpty())
    } else {
        require(weekdaysMask == 0)
    }
    return RecurrenceRule(
        frequency = parsedFrequency,
        interval = interval,
        weekdays = selectedDays,
        endDateJdn = endDateJdn,
        occurrenceCount = occurrenceCount,
    )
}
