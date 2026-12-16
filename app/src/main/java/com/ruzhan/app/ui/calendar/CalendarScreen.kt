package com.ruzhan.app.ui.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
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
    var selectedDate by remember(today.year, today.month, today.day) {
        mutableStateOf<JalaliDate?>(today)
    }
    val grid = remember(visibleMonth) { JalaliMonthGrid.create(visibleMonth) }
    val todayMonth = JalaliMonth(today.year, today.month)
    val showReturnToToday = visibleMonth != todayMonth || selectedDate != today

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppHeader()
            CalendarCard(
                grid = grid,
                today = today,
                selectedDate = selectedDate,
                showReturnToToday = showReturnToToday,
                onSelectDay = { selectedDate = JalaliDate(visibleMonth.year, visibleMonth.month, it) },
                onReturnToToday = {
                    visibleMonth = todayMonth
                    selectedDate = today
                },
                onPrevious = {
                    visibleMonth = visibleMonth.shiftedBy(-1) ?: visibleMonth
                    selectedDate = null
                },
                onNext = {
                    visibleMonth = visibleMonth.shiftedBy(1) ?: visibleMonth
                    selectedDate = null
                },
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
private fun CalendarCard(
    grid: JalaliMonthGrid,
    today: JalaliDate,
    selectedDate: JalaliDate?,
    showReturnToToday: Boolean,
    onSelectDay: (Int) -> Unit,
    onReturnToToday: () -> Unit,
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

            DateSummary(
                date = selectedDate ?: today,
                isSelected = selectedDate != null && selectedDate != today,
                showReturnToToday = showReturnToToday,
                onReturnToToday = onReturnToToday,
            )
            WeekdayHeader()
            MonthDays(grid, today, selectedDate, onSelectDay)
        }
    }
}

@Composable
private fun DateSummary(
    date: JalaliDate,
    isSelected: Boolean,
    showReturnToToday: Boolean,
    onReturnToToday: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.weight(1f).padding(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = if (isSelected) "تاریخ انتخاب‌شده" else "امروز",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                Text(
                    text = dateLabel(date),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            if (showReturnToToday) {
                TextButton(
                    onClick = onReturnToToday,
                    modifier = Modifier.height(48.dp).semantics {
                        contentDescription = "بازگشت به تاریخ امروز"
                    },
                ) {
                    Text("امروز", fontWeight = FontWeight.SemiBold)
                }
            }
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
private fun MonthDays(
    grid: JalaliMonthGrid,
    today: JalaliDate,
    selectedDate: JalaliDate?,
    onSelectDay: (Int) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        grid.cells.chunked(JalaliMonthGrid.DAYS_PER_WEEK).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEachIndexed { weekdayIndex, day ->
                    val cellModifier = Modifier.weight(1f).height(48.dp)
                    if (day == null) {
                        Box(modifier = cellModifier)
                    } else {
                        val isToday = grid.month.year == today.year &&
                            grid.month.month == today.month && day == today.day
                        val isSelected = selectedDate?.let {
                            grid.month.year == it.year && grid.month.month == it.month && day == it.day
                        } ?: false
                        val accessibleDate = "${JalaliCalendarCandidate.WEEKDAY_NAMES_FA[weekdayIndex]}، ${persianDigits(day)} ${JalaliCalendarCandidate.MONTH_NAMES_FA[grid.month.month - 1]} ${persianDigits(grid.month.year)}"

                        Box(
                            modifier = cellModifier
                                .clickable(role = Role.Button, onClick = { onSelectDay(day) })
                                .semantics {
                                    contentDescription = accessibleDate
                                    selected = isSelected
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                modifier = Modifier.size(36.dp),
                                shape = CircleShape,
                                color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                border = when {
                                    isToday && isSelected -> BorderStroke(2.dp, MaterialTheme.colorScheme.secondary)
                                    isSelected -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                    else -> null
                                },
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = persianDigits(day),
                                        color = when {
                                            isToday -> MaterialTheme.colorScheme.onPrimary
                                            isSelected -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.onSurface
                                        },
                                        fontSize = 16.sp,
                                        fontWeight = if (isToday || isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun dateLabel(date: JalaliDate): String {
    val weekday = JalaliCalendarCandidate.WEEKDAY_NAMES_FA[
        JalaliCalendarCandidate.dayOfWeek(date.year, date.month, date.day)
    ]
    val month = JalaliCalendarCandidate.MONTH_NAMES_FA[date.month - 1]
    return "$weekday، ${persianDigits(date.day)} $month ${persianDigits(date.year)}"
}

private fun persianDigits(value: Int): String =
    value.toString().map { digit ->
        if (digit in '0'..'9') ('۰'.code + (digit - '0')).toChar() else digit
    }.joinToString()
