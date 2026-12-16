package com.ruzhan.app.ui.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruzhan.app.calendar.core.JalaliCalendarCandidate
import com.ruzhan.app.calendar.core.JalaliDate
import com.ruzhan.app.calendar.core.JalaliMonth
import com.ruzhan.app.calendar.core.JalaliMonthGrid

@Composable
fun CalendarScreen(today: JalaliDate) {
    var visibleMonth by remember(today.year, today.month) {
        mutableStateOf(JalaliMonth(today.year, today.month))
    }
    val monthGrid = remember(visibleMonth) { JalaliMonthGrid.create(visibleMonth) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppHeader()
            TodaySummary(today = today)
            CalendarCard(
                grid = monthGrid,
                today = today,
                onPrevious = { visibleMonth = visibleMonth.shiftedBy(-1) ?: visibleMonth },
                onNext = { visibleMonth = visibleMonth.shiftedBy(1) ?: visibleMonth },
            )
        }
    }
}

@Composable
private fun AppHeader() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = "روژان",
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "تقویم شمسی",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
            letterSpacing = 0.3.sp,
        )
    }
}

@Composable
private fun TodaySummary(today: JalaliDate) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "امروز",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = todayLabel(today),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.End,
            )
        }
    }
}

@Composable
private fun CalendarCard(
    grid: JalaliMonthGrid,
    today: JalaliDate,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    val previousMonth = grid.month.shiftedBy(-1)
    val nextMonth = grid.month.shiftedBy(1)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().height(48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onPrevious,
                    enabled = previousMonth != null,
                    modifier = Modifier.size(48.dp).semantics { contentDescription = "ماه قبل" },
                ) {
                    Text(
                        text = "›",
                        color = if (previousMonth == null) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f) else MaterialTheme.colorScheme.primary,
                        fontSize = 28.sp,
                        textAlign = TextAlign.Center,
                    )
                }
                Text(
                    text = "${JalaliCalendarCandidate.MONTH_NAMES_FA[grid.month.month - 1]} ${persianDigits(grid.month.year)}",
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )
                IconButton(
                    onClick = onNext,
                    enabled = nextMonth != null,
                    modifier = Modifier.size(48.dp).semantics { contentDescription = "ماه بعد" },
                ) {
                    Text(
                        text = "‹",
                        color = if (nextMonth == null) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f) else MaterialTheme.colorScheme.primary,
                        fontSize = 28.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            WeekdayHeader()
            MonthDays(grid = grid, today = today)
        }
    }
}

@Composable
private fun WeekdayHeader() {
    Row(modifier = Modifier.fillMaxWidth()) {
        JalaliCalendarCandidate.WEEKDAY_NAMES_FA.forEach { weekday ->
            Box(
                modifier = Modifier.weight(1f).height(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = weekday,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun MonthDays(grid: JalaliMonthGrid, today: JalaliDate) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        grid.cells.chunked(JalaliMonthGrid.DAYS_PER_WEEK).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEach { day ->
                    Box(
                        modifier = Modifier.weight(1f).height(48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (day != null) {
                            val isToday = grid.month.year == today.year &&
                                grid.month.month == today.month && day == today.day
                            if (isToday) {
                                Surface(
                                    modifier = Modifier.size(36.dp),
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = persianDigits(day),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = persianDigits(day),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 16.sp,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun todayLabel(today: JalaliDate): String {
    val weekday = JalaliCalendarCandidate.WEEKDAY_NAMES_FA[
        JalaliCalendarCandidate.dayOfWeek(today.year, today.month, today.day)
    ]
    val month = JalaliCalendarCandidate.MONTH_NAMES_FA[today.month - 1]
    return "$weekday، ${persianDigits(today.day)} $month ${persianDigits(today.year)}"
}

private fun persianDigits(value: Int): String =
    value.toString().map { digit ->
        if (digit in '0'..'9') ('۰'.code + (digit - '0')).toChar() else digit
    }.joinToString()
