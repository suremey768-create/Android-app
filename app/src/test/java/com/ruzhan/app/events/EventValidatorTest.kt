package com.ruzhan.app.events
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EventValidatorTest {
    private val date = EventValidator.MIN_DATE_JDN
    private fun allDay(title: String = "رویداد", description: String? = null, jdn: Int = date,
                       start: Int? = null, end: Int? = null) =
        EventDraft(title, description, jdn, EventType.ALL_DAY, start, end)
    private fun timed(start: Int? = 540, end: Int? = null) =
        EventDraft("جلسه", null, date, EventType.TIMED, start, end)
    private fun expectError(draft: EventDraft, expected: EventValidationError) {
        val result = EventValidator.validate(draft)
        assertTrue("Unexpected validation result: " + result, result is EventValidationResult.Invalid)
        assertEquals(expected, (result as EventValidationResult.Invalid).error)
    }

    @Test fun trimsFieldsAndNormalizesBlankDescription() {
        val result = EventValidator.validate(allDay("  عنوان  ", "  "))
        val normalized = (result as EventValidationResult.Valid).normalized
        assertEquals("عنوان", normalized.title)
        assertEquals(null, normalized.description)
    }
    @Test fun rejectsBlankTitle() = expectError(allDay(" \n "), EventValidationError.EMPTY_TITLE)
    @Test fun acceptsTitleAtLimit() { assertTrue(EventValidator.validate(allDay("ا".repeat(80))) is EventValidationResult.Valid) }
    @Test fun rejectsTitleOverLimit() = expectError(allDay("ا".repeat(81)), EventValidationError.TITLE_TOO_LONG)
    @Test fun combiningSequenceIsCountedAsOneGrapheme() {
        assertTrue(EventValidator.validate(allDay("ا\u0654".repeat(80))) is EventValidationResult.Valid)
    }
    @Test fun zwnjTextIsAcceptedAtExpectedLength() {
        assertTrue(EventValidator.validate(allDay("می‌روم".repeat(13))) is EventValidationResult.Valid)
    }
    @Test fun joinedEmojiIsCountedAsOneGrapheme() {
        assertTrue(EventValidator.validate(allDay("👨‍👩‍👧‍👦".repeat(80))) is EventValidationResult.Valid)
    }
    @Test fun acceptsDescriptionAtLimit() {
        assertTrue(EventValidator.validate(allDay(description = "ب".repeat(2_000))) is EventValidationResult.Valid)
    }
    @Test fun rejectsDescriptionOverLimit() =
        expectError(allDay(description = "ب".repeat(2_001)), EventValidationError.DESCRIPTION_TOO_LONG)
    @Test fun acceptsBothDateRangeBoundaries() {
        assertTrue(EventValidator.validate(allDay(jdn = EventValidator.MIN_DATE_JDN)) is EventValidationResult.Valid)
        assertTrue(EventValidator.validate(allDay(jdn = EventValidator.MAX_DATE_JDN)) is EventValidationResult.Valid)
    }
    @Test fun rejectsDateOutsideRange() =
        expectError(allDay(jdn = EventValidator.MIN_DATE_JDN - 1), EventValidationError.DATE_OUT_OF_RANGE)
    @Test fun allDayRejectsStartOrEndTime() {
        expectError(allDay(start = 600), EventValidationError.ALL_DAY_HAS_TIME)
        expectError(allDay(end = 660), EventValidationError.ALL_DAY_HAS_TIME)
    }
    @Test fun timedRequiresStart() =
        expectError(timed(start = null), EventValidationError.TIMED_START_REQUIRED)
    @Test fun timedAcceptsMidnightAndOmittedEnd() {
        assertTrue(EventValidator.validate(timed(start = 0)) is EventValidationResult.Valid)
    }
    @Test fun timedAcceptsLastMinute() {
        assertTrue(EventValidator.validate(timed(start = 1_438, end = 1_439)) is EventValidationResult.Valid)
    }
    @Test fun timedRejectsStartOutsideDay() =
        expectError(timed(start = 1_440), EventValidationError.START_TIME_OUT_OF_RANGE)
    @Test fun timedRejectsNegativeStart() =
        expectError(timed(start = -1), EventValidationError.START_TIME_OUT_OF_RANGE)
    @Test fun timedRejectsEndOutsideDay() =
        expectError(timed(start = 500, end = 1_440), EventValidationError.END_TIME_OUT_OF_RANGE)
    @Test fun timedRejectsNegativeEnd() =
        expectError(timed(start = 500, end = -1), EventValidationError.END_TIME_OUT_OF_RANGE)
    @Test fun timedRejectsEndEqualToStart() =
        expectError(timed(start = 500, end = 500), EventValidationError.END_NOT_AFTER_START)
    @Test fun timedRejectsEndBeforeStart() =
        expectError(timed(start = 500, end = 499), EventValidationError.END_NOT_AFTER_START)
}
