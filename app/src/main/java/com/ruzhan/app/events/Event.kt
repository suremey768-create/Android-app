package com.ruzhan.app.events

enum class EventType { ALL_DAY, TIMED }

data class EventDraft(
    val title: String,
    val description: String? = null,
    val dateJdn: Int,
    val type: EventType,
    val startMinute: Int? = null,
    val endMinute: Int? = null,
    val categoryId: String? = null,
)

data class CalendarEvent(
    val id: String,
    val title: String,
    val description: String?,
    val dateJdn: Int,
    val type: EventType,
    val startMinute: Int?,
    val endMinute: Int?,
    val createdAt: Long,
    val updatedAt: Long,
    val categoryId: String? = null,
    /** Non-null for a virtual occurrence; the master row remains the persisted event. */
    val recurrenceSeriesId: String? = null,
    /** Stable original date key, even when an override moves the displayed occurrence. */
    val originalOccurrenceJdn: Int? = null,
    val isRecurrenceOverride: Boolean = false,
)

enum class EventValidationError {
    EMPTY_TITLE, TITLE_TOO_LONG, DESCRIPTION_TOO_LONG, DATE_OUT_OF_RANGE,
    ALL_DAY_HAS_TIME, TIMED_START_REQUIRED, START_TIME_OUT_OF_RANGE,
    END_TIME_OUT_OF_RANGE, END_NOT_AFTER_START,
}

sealed interface EventValidationResult {
    data class Valid(val normalized: EventDraft) : EventValidationResult
    data class Invalid(val error: EventValidationError) : EventValidationResult
}

sealed interface EventWriteResult {
    data class Saved(val event: CalendarEvent) : EventWriteResult
    data class Rejected(val error: EventValidationError) : EventWriteResult
    data object NotFound : EventWriteResult
    data object Failed : EventWriteResult
}

enum class RecurrenceWriteError { INVALID_RULE, NOT_AN_OCCURRENCE, STORAGE_UNAVAILABLE }

sealed interface RecurrenceWriteResult {
    data class Saved(val event: CalendarEvent) : RecurrenceWriteResult
    data class Rejected(val error: EventValidationError) : RecurrenceWriteResult
    data class Failed(val error: RecurrenceWriteError) : RecurrenceWriteResult
    data object NotFound : RecurrenceWriteResult
}
