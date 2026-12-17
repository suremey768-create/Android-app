package com.ruzhan.app.events
import com.ibm.icu.text.BreakIterator
import com.ibm.icu.util.ULocale
import com.ruzhan.app.calendar.core.JalaliCalendarCandidate

/** Domain-boundary validation; text limits count Unicode grapheme clusters. */
object EventValidator {
    const val MAX_TITLE_GRAPHEMES = 80
    const val MAX_DESCRIPTION_GRAPHEMES = 2_000
    val MIN_DATE_JDN: Int = JalaliCalendarCandidate.MIN_JDN.toInt()
    val MAX_DATE_JDN: Int = JalaliCalendarCandidate.MAX_JDN.toInt()
    const val MINUTES_PER_DAY = 1_440

    fun validate(input: EventDraft): EventValidationResult {
        val title = input.title.trim()
        if (title.isEmpty()) return invalid(EventValidationError.EMPTY_TITLE)
        if (graphemeCount(title) > MAX_TITLE_GRAPHEMES) return invalid(EventValidationError.TITLE_TOO_LONG)
        val description = input.description?.trim()?.takeIf { it.isNotEmpty() }
        if (description != null && graphemeCount(description) > MAX_DESCRIPTION_GRAPHEMES) {
            return invalid(EventValidationError.DESCRIPTION_TOO_LONG)
        }
        if (input.dateJdn !in MIN_DATE_JDN..MAX_DATE_JDN) return invalid(EventValidationError.DATE_OUT_OF_RANGE)
        when (input.type) {
            EventType.ALL_DAY -> if (input.startMinute != null || input.endMinute != null) {
                return invalid(EventValidationError.ALL_DAY_HAS_TIME)
            }
            EventType.TIMED -> {
                val start = input.startMinute ?: return invalid(EventValidationError.TIMED_START_REQUIRED)
                if (start !in 0 until MINUTES_PER_DAY) return invalid(EventValidationError.START_TIME_OUT_OF_RANGE)
                val end = input.endMinute
                if (end != null && end !in 0 until MINUTES_PER_DAY) {
                    return invalid(EventValidationError.END_TIME_OUT_OF_RANGE)
                }
                if (end != null && end <= start) return invalid(EventValidationError.END_NOT_AFTER_START)
            }
        }
        return EventValidationResult.Valid(input.copy(title = title, description = description))
    }

    private fun graphemeCount(value: String): Int {
        val iterator = BreakIterator.getCharacterInstance(ULocale.ROOT)
        iterator.setText(value)
        var count = 0
        while (iterator.next() != BreakIterator.DONE) count++
        return count
    }

    private fun invalid(error: EventValidationError) = EventValidationResult.Invalid(error)
}
