package com.ruzhan.app.events

import com.ruzhan.app.calendar.core.JalaliCalendarCandidate

enum class RecurrenceFrequency { DAILY, WEEKLY, MONTHLY, YEARLY }

/** Jalali weekday indices are Saturday=0 through Friday=6. */
data class RecurrenceRule(
    val frequency: RecurrenceFrequency,
    val interval: Int = 1,
    val weekdays: Set<Int> = emptySet(),
    val endDateJdn: Int? = null,
    val occurrenceCount: Int? = null,
)

/**
 * Expands virtual occurrences only inside a caller-provided JDN window.
 * Invalid monthly/yearly dates are skipped rather than clamped.
 */
object RecurrenceCalculator {
    const val DEFAULT_MAX_OCCURRENCES = 500

    fun occurrencesBetween(
        startDateJdn: Int,
        rule: RecurrenceRule,
        rangeStartJdn: Int,
        rangeEndJdn: Int,
        maxOccurrences: Int = DEFAULT_MAX_OCCURRENCES,
    ): List<Int> {
        require(startDateJdn.toLong() in JalaliCalendarCandidate.MIN_JDN..JalaliCalendarCandidate.MAX_JDN)
        require(rangeStartJdn <= rangeEndJdn) { "range start must not be after range end" }
        require(rangeStartJdn.toLong() in JalaliCalendarCandidate.MIN_JDN..JalaliCalendarCandidate.MAX_JDN)
        require(rangeEndJdn.toLong() in JalaliCalendarCandidate.MIN_JDN..JalaliCalendarCandidate.MAX_JDN)
        require(rule.interval in 1..365) { "interval must be in 1..365" }
        require(rule.occurrenceCount == null || rule.occurrenceCount > 0) {
            "occurrence count must be positive"
        }
        require(rule.endDateJdn == null || rule.endDateJdn >= startDateJdn) {
            "end date must not precede the series start"
        }
        require(rule.endDateJdn == null ||
            rule.endDateJdn.toLong() in JalaliCalendarCandidate.MIN_JDN..JalaliCalendarCandidate.MAX_JDN)
        require(maxOccurrences in 1..DEFAULT_MAX_OCCURRENCES)
        if (rule.frequency == RecurrenceFrequency.WEEKLY) {
            require(rule.weekdays.isNotEmpty()) { "weekly recurrence requires at least one weekday" }
            require(rule.weekdays.all { it in 0..6 }) { "weekday indices must be in 0..6" }
        } else {
            require(rule.weekdays.isEmpty()) { "weekday selection is only valid for weekly recurrence" }
        }

        val start = JalaliCalendarCandidate.fromJdn(startDateJdn.toLong())
        val firstWeekStart = startDateJdn -
            JalaliCalendarCandidate.dayOfWeek(start.year, start.month, start.day)
        val scanEnd = minOf(rangeEndJdn, rule.endDateJdn ?: rangeEndJdn)
        if (scanEnd < startDateJdn || rangeStartJdn > scanEnd) return emptyList()

        // Count occurrences before the requested window without walking every historical
        // day. This matters for old daily/weekly series with an occurrence-count limit.
        val firstRequested = maxOf(startDateJdn, rangeStartJdn)
        var matchedCount = if (rule.occurrenceCount == null) 0 else
            countOccurrencesBefore(startDateJdn, firstWeekStart, start, rule, minOf(firstRequested, scanEnd + 1))
        if (rule.occurrenceCount != null && matchedCount >= rule.occurrenceCount) return emptyList()

        val result = ArrayList<Int>()
        var jdn = firstRequested
        while (jdn <= scanEnd) {
            val date = JalaliCalendarCandidate.fromJdn(jdn.toLong())
            val matches = when (rule.frequency) {
                RecurrenceFrequency.DAILY ->
                    (jdn - startDateJdn) % rule.interval == 0
                RecurrenceFrequency.WEEKLY -> {
                    val weekIndex = (jdn - firstWeekStart) / 7
                    weekIndex % rule.interval == 0 &&
                        JalaliCalendarCandidate.dayOfWeek(date.year, date.month, date.day) in rule.weekdays
                }
                RecurrenceFrequency.MONTHLY -> {
                    val monthIndex = (date.year - start.year) * 12 + date.month - start.month
                    monthIndex >= 0 && monthIndex % rule.interval == 0 && date.day == start.day
                }
                RecurrenceFrequency.YEARLY ->
                    (date.year - start.year) % rule.interval == 0 &&
                        date.month == start.month && date.day == start.day
            }
            if (matches) {
                matchedCount++
                if (rule.occurrenceCount != null && matchedCount > rule.occurrenceCount) break
                if (result.size == maxOccurrences) {
                    throw IllegalArgumentException("occurrence window exceeds limit $maxOccurrences")
                }
                result += jdn
            }
            if (jdn == scanEnd) break
            jdn++
        }
        return result
    }

    private fun countOccurrencesBefore(
        startDateJdn: Int,
        firstWeekStartJdn: Int,
        start: com.ruzhan.app.calendar.core.JalaliDate,
        rule: RecurrenceRule,
        exclusiveEndJdn: Int,
    ): Int {
        if (exclusiveEndJdn <= startDateJdn) return 0
        val lastIncludedJdn = exclusiveEndJdn - 1
        return when (rule.frequency) {
            RecurrenceFrequency.DAILY ->
                ((lastIncludedJdn - startDateJdn) / rule.interval) + 1
            RecurrenceFrequency.WEEKLY -> {
                val weekStep = rule.interval * 7
                rule.weekdays.sumOf { weekday ->
                    var first = firstWeekStartJdn + weekday
                    if (first < startDateJdn) first += weekStep
                    if (first > lastIncludedJdn) 0
                    else ((lastIncludedJdn - first) / weekStep) + 1
                }
            }
            RecurrenceFrequency.MONTHLY -> {
                val end = JalaliCalendarCandidate.fromJdn(lastIncludedJdn.toLong())
                val lastMonthIndex = (end.year - start.year) * 12 + end.month - start.month
                if (lastMonthIndex < 0) return 0
                var count = 0
                var monthIndex = 0
                while (monthIndex <= lastMonthIndex) {
                    val year = start.year + (start.month - 1 + monthIndex) / 12
                    val month = (start.month - 1 + monthIndex) % 12 + 1
                    if (JalaliCalendarCandidate.isValidDate(year, month, start.day) &&
                        JalaliCalendarCandidate.toJdn(year, month, start.day) <= lastIncludedJdn.toLong()
                    ) count++
                    monthIndex += rule.interval
                }
                count
            }
            RecurrenceFrequency.YEARLY -> {
                val end = JalaliCalendarCandidate.fromJdn(lastIncludedJdn.toLong())
                var count = 0
                var year = start.year
                while (year <= end.year) {
                    if (JalaliCalendarCandidate.isValidDate(year, start.month, start.day) &&
                        JalaliCalendarCandidate.toJdn(year, start.month, start.day) <= lastIncludedJdn.toLong()
                    ) count++
                    year += rule.interval
                }
                count
            }
        }
    }
}
