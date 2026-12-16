package com.ruzhan.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruzhan.app.calendar.core.DeviceLocalDateProvider
import com.ruzhan.app.calendar.core.GregorianCalendarCore
import com.ruzhan.app.calendar.core.JalaliCalendarCandidate
import com.ruzhan.app.calendar.core.JalaliDate
import com.ruzhan.app.calendar.core.JalaliMonth
import com.ruzhan.app.calendar.core.JalaliMonthGrid

class MainActivity : ComponentActivity() {

    private var today by mutableStateOf<JalaliDate?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        refreshToday()
        setContent {
            today?.let { currentDate ->
                RuzhanApp(today = currentDate)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshToday()
    }

    private fun refreshToday() {
        val gregorianToday = DeviceLocalDateProvider.today()
        val todayJdn = GregorianCalendarCore.toJdn(
            gregorianToday.year,
            gregorianToday.month,
            gregorianToday.day,
        )
        today = JalaliCalendarCandidate.fromJdn(todayJdn)
    }
}

@Composable
private fun RuzhanApp(today: JalaliDate) {
    var visibleMonth by remember(today.year, today.month) {
        mutableStateOf(JalaliMonth(today.year, today.month))
    }
    val monthGrid = remember(visibleMonth) { JalaliMonthGrid.create(visibleMonth) }

    CompositionLocalProviderRtl {
        MaterialTheme {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = "روژان",
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                    )

                    MonthNavigation(
                        month = visibleMonth,
                        onPrevious = { visibleMonth = requireNotNull(visibleMonth.shiftedBy(-1)) },
                        onNext = { visibleMonth = requireNotNull(visibleMonth.shiftedBy(1)) },
                    )

                    Text(
                        text = todayLabel(today),
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )

                    WeekdayHeader()

                    MonthDays(
                        grid = monthGrid,
                        today = today,
                    )

                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "تقویم شمسی",
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun CompositionLocalProviderRtl(content: @Composable () -> Unit) {
    androidx.compose.runtime.CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        content = content,
    )
}

@Composable
private fun MonthNavigation(
    month: JalaliMonth,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    val previousMonth = month.shiftedBy(-1)
    val nextMonth = month.shiftedBy(1)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        TextButton(
            enabled = previousMonth != null,
            onClick = onPrevious,
        ) {
            Text("ماه قبل")
        }

        Text(
            text = "${JalaliCalendarCandidate.MONTH_NAMES_FA[month.month - 1]} ${persianDigits(month.year)}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )

        TextButton(
            enabled = nextMonth != null,
            onClick = onNext,
        ) {
            Text("ماه بعد")
        }
    }
}

@Composable
private fun WeekdayHeader() {
    Row(modifier = Modifier.fillMaxWidth()) {
        JalaliCalendarCandidate.WEEKDAY_NAMES_FA.forEach { weekday ->
            Text(
                text = weekday,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun MonthDays(
    grid: JalaliMonthGrid,
    today: JalaliDate,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        grid.cells.chunked(JalaliMonthGrid.DAYS_PER_WEEK).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                week.forEach { day ->
                    if (day == null) {
                        Spacer(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                        )
                    } else {
                        val isToday = grid.month.year == today.year &&
                            grid.month.month == today.month &&
                            day == today.day
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .background(
                                    color = if (isToday) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    },
                                    shape = CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = persianDigits(day),
                                color = if (isToday) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 16.sp,
                            )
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
    return "امروز: $weekday، ${persianDigits(today.day)} $month ${persianDigits(today.year)}"
}

private fun persianDigits(value: Int): String =
    value.toString().map { digit ->
        if (digit in '0'..'9') ('۰'.code + (digit - '0')).toChar() else digit
    }.joinToString()
