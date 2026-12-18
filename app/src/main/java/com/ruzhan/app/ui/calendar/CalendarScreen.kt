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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruzhan.app.calendar.core.JalaliCalendarCandidate
import com.ruzhan.app.calendar.core.JalaliGregorianConverter
import com.ruzhan.app.calendar.core.JalaliDate
import com.ruzhan.app.calendar.core.JalaliMonth
import com.ruzhan.app.calendar.core.JalaliMonthGrid
import com.ruzhan.app.ui.theme.RuzhanThemeMode
import com.ruzhan.app.events.LocalEventRepository
import com.ruzhan.app.events.LocalCategoryRepository
import com.ruzhan.app.data.local.ReminderDao
import com.ruzhan.app.events.HolidayRepository

private const val CALENDAR_MAX_FONT_SCALE = 1.3f

@Composable
fun CalendarScreen(
    today: JalaliDate,
    themeMode: RuzhanThemeMode,
    onThemeModeChange: (RuzhanThemeMode) -> Unit,
    eventRepository: LocalEventRepository,
    categoryRepository: LocalCategoryRepository,
    holidayRepository: HolidayRepository,
    dateNotificationEnabled: Boolean,
    onDateNotificationToggle: (Boolean) -> Unit,
    onReminderScheduleChanged: () -> Unit,
    reminderDao: ReminderDao,
    notificationPermissionGranted: Boolean,
    onRequestReminderNotificationPermission: () -> Unit,
) {
    var showAppearanceDialog by remember { mutableStateOf(false) }
    var showCategoryManagement by remember { mutableStateOf(false) }
    var showEventManagement by remember { mutableStateOf(false) }
    var showReminderPreferences by remember { mutableStateOf(false) }
    var visibleMonth by remember(today.year, today.month) {
        mutableStateOf(JalaliMonth(today.year, today.month))
    }
    var selectedDate by remember(today.year, today.month, today.day) {
        mutableStateOf<JalaliDate?>(today)
    }
    val grid = remember(visibleMonth) { JalaliMonthGrid.create(visibleMonth) }
    val todayMonth = JalaliMonth(today.year, today.month)
    val showReturnToToday = visibleMonth != todayMonth || selectedDate != today

    val currentDensity = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(
            density = currentDensity.density,
            fontScale = currentDensity.fontScale.coerceAtMost(CALENDAR_MAX_FONT_SCALE),
        ),
    ) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        if (showEventManagement) {
            EventManagementScreen(
                eventRepository = eventRepository,
                categoryRepository = categoryRepository,
                reminderDao = reminderDao,
                onReminderScheduleChanged = onReminderScheduleChanged,
                onBack = { showEventManagement = false },
            )
        } else if (showCategoryManagement) {
            CategoryManagementScreen(
                repository = categoryRepository,
                onBack = { showCategoryManagement = false },
            )
        } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            AppHeader(
                showReturnToToday = showReturnToToday,
                onReturnToToday = {
                    visibleMonth = todayMonth
                    selectedDate = today
                },
                onOpenAppearance = { showAppearanceDialog = true },
                onOpenCategories = { showCategoryManagement = true },
                onOpenEvents = { showEventManagement = true },
            )
            CalendarCard(
                grid = grid,
                today = today,
                holidayRepository = holidayRepository,
                selectedDate = selectedDate,
                onSelectDay = { selectedDate = JalaliDate(visibleMonth.year, visibleMonth.month, it) },
                onPrevious = {
                    visibleMonth = visibleMonth.shiftedBy(-1) ?: visibleMonth
                    selectedDate = null
                },
                onNext = {
                    visibleMonth = visibleMonth.shiftedBy(1) ?: visibleMonth
                    selectedDate = null
                },
            )
            val eventDate = selectedDate
            if (eventDate != null) {
                EventSection(
                    date = eventDate,
                    repository = eventRepository,
                    categoryRepository = categoryRepository,
                    reminderDao = reminderDao,
                    onReminderScheduleChanged = onReminderScheduleChanged,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Text(
                        text = "برای مشاهده یا ثبت رویداد، ابتدا یک روز از تقویم را انتخاب کنید.",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
        }
    }
    }
    if (showAppearanceDialog) {
        AppearanceDialog(
            selectedMode = themeMode,
            dateNotificationEnabled = dateNotificationEnabled,
            onDateNotificationToggle = onDateNotificationToggle,
            onOpenReminderPreferences = { showReminderPreferences = true },
            onDismiss = { showAppearanceDialog = false },
            onSelectMode = { mode ->
                onThemeModeChange(mode)
                showAppearanceDialog = false
            },
        )
    }
    if (showReminderPreferences) {
        ReminderPreferencesDialog(
            reminderDao = reminderDao,
            notificationPermissionGranted = notificationPermissionGranted,
            onRequestNotificationPermission = onRequestReminderNotificationPermission,
            onDismiss = { showReminderPreferences = false },
            onSaved = onReminderScheduleChanged,
        )
    }
}

