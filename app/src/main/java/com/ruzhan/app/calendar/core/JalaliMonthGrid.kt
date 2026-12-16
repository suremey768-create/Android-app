package com.ruzhan.app.calendar.core

/**
 * A Jalali month within the calendar engine's explicitly supported range.
 */
data class JalaliMonth(val year: Int, val month: Int) {
    init {
        require(year in JalaliCalendarCandidate.MIN_YEAR..JalaliCalendarCandidate.MAX_YEAR) {
            "year out of range: $year"
        }
        require(month in 1..12) { "month out of range: $month" }
    }

    /**
     * Moves by a number of months. Returns null instead of crossing the
     * calendar engine's supported year boundaries.
     */
    fun shiftedBy(months: Int): JalaliMonth? {
        val currentIndex = (year.toLong() - JalaliCalendarCandidate.MIN_YEAR) * 12L + month - 1L
        val targetIndex = currentIndex + months.toLong()
        val maximumIndex =
            (JalaliCalendarCandidate.MAX_YEAR.toLong() - JalaliCalendarCandidate.MIN_YEAR) * 12L + 11L

        if (targetIndex !in 0L..maximumIndex) return null

        return JalaliMonth(
            year = JalaliCalendarCandidate.MIN_YEAR + (targetIndex / 12L).toInt(),
            month = (targetIndex % 12L).toInt() + 1,
        )
    }
}

/**
 * Fixed six-week grid for a Jalali month. Index zero is Saturday, matching
 * JalaliCalendarCandidate.dayOfWeek's 0=Saturday convention.
 * Empty positions are null; valid day numbers are 1-based.
 */
data class JalaliMonthGrid private constructor(
    val month: JalaliMonth,
    val firstWeekday: Int,
    val daysInMonth: Int,
    val cells: List<Int?>,
) {
    companion object {
        const val WEEK_COUNT = 6
        const val DAYS_PER_WEEK = 7
        const val CELL_COUNT = WEEK_COUNT * DAYS_PER_WEEK

        fun create(month: JalaliMonth): JalaliMonthGrid {
            val firstWeekday = JalaliCalendarCandidate.dayOfWeek(month.year, month.month, 1)
            val daysInMonth = JalaliCalendarCandidate.daysInMonth(month.year, month.month)
            val cells = List(CELL_COUNT) { index ->
                val day = index - firstWeekday + 1
                day.takeIf { it in 1..daysInMonth }
            }

            return JalaliMonthGrid(
                month = month,
                firstWeekday = firstWeekday,
                daysInMonth = daysInMonth,
                cells = cells,
            )
        }
    }
}
