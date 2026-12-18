package com.ruzhan.app.events

import com.ruzhan.app.data.local.EventEntity
import com.ruzhan.app.data.local.RecurrenceExceptionEntity
import com.ruzhan.app.data.local.RecurrenceSeriesEntity

/**
 * Projects one bounded calendar day from a recurrence series.
 * Exceptions are always keyed by the original occurrence date, not the override date.
 */
internal object RecurrenceOccurrenceExpander {
    fun forDate(
        master: EventEntity,
        series: RecurrenceSeriesEntity,
        exceptions: List<RecurrenceExceptionEntity>,
        dateJdn: Int,
    ): List<CalendarEvent> {
        require(master.id == series.eventId)
        val rule = series.toDomainRule()
        val byOriginalDate = exceptions.associateBy { it.originalOccurrenceJdn }
        val originalDates = RecurrenceCalculator.occurrencesBetween(
            startDateJdn = master.dateJdn,
            rule = rule,
            rangeStartJdn = dateJdn,
            rangeEndJdn = dateJdn,
        )
        val result = mutableListOf<CalendarEvent>()

        if (dateJdn in originalDates) {
            when (val exception = byOriginalDate[dateJdn]) {
                null -> result += master.toOccurrence(dateJdn, dateJdn)
                else -> when (exception.exceptionType) {
                    "CANCELLED" -> Unit
                    "OVERRIDE" -> if (exception.dateJdn == dateJdn) {
                        result += exception.toOverride(master, dateJdn)
                    }
                    else -> error("Unknown recurrence exception type: ${exception.exceptionType}")
                }
            }
        }

        // A moved override can be displayed on this day although its original date differs.
        exceptions.asSequence()
            .filter { it.exceptionType == "OVERRIDE" && it.dateJdn == dateJdn }
            .filter { it.originalOccurrenceJdn != dateJdn }
            .filter {
                RecurrenceCalculator.occurrencesBetween(
                    master.dateJdn, rule, it.originalOccurrenceJdn, it.originalOccurrenceJdn,
                ).isNotEmpty()
            }
            .forEach { result += it.toOverride(master, it.originalOccurrenceJdn) }

        return result.sortedWith(
            compareBy<CalendarEvent> { if (it.type == EventType.ALL_DAY) 0 else 1 }
                .thenBy { it.startMinute ?: -1 }
                .thenBy { it.createdAt }
                .thenBy { it.id },
        )
    }

    private fun EventEntity.toOccurrence(dateJdn: Int, originalJdn: Int) = CalendarEvent(
        id = occurrenceId(id, originalJdn),
        title = title,
        description = description,
        dateJdn = dateJdn,
        type = EventType.valueOf(eventType),
        startMinute = startMinute,
        endMinute = endMinute,
        createdAt = createdAt,
        updatedAt = updatedAt,
        categoryId = categoryId,
        recurrenceSeriesId = id,
        originalOccurrenceJdn = originalJdn,
    )

    private fun RecurrenceExceptionEntity.toOverride(
        master: EventEntity,
        originalJdn: Int,
    ): CalendarEvent {
        require(exceptionType == "OVERRIDE")
        val resolvedTitle = requireNotNull(title) { "override title is missing" }
        val resolvedDate = requireNotNull(dateJdn) { "override date is missing" }
        val resolvedType = EventType.valueOf(requireNotNull(eventType))
        val resolvedStart = startMinute
        val resolvedEnd = endMinute
        require(
            (resolvedType == EventType.ALL_DAY && resolvedStart == null && resolvedEnd == null) ||
                (resolvedType == EventType.TIMED && resolvedStart != null)
        ) { "override time fields are inconsistent" }
        return CalendarEvent(
            id = occurrenceId(master.id, originalJdn),
            title = resolvedTitle,
            description = description,
            dateJdn = resolvedDate,
            type = resolvedType,
            startMinute = resolvedStart,
            endMinute = resolvedEnd,
            createdAt = createdAt ?: master.createdAt,
            updatedAt = updatedAt ?: master.updatedAt,
            categoryId = categoryId,
            recurrenceSeriesId = master.id,
            originalOccurrenceJdn = originalJdn,
            isRecurrenceOverride = true,
        )
    }

    private fun occurrenceId(seriesId: String, originalJdn: Int) = "$seriesId@$originalJdn"
}
