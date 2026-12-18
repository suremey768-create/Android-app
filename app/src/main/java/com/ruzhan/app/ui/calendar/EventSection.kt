package com.ruzhan.app.ui.calendar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ruzhan.app.calendar.core.JalaliCalendarCandidate
import com.ruzhan.app.calendar.core.JalaliDate
import com.ruzhan.app.events.CalendarEvent
import com.ruzhan.app.events.EventDraft
import com.ruzhan.app.events.EventType
import com.ruzhan.app.events.EventValidationError
import com.ruzhan.app.events.EventWriteResult
import com.ruzhan.app.events.RecurrenceFrequency
import com.ruzhan.app.events.RecurrenceRule
import com.ruzhan.app.events.RecurrenceWriteResult
import com.ruzhan.app.data.local.ReminderDao
import com.ruzhan.app.data.local.EventReminderEntity
import com.ruzhan.app.data.local.EventReminderSettingsEntity
import com.ruzhan.app.events.LocalEventRepository
import com.ruzhan.app.events.LocalCategoryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

@Composable
internal fun EventSection(date: JalaliDate, repository: LocalEventRepository, categoryRepository: LocalCategoryRepository, reminderDao: ReminderDao, onReminderScheduleChanged: () -> Unit, modifier: Modifier = Modifier) {
    val dateJdn = remember(date) {
        JalaliCalendarCandidate.toJdn(date.year, date.month, date.day).toInt()
    }
    val eventsFlow = remember(repository, dateJdn) { repository.observeCalendarForDate(dateJdn) }
    val events by eventsFlow.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var editorEvent by remember { mutableStateOf<CalendarEvent?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var allowRecurrenceCreation by remember { mutableStateOf(false) }
    var deleteEvent by remember { mutableStateOf<CalendarEvent?>(null) }
    var recurrenceActionEvent by remember { mutableStateOf<CalendarEvent?>(null) }
    var recurrenceDeleteEvent by remember { mutableStateOf<CalendarEvent?>(null) }
    var recurrenceDeleteWholeSeries by remember { mutableStateOf(false) }
    var editingSeriesId by remember { mutableStateOf<String?>(null) }
    var editingOccurrence by remember { mutableStateOf<CalendarEvent?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("رویدادهای این روز", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = {
                        editorEvent = null
                        allowRecurrenceCreation = true
                        showEditor = true
                        message = null
                    }) { Text("تکرارشونده +") }
                    Button(onClick = {
                        editorEvent = null
                        allowRecurrenceCreation = false
                        showEditor = true
                        message = null
                    }) { Text("افزودن رویداد") }
                }
            }
            if (events.isEmpty()) {
                Text("برای این روز هنوز رویدادی ثبت نشده است.", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f).padding(top = 4.dp))
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(events, key = { it.id }) { event ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable {
                                allowRecurrenceCreation = false
                                if (event.recurrenceSeriesId != null) {
                                    recurrenceActionEvent = event
                                    message = null
                                } else {
                                    editorEvent = event
                                    editingSeriesId = null
                                    editingOccurrence = null
                                    showEditor = true
                                    message = null
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                        ) {
                            Column(Modifier.padding(9.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(event.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                if (event.recurrenceSeriesId != null) {
                                    Text("تکرارشونده", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                                }
                                Text(
                                    if (event.type == EventType.ALL_DAY) "تمام‌روز" else formatEventTime(event),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                event.description?.takeIf { it.isNotBlank() }?.let {
                                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
            message?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        }
    }

    if (showEditor) {
        EventEditorDialog(
            dateJdn = dateJdn,
            event = editorEvent,
            categoryRepository = categoryRepository,
            reminderDao = reminderDao,
            allowReminderCustomization = editingOccurrence == null,
            allowRecurrenceCreation = allowRecurrenceCreation,
            onDismiss = { showEditor = false },
            onSave = { draft ->
                when {
                    editingSeriesId != null -> repository.updateRecurringMaster(editingSeriesId!!, draft)
                    editingOccurrence != null -> repository.updateRecurringOccurrence(
                        editingOccurrence!!.recurrenceSeriesId!!,
                        editingOccurrence!!.originalOccurrenceJdn!!,
                        draft,
                    )
                    editorEvent == null -> repository.create(draft)
                    else -> repository.update(editorEvent!!.id, draft)
                }
            },
            onSaveRecurring = { draft, rule ->
                when (val result = repository.createRecurring(draft, rule)) {
                    is RecurrenceWriteResult.Saved -> EventWriteResult.Saved(result.event)
                    is RecurrenceWriteResult.Rejected -> EventWriteResult.Rejected(result.error)
                    RecurrenceWriteResult.NotFound -> EventWriteResult.NotFound
                    is RecurrenceWriteResult.Failed -> throw IllegalStateException("ذخیره سری تکرارشونده انجام نشد.")
                }
            },
            onSaved = {
                showEditor = false
                allowRecurrenceCreation = false
                editingSeriesId = null
                editingOccurrence = null
                message = null
                onReminderScheduleChanged()
            },
            onDelete = if (editorEvent != null) ({
                if (editingSeriesId != null || editingOccurrence != null) {
                    recurrenceDeleteEvent = if (editingSeriesId != null) {
                        editorEvent!!.copy(recurrenceSeriesId = editingSeriesId, originalOccurrenceJdn = editorEvent!!.dateJdn)
                    } else editingOccurrence ?: editorEvent
                    recurrenceDeleteWholeSeries = editingSeriesId != null
                } else deleteEvent = editorEvent
                showEditor = false
            }) else null,
        )
    }

    recurrenceActionEvent?.let { event ->
        AlertDialog(
            onDismissRequest = { recurrenceActionEvent = null },
            title = { Text("رویداد تکرارشونده") },
            text = { Text("«${event.title}» را برای همین نوبت تغییر می‌دهید یا برای کل سری؟") },
            confirmButton = {
                Column {
                    TextButton(onClick = {
                        recurrenceActionEvent = null
                        editingOccurrence = event
                        editingSeriesId = null
                        editorEvent = event
                        showEditor = true
                    }) { Text("ویرایش همین نوبت") }
                    TextButton(onClick = {
                        recurrenceActionEvent = null
                        val seriesId = event.recurrenceSeriesId ?: return@TextButton
                        scope.launch {
                            val master = repository.getRecurringMaster(seriesId)
                            if (master == null) message = "سری تکرارشونده پیدا نشد."
                            else {
                                editorEvent = master
                                editingSeriesId = seriesId
                                editingOccurrence = null
                                showEditor = true
                            }
                        }
                    }) { Text("ویرایش کل سری") }
                    TextButton(onClick = {
                        recurrenceDeleteEvent = event
                        recurrenceDeleteWholeSeries = false
                        recurrenceActionEvent = null
                    }) { Text("حذف همین نوبت") }
                    TextButton(onClick = {
                        recurrenceDeleteEvent = event
                        recurrenceDeleteWholeSeries = true
                        recurrenceActionEvent = null
                    }) { Text("حذف کل سری") }
                }
            },
            dismissButton = { TextButton(onClick = { recurrenceActionEvent = null }) { Text("انصراف") } },
        )
    }

    recurrenceDeleteEvent?.let { event ->
        AlertDialog(
            onDismissRequest = { recurrenceDeleteEvent = null },
            title = { Text(if (recurrenceDeleteWholeSeries) "حذف کل سری" else "حذف یک نوبت") },
            text = {
                Text(if (recurrenceDeleteWholeSeries)
                    "کل سری «${event.title}» و تمام استثناهای آن حذف شود؟"
                else "فقط نوبت «${event.title}» در این تاریخ لغو شود؟ سایر نوبت‌ها باقی می‌مانند.")
            },
            confirmButton = {
                TextButton(onClick = {
                    recurrenceDeleteEvent = null
                    scope.launch {
                        val seriesId = event.recurrenceSeriesId
                        val originalJdn = event.originalOccurrenceJdn
                        val ok = if (seriesId == null) false
                            else if (recurrenceDeleteWholeSeries) repository.deleteRecurringSeries(seriesId)
                            else originalJdn != null && repository.deleteRecurringOccurrence(seriesId, originalJdn)
                        message = if (ok) null else "عملیات حذف انجام نشد."
                        if (ok) onReminderScheduleChanged()
                        editingSeriesId = null
                        editingOccurrence = null
                    }
                }) { Text("حذف") }
            },
            dismissButton = { TextButton(onClick = { recurrenceDeleteEvent = null }) { Text("انصراف") } },
        )
    }
    deleteEvent?.let { event ->
        AlertDialog(
            onDismissRequest = { deleteEvent = null },
            title = { Text("حذف رویداد") },
            text = { Text("«${event.title}» حذف شود؟ این کار قابل بازگشت نیست.") },
            confirmButton = {
                TextButton(onClick = {
                    deleteEvent = null
                    scope.launch {
                        try {
                            val deleted = repository.delete(event.id)
                            message = if (deleted) null else "رویداد پیدا نشد."
                            if (deleted) onReminderScheduleChanged()
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            message = "حذف رویداد انجام نشد. دوباره تلاش کنید."
                        }
                    }
                }) { Text("حذف") }
            },
            dismissButton = { TextButton(onClick = { deleteEvent = null }) { Text("انصراف") } },
        )
    }
}

@Composable
internal fun EventEditorDialog(
    dateJdn: Int,
    event: CalendarEvent?,
    categoryRepository: LocalCategoryRepository,
    reminderDao: ReminderDao,
    allowReminderCustomization: Boolean = true,
    onDismiss: () -> Unit,
    onSave: suspend (EventDraft) -> EventWriteResult,
    onSaveRecurring: (suspend (EventDraft, RecurrenceRule) -> EventWriteResult)? = null,
    allowRecurrenceCreation: Boolean = false,
    onSaved: () -> Unit,
    onDelete: (() -> Unit)?,
) {
    var title by remember(event?.id) { mutableStateOf(event?.title.orEmpty()) }
    var eventDateText by remember(event?.id) {
        mutableStateOf(event?.dateJdn?.let { jdn -> JalaliCalendarCandidate.fromJdn(jdn.toLong()).let { "%04d/%02d/%02d".format(it.year, it.month, it.day) } } ?: JalaliCalendarCandidate.fromJdn(dateJdn.toLong()).let { "%04d/%02d/%02d".format(it.year, it.month, it.day) })
    }
    var description by remember(event?.id) { mutableStateOf(event?.description.orEmpty()) }
    var type by remember(event?.id) { mutableStateOf(event?.type ?: EventType.ALL_DAY) }
    var start by remember(event?.id) { mutableStateOf(event?.startMinute?.let(::formatMinute).orEmpty()) }
    var end by remember(event?.id) { mutableStateOf(event?.endMinute?.let(::formatMinute).orEmpty()) }
    var categoryId by remember(event?.id) { mutableStateOf(event?.categoryId) }
    var reminderMode by remember(event?.id) { mutableStateOf("INHERIT") }
    var reminderValues by remember(event?.id) {
        mutableStateOf(if (event?.type == EventType.TIMED) "60,10" else "09:00,18:00")
    }
    var reminderSettingsLoaded by remember(event?.id) { mutableStateOf(event == null) }
    var pendingSavedReminderEventId by remember(event?.id) { mutableStateOf<String?>(null) }

    LaunchedEffect(reminderDao, event?.id) {
        val current = event
        if (current == null) {
            reminderSettingsLoaded = true
        } else {
            val (settings, reminders) = withContext(Dispatchers.IO) {
                reminderDao.getSettings(current.id) to reminderDao.getReminders(current.id)
            }
            reminderMode = settings?.mode ?: "INHERIT"
            if (reminderMode == "CUSTOM") {
                reminderValues = if (current.type == EventType.TIMED) {
                    reminders.mapNotNull { it.offsetMinutes }.joinToString(",")
                } else {
                    reminders.mapNotNull { it.minuteOfDay }.joinToString(",") { formatMinute(it) }
                }
            }
            reminderSettingsLoaded = true
        }
    }
    var repeatEnabled by remember(event?.id) { mutableStateOf(false) }
    var recurrenceFrequency by remember(event?.id) { mutableStateOf(RecurrenceFrequency.DAILY) }
    var recurrenceInterval by remember(event?.id) { mutableStateOf("1") }
    val initialWeekday = remember(dateJdn) {
        val date = JalaliCalendarCandidate.fromJdn(dateJdn.toLong())
        JalaliCalendarCandidate.dayOfWeek(date.year, date.month, date.day)
    }
    var recurrenceWeekdays by remember(event?.id, dateJdn) { mutableStateOf(setOf(initialWeekday)) }
    val categoriesFlow = remember(categoryRepository) { categoryRepository.observeAll() }
    val categories by categoriesFlow.collectAsState(initial = emptyList())
    var showCategoryPicker by remember { mutableStateOf(false) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    if (showStartPicker) {
        EventTimePickerDialog(
            title = "انتخاب ساعت شروع",
            initialValue = start,
            onDismiss = { showStartPicker = false },
            onConfirm = { value -> start = value; showStartPicker = false; error = null },
        )
    }
    if (showEndPicker) {
        EventTimePickerDialog(
            title = "انتخاب ساعت پایان",
            initialValue = end,
            onDismiss = { showEndPicker = false },
            onConfirm = { value -> end = value; showEndPicker = false; error = null },
        )
    }

    if (showCategoryPicker) {
        AlertDialog(
            onDismissRequest = { showCategoryPicker = false },
            title = { Text("انتخاب دسته") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = categoryId == null, onClick = { categoryId = null; showCategoryPicker = false })
                        Text("بدون دسته")
                    }
                    categories.forEach { category ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = categoryId == category.id, onClick = { categoryId = category.id; showCategoryPicker = false })
                            Text(category.name)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCategoryPicker = false }) { Text("بستن") } },
        )
    }

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text(if (event == null) "رویداد جدید" else "ویرایش رویداد") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = eventDateText,
                    onValueChange = { eventDateText = it; error = null },
                    label = { Text("تاریخ شمسی (سال/ماه/روز)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = title, onValueChange = { title = it; error = null },
                    label = { Text("عنوان") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = description, onValueChange = { description = it; error = null },
                    label = { Text("توضیحات (اختیاری)") }, minLines = 2, maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = type == EventType.ALL_DAY, onClick = { type = EventType.ALL_DAY; if (reminderMode == "CUSTOM") reminderValues = "09:00,18:00" })
                    Text("تمام‌روز")
                    RadioButton(selected = type == EventType.TIMED, onClick = { type = EventType.TIMED; if (reminderMode == "CUSTOM") reminderValues = "60,10" })
                    Text("زمان‌دار")
                }
                OutlinedButton(onClick = { showCategoryPicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("دسته: " + (categories.firstOrNull { it.id == categoryId }?.name ?: "بدون دسته"))
                }
                if (allowReminderCustomization) {
                    Text("یادآور این رویداد", style = MaterialTheme.typography.labelLarge)
                    Text(
                        "در رویداد تکرارشونده، این تنظیم روی تمام سری اعمال می‌شود.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    listOf("INHERIT" to "استفاده از پیش‌فرض سراسری", "CUSTOM" to "تنظیم اختصاصی", "DISABLED" to "بدون یادآور").forEach { (mode, label) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = reminderMode == mode, onClick = { reminderMode = mode; error = null })
                            Text(label)
                        }
                    }
                    if (reminderMode == "CUSTOM") {
                        OutlinedTextField(
                            value = reminderValues,
                            onValueChange = { reminderValues = it; error = null },
                            enabled = reminderSettingsLoaded,
                            label = { Text(if (type == EventType.TIMED) "فاصله‌ها به دقیقه (مثلاً ۶۰،۱۰)" else "ساعت‌های محلی (مثلاً ۰۹:۰۰،۱۸:۰۰)") },
                            supportingText = { Text(if (type == EventType.TIMED) "چند یادآور را با کاما جدا کنید؛ هر مقدار ۱ تا ۵۲۵۶۰۰ دقیقه." else "چند ساعت را با کاما جدا کنید؛ قالب ساعت:دقیقه.") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                if (allowRecurrenceCreation && onSaveRecurring != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = repeatEnabled, onCheckedChange = { repeatEnabled = it; error = null })
                        Text("تکرار این رویداد")
                    }
                    if (repeatEnabled) {
                        Text("الگوی تکرار", style = MaterialTheme.typography.labelLarge)
                        listOf(
                            RecurrenceFrequency.DAILY to "روزانه",
                            RecurrenceFrequency.WEEKLY to "هفتگی",
                            RecurrenceFrequency.MONTHLY to "ماهانه",
                            RecurrenceFrequency.YEARLY to "سالانه",
                        ).forEach { (frequency, label) ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = recurrenceFrequency == frequency,
                                    onClick = { recurrenceFrequency = frequency; error = null },
                                )
                                Text(label)
                            }
                        }
                        OutlinedTextField(
                            value = recurrenceInterval,
                            onValueChange = { recurrenceInterval = it; error = null },
                            label = { Text("فاصله تکرار (۱ تا ۳۶۵)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (recurrenceFrequency == RecurrenceFrequency.WEEKLY) {
                            Text("روزهای هفته", style = MaterialTheme.typography.labelLarge)
                            listOf(
                                0 to "شنبه", 1 to "یکشنبه", 2 to "دوشنبه", 3 to "سه‌شنبه",
                                4 to "چهارشنبه", 5 to "پنجشنبه", 6 to "جمعه",
                            ).forEach { (index, label) ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = index in recurrenceWeekdays,
                                        onCheckedChange = { checked ->
                                            recurrenceWeekdays = if (checked) recurrenceWeekdays + index
                                                else recurrenceWeekdays - index
                                            error = null
                                        },
                                    )
                                    Text(label)
                                }
                            }
                        }
                    }
                }
                if (type == EventType.TIMED) {
                    OutlinedButton(onClick = { showStartPicker = true; error = null }, modifier = Modifier.fillMaxWidth()) {
                        Text("ساعت شروع: ${start.ifBlank { "انتخاب ساعت" }}")
                    }
                    OutlinedButton(onClick = { showEndPicker = true; error = null }, modifier = Modifier.fillMaxWidth()) {
                        Text("ساعت پایان: ${end.ifBlank { "اختیاری - انتخاب ساعت" }}")
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            TextButton(enabled = !saving && reminderSettingsLoaded, onClick = {
                val startMinute = if (type == EventType.TIMED) parseMinute(start) else null
                val endMinute = if (type == EventType.TIMED && end.isNotBlank()) parseMinute(end) else null
                if (type == EventType.TIMED && (startMinute == null || (end.isNotBlank() && endMinute == null))) {
                    error = "زمان را با قالب ساعت:دقیقه وارد کنید."
                    return@TextButton
                }
                val resolvedDateJdn = parseJalaliDateJdn(eventDateText)
                if (resolvedDateJdn == null) {
                    error = "تاریخ شمسی معتبر نیست. نمونه: ۱۴۰۵/۰۹/۲۷"
                    return@TextButton
                }
                val rule = if (repeatEnabled) {
                    val interval = recurrenceInterval.toIntOrNull()
                    if (interval == null || interval !in 1..365) {
                        error = "فاصله تکرار باید عددی بین ۱ تا ۳۶۵ باشد."
                        return@TextButton
                    }
                    if (recurrenceFrequency == RecurrenceFrequency.WEEKLY && recurrenceWeekdays.isEmpty()) {
                        error = "برای تکرار هفتگی حداقل یک روز را انتخاب کنید."
                        return@TextButton
                    }
                    RecurrenceRule(
                        frequency = recurrenceFrequency,
                        interval = interval,
                        weekdays = if (recurrenceFrequency == RecurrenceFrequency.WEEKLY) recurrenceWeekdays else emptySet(),
                    )
                } else null
                val parsedReminderValues = if (allowReminderCustomization && reminderMode == "CUSTOM") {
                    parseReminderValues(reminderValues, type)
                } else emptyList()
                if (allowReminderCustomization && reminderMode == "CUSTOM" && parsedReminderValues == null) {
                    error = if (type == EventType.TIMED)
                        "فاصله‌ها باید عددی، یکتا و بین ۱ تا ۵۲۵۶۰۰ دقیقه باشند."
                    else "ساعت‌ها باید یکتا و در قالب ساعت:دقیقه باشند."
                    return@TextButton
                }
                val draft = EventDraft(
                    title = title,
                    description = description,
                    dateJdn = resolvedDateJdn,
                    type = type,
                    startMinute = startMinute,
                    endMinute = endMinute,
                    categoryId = categoryId,
                )
                scope.launch {
                    saving = true
                    try {
                        if (pendingSavedReminderEventId != null) {
                            withContext(Dispatchers.IO) {
                                persistReminderSettings(reminderDao, pendingSavedReminderEventId!!, reminderMode, type, parsedReminderValues ?: emptyList())
                            }
                            pendingSavedReminderEventId = null
                            onSaved()
                        } else {
                            when (val result = if (rule != null) {
                                val saveRecurring = onSaveRecurring
                                    ?: throw IllegalStateException("ذخیره تکرار در این فرم فعال نیست.")
                                saveRecurring(draft, rule)
                            } else onSave(draft)) {
                                is EventWriteResult.Saved -> {
                                    if (allowReminderCustomization) {
                                        try {
                                            withContext(Dispatchers.IO) {
                                                persistReminderSettings(reminderDao, result.event.id, reminderMode, type, parsedReminderValues ?: emptyList())
                                            }
                                            onSaved()
                                        } catch (cancelled: CancellationException) {
                                            throw cancelled
                                        } catch (_: Exception) {
                                            pendingSavedReminderEventId = result.event.id
                                            error = "رویداد ذخیره شد، اما تنظیم یادآور ذخیره نشد. دوباره «ذخیره» را بزنید تا فقط تنظیم یادآور تکمیل شود."
                                        }
                                    } else onSaved()
                                }
                                is EventWriteResult.Rejected -> error = validationMessage(result.error)
                                EventWriteResult.NotFound -> error = "این رویداد دیگر وجود ندارد."
                                EventWriteResult.Failed -> error = "ذخیره رویداد انجام نشد. دوباره تلاش کنید."
                            }
                        }
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        error = "ذخیره انجام نشد. دوباره تلاش کنید."
                    } finally {
                        saving = false
                    }
                }
            }) { Text(if (saving) "در حال ذخیره…" else "ذخیره") }
        },
        dismissButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onDelete != null) TextButton(enabled = !saving, onClick = onDelete) { Text("حذف") }
                TextButton(enabled = !saving, onClick = onDismiss) { Text("انصراف") }
            }
        },
    )
}


private fun parseReminderValues(raw: String, type: EventType): List<Int>? {
    val parts = raw.split(',').map { it.trim() }
    if (parts.isEmpty() || parts.any { it.isBlank() }) return null
    val values = parts.map { part ->
        if (type == EventType.TIMED) normalizeReminderDigits(part).toIntOrNull()
        else parseMinute(part)
    }
    if (values.any { it == null }) return null
    val parsed = values.filterNotNull()
    if (parsed.distinct().size != parsed.size) return null
    return when (type) {
        EventType.TIMED -> parsed.takeIf { it.all { value -> value in 1..525600 } }
        EventType.ALL_DAY -> parsed.takeIf { it.all { value -> value in 0..1439 } }
    }
}

private fun normalizeReminderDigits(value: String): String = buildString {
    value.forEach { ch ->
        append(when (ch) {
            in '۰'..'۹' -> ('0'.code + ch.code - '۰'.code).toChar()
            in '٠'..'٩' -> ('0'.code + ch.code - '٠'.code).toChar()
            else -> ch
        })
    }
}

private suspend fun persistReminderSettings(
    dao: ReminderDao,
    eventId: String,
    mode: String,
    type: EventType,
    values: List<Int>,
) {
    val rows = if (mode == "CUSTOM") values.mapIndexed { index, value ->
        EventReminderEntity(
            id = UUID.randomUUID().toString(),
            eventId = eventId,
            triggerKind = if (type == EventType.TIMED) "OFFSET_BEFORE" else "ALL_DAY_AT",
            offsetMinutes = if (type == EventType.TIMED) value else null,
            minuteOfDay = if (type == EventType.ALL_DAY) value else null,
            sortOrder = index,
        )
    } else emptyList()
    dao.replaceEventReminders(EventReminderSettingsEntity(eventId, mode), rows)
}

@Composable
private fun EventTimePickerDialog(
    title: String,
    initialValue: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val initialMinute = parseMinute(initialValue)
    val pickerState = rememberTimePickerState(
        initialHour = initialMinute?.div(60) ?: 9,
        initialMinute = initialMinute?.rem(60) ?: 0,
        is24Hour = true,
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { TimePicker(state = pickerState) },
        confirmButton = {
            TextButton(onClick = {
                onConfirm("%02d:%02d".format(pickerState.hour, pickerState.minute))
            }) { Text("تأیید") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
    )
}

private fun parseJalaliDateJdn(raw: String): Int? {
    val normalized = buildString {
        raw.forEach { ch -> append(when (ch) {
            in '۰'..'۹' -> ('0'.code + ch.code - '۰'.code).toChar()
            in '٠'..'٩' -> ('0'.code + ch.code - '٠'.code).toChar()
            else -> ch
        }) }
    }
    val parts = normalized.split('/', '-', '.')
    if (parts.size != 3) return null
    val year = parts[0].toIntOrNull() ?: return null
    val month = parts[1].toIntOrNull() ?: return null
    val day = parts[2].toIntOrNull() ?: return null
    if (!JalaliCalendarCandidate.isValidDate(year, month, day)) return null
    return JalaliCalendarCandidate.toJdn(year, month, day).toInt()
}

private fun parseMinute(raw: String): Int? {
    val normalized = buildString {
        raw.forEach { ch ->
            append(
                when (ch) {
                    in '۰'..'۹' -> ('0'.code + (ch.code - '۰'.code)).toChar()
                    in '٠'..'٩' -> ('0'.code + (ch.code - '٠'.code)).toChar()
                    else -> ch
                }
            )
        }
    }
    val parts = normalized.split(':')
    if (parts.size != 2) return null
    val hour = parts[0].toIntOrNull() ?: return null
    val minute = parts[1].toIntOrNull() ?: return null
    if (hour !in 0..23 || minute !in 0..59) return null
    return hour * 60 + minute
}

private fun formatMinute(value: Int): String = "%02d:%02d".format(value / 60, value % 60)

private fun formatEventTime(event: CalendarEvent): String {
    val start = event.startMinute?.let(::formatMinute) ?: return "زمان‌دار"
    val end = event.endMinute?.let { " تا ${formatMinute(it)}" }.orEmpty()
    return start + end
}

private fun validationMessage(error: EventValidationError): String = when (error) {
    EventValidationError.EMPTY_TITLE -> "عنوان رویداد را وارد کنید."
    EventValidationError.TITLE_TOO_LONG -> "عنوان بیش از ۸۰ نویسه است."
    EventValidationError.DESCRIPTION_TOO_LONG -> "توضیحات بیش از حد مجاز است."
    EventValidationError.DATE_OUT_OF_RANGE -> "تاریخ انتخاب‌شده پشتیبانی نمی‌شود."
    EventValidationError.ALL_DAY_HAS_TIME -> "رویداد تمام‌روز نباید ساعت داشته باشد."
    EventValidationError.TIMED_START_REQUIRED -> "ساعت شروع الزامی است."
    EventValidationError.START_TIME_OUT_OF_RANGE -> "ساعت شروع معتبر نیست."
    EventValidationError.END_TIME_OUT_OF_RANGE -> "ساعت پایان معتبر نیست."
    EventValidationError.END_NOT_AFTER_START -> "ساعت پایان باید بعد از شروع باشد."
}