@Composable
private fun AppHeader(
    showReturnToToday: Boolean,
    onReturnToToday: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenEvents: () -> Unit,
) {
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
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
            TextButton(onClick = onOpenEvents, modifier = Modifier.height(48.dp)) {
                Text("رویدادها")
            }
            TextButton(onClick = onOpenCategories, modifier = Modifier.height(48.dp)) {
                Text("دسته‌ها")
            }
            TextButton(onClick = onOpenAppearance, modifier = Modifier.height(48.dp)) {
                Text("تنظیمات")
            }
        }
    }
}


@Composable
private fun AppearanceDialog(
    selectedMode: RuzhanThemeMode,
    dateNotificationEnabled: Boolean,
    onDateNotificationToggle: (Boolean) -> Unit,
    onOpenReminderPreferences: () -> Unit,
    onDismiss: () -> Unit,
    onSelectMode: (RuzhanThemeMode) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تنظیمات") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                AppearanceOption("هماهنگ با دستگاه", RuzhanThemeMode.SYSTEM, selectedMode, onSelectMode)
                AppearanceOption("روشن", RuzhanThemeMode.LIGHT, selectedMode, onSelectMode)
                AppearanceOption("تاریک", RuzhanThemeMode.DARK, selectedMode, onSelectMode)
                TextButton(onClick = onOpenReminderPreferences, modifier = Modifier.fillMaxWidth()) {
                    Text("تنظیم یادآور رویدادها")
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "نمایش تاریخ شمسی در اعلان‌ها",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = "اعلان بی‌صدا و دائمی؛ به‌روزرسانی با زمان‌بندی تقریبی انجام می‌شود. در Android 13 و جدیدتر، نمایش آن به مجوز اعلان‌های برنامه نیاز دارد.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Checkbox(
                        checked = dateNotificationEnabled,
                        onCheckedChange = onDateNotificationToggle,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("بستن") }
        },
    )
}

@Composable
private fun AppearanceOption(
    label: String,
    mode: RuzhanThemeMode,
    selectedMode: RuzhanThemeMode,
    onSelectMode: (RuzhanThemeMode) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable(role = Role.RadioButton) { onSelectMode(mode) }
            .semantics { selected = mode == selectedMode },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
    ) {
        RadioButton(
            selected = mode == selectedMode,
            onClick = { onSelectMode(mode) },
        )
        Text(label, modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun CalendarCard(
    grid: JalaliMonthGrid,
    today: JalaliDate,
    holidayRepository: HolidayRepository,
    selectedDate: JalaliDate?,
    onSelectDay: (Int) -> Unit,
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
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().height(40.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onPrevious,
                    enabled = previousMonth != null,
                    modifier = Modifier.size(40.dp).semantics { contentDescription = "ماه قبل" },
                ) {
                    Text(
                        text = "›",
                        color = if (previousMonth == null) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f) else MaterialTheme.colorScheme.primary,
                        fontSize = 28.sp,
                        textAlign = TextAlign.Center,
                    )
                }
                Text(
                    text = "${JalaliCalendarCandidate.MONTH_NAMES_FA[grid.month.month - 1]} ${PersianNumberFormatter.isolate(grid.month.year)}",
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
            )
            DateDetails(date = selectedDate ?: today, holidayRepository = holidayRepository)
            WeekdayHeader()
            MonthDays(grid, today, selectedDate, onSelectDay)
        }
    }
}

@Composable
private fun DateSummary(
    date: JalaliDate,
    isSelected: Boolean,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.weight(1f).padding(vertical = 3.dp),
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

        }
    }
}


@Composable
private fun DateDetails(date: JalaliDate, holidayRepository: HolidayRepository) {
    val dateJdn = remember(date) { JalaliCalendarCandidate.toJdn(date.year, date.month, date.day).toInt() }
    val holidaysFlow = remember(holidayRepository, dateJdn) { holidayRepository.observeForDate(dateJdn) }
    val holidays by holidaysFlow.collectAsState(initial = emptyList())
    val gregorian = JalaliGregorianConverter.toGregorian(date)
    val weekday = JalaliCalendarCandidate.WEEKDAY_NAMES_FA[
        JalaliCalendarCandidate.dayOfWeek(date.year, date.month, date.day)
    ]
    val gregorianLabel = buildString {
        append(PersianNumberFormatter.isolate(gregorian.day))
        append(" ")
        append(GREGORIAN_MONTH_NAMES_FA[gregorian.month - 1])
        append(" ")
        append(PersianNumberFormatter.isolate(gregorian.year))
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = "جزئیات تاریخ",
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() },
            )
            DateDetailRow(label = "روز هفته", value = weekday)
            DateDetailRow(label = "معادل میلادی", value = gregorianLabel)
            if (holidays.isNotEmpty()) {
                Text(
                    text = "مناسبت‌ها",
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 4.dp),
                )
                holidays.forEach { holiday ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = holiday.title,
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        if (holiday.isPublicHoliday) {
                            Text(
                                text = "تعطیل رسمی",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DateDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            text = value,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
        )
    }
}

private val GREGORIAN_MONTH_NAMES_FA = listOf(
    "ژانویه", "فوریه", "مارس", "آوریل", "مه", "ژوئن",
    "ژوئیه", "اوت", "سپتامبر", "اکتبر", "نوامبر", "دسامبر",
)

internal fun weekdayDisplayLabel(weekday: String): String =
    when (weekday) {
        "یکشنبه" -> "یک\nشنبه"
        "دوشنبه" -> "دو\nشنبه"
        "سه‌شنبه" -> "سه\nشنبه"
        "چهارشنبه" -> "چهار\nشنبه"
        "پنجشنبه" -> "پنج\nشنبه"
        else -> weekday
    }

@Composable
private fun WeekdayHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        JalaliCalendarCandidate.WEEKDAY_NAMES_FA.forEach { weekday ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(28.dp)
                    .semantics { contentDescription = weekday },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = weekdayDisplayLabel(weekday),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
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
                    val cellModifier = Modifier.weight(1f).height(38.dp)
                    if (day == null) {
                        Box(modifier = cellModifier)
                    } else {
                        val isToday = grid.month.year == today.year &&
                            grid.month.month == today.month && day == today.day
                        val isSelected = selectedDate?.let {
                            grid.month.year == it.year && grid.month.month == it.month && day == it.day
                        } ?: false
                        val accessibleDate = "${JalaliCalendarCandidate.WEEKDAY_NAMES_FA[weekdayIndex]}، ${PersianNumberFormatter.digits(day)} ${JalaliCalendarCandidate.MONTH_NAMES_FA[grid.month.month - 1]} ${PersianNumberFormatter.digits(grid.month.year)}"

                        Box(
                            modifier = cellModifier
                                .clickable(role = Role.Button, onClick = { onSelectDay(day) })
                                .semantics {
                                    contentDescription = accessibleDate
                                    selected = isSelected
                                    stateDescription = when {
                                        isToday && isSelected -> "امروز و انتخاب‌شده"
                                        isToday -> "امروز"
                                        isSelected -> "انتخاب‌شده"
                                        else -> ""
                                    }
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
                                        text = PersianNumberFormatter.isolate(day),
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
    return "$weekday، ${PersianNumberFormatter.isolate(date.day)} $month ${PersianNumberFormatter.isolate(date.year)}"
}

