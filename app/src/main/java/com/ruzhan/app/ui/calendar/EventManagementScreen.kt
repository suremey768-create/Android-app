package com.ruzhan.app.ui.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ruzhan.app.calendar.core.JalaliCalendarCandidate
import com.ruzhan.app.events.CalendarEvent
import com.ruzhan.app.events.EventCategory
import com.ruzhan.app.events.LocalCategoryRepository
import com.ruzhan.app.events.LocalEventRepository
import com.ruzhan.app.data.local.ReminderDao
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
internal fun EventManagementScreen(eventRepository: LocalEventRepository, categoryRepository: LocalCategoryRepository, reminderDao: ReminderDao, onReminderScheduleChanged: () -> Unit, onBack: () -> Unit) {
    var query by remember { mutableStateOf("") }
    var categoryId by remember { mutableStateOf<String?>(null) }
    var fromText by remember { mutableStateOf("") }
    var throughText by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<CalendarEvent?>(null) }
    var deleting by remember { mutableStateOf<CalendarEvent?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    val fromJdn = remember(fromText) { parseFilterDate(fromText) }
    val throughJdn = remember(throughText) { parseFilterDate(throughText) }
    val invalidRange = (fromText.isNotBlank() && fromJdn == null) ||
        (throughText.isNotBlank() && throughJdn == null) ||
        (fromJdn != null && throughJdn != null && fromJdn > throughJdn)
    val flow = remember(eventRepository, query, categoryId, fromJdn, throughJdn) {
        eventRepository.observeFiltered(query, categoryId, fromJdn, throughJdn)
    }
    val results by flow.collectAsState(initial = emptyList())
    val events = if (invalidRange) emptyList() else results
    val categoriesFlow = remember(categoryRepository) { categoryRepository.observeAll() }
    val categories by categoriesFlow.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onBack) { Text("بازگشت") }
            Text("مدیریت رویدادها", style = MaterialTheme.typography.titleLarge)
        }
        OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(), label = { Text("جست‌وجو در عنوان") }, singleLine = true)
        Text("فیلتر دسته", style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            TextButton(onClick = { categoryId = null }) { Text(if (categoryId == null) "✓ همه" else "همه") }
            categories.forEach { item ->
                TextButton(onClick = { categoryId = if (categoryId == item.id) null else item.id }) {
                    Text((if (categoryId == item.id) "✓ " else "") + item.name)
                }
            }
        }
        Text(
            "سری‌های تکرارشونده در این صفحه بر اساس تاریخ شروع مدیریت می‌شوند؛ برای تغییر یا حذف یک نوبت، از تقویم همان روز استفاده کنید.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text("محدوده تاریخ شمسی (اختیاری)", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = fromText, onValueChange = { fromText = it }, modifier = Modifier.weight(1f), label = { Text("از تاریخ") }, placeholder = { Text("۱۴۰۵/۰۱/۰۱") }, singleLine = true)
            OutlinedTextField(value = throughText, onValueChange = { throughText = it }, modifier = Modifier.weight(1f), label = { Text("تا تاریخ") }, placeholder = { Text("۱۴۰۵/۱۲/۲۹") }, singleLine = true)
        }
        if (invalidRange) Text("محدوده تاریخ معتبر نیست.", color = MaterialTheme.colorScheme.error)
        message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Text("نتایج: ${events.size}", style = MaterialTheme.typography.labelLarge)
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(events, key = { it.id }) { event ->
                EventRow(
                    event,
                    categories.firstOrNull { it.id == event.categoryId },
                    onEdit = { editing = event },
                    onDelete = { deleting = event },
                )
            }
        }
    }

    editing?.let { event ->
        EventEditorDialog(
            dateJdn = event.dateJdn, event = event, categoryRepository = categoryRepository,
            reminderDao = reminderDao,
            onDismiss = { editing = null },
            onSave = { draft ->
                if (event.recurrenceSeriesId != null) {
                    eventRepository.updateRecurringMaster(event.recurrenceSeriesId, draft)
                } else {
                    eventRepository.update(event.id, draft)
                }
            },
            onSaved = { editing = null; message = null; onReminderScheduleChanged() },
            onDelete = { deleting = event; editing = null },
        )
    }
    deleting?.let { event ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("حذف رویداد") },
            text = {
                Text(
                    if (event.recurrenceSeriesId != null)
                        "کل سری تکرارشونده «${event.title}» به‌همراه استثناهای آن حذف شود؟ این کار قابل بازگشت نیست."
                    else "«${event.title}» حذف شود؟ این کار قابل بازگشت نیست."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    deleting = null
                    scope.launch {
                        try {
                            val deleted = if (event.recurrenceSeriesId != null) {
                                eventRepository.deleteRecurringSeries(event.recurrenceSeriesId)
                            } else {
                                eventRepository.delete(event.id)
                            }
                            if (!deleted) message = "رویداد پیدا نشد." else onReminderScheduleChanged()
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            message = "حذف رویداد انجام نشد."
                        }
                    }
                }) { Text("حذف") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("انصراف") } },
        )
    }
}

@Composable
private fun EventRow(event: CalendarEvent, category: EventCategory?, onEdit: () -> Unit, onDelete: () -> Unit) {
    val date = JalaliCalendarCandidate.fromJdn(event.dateJdn.toLong())
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(event.title, style = MaterialTheme.typography.titleMedium)
            if (event.recurrenceSeriesId != null) {
                Text("سری تکرارشونده · مدیریت کل سری", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
            }
            Text("%04d/%02d/%02d".format(date.year, date.month, date.day) + if (event.type.name == "ALL_DAY") " · تمام‌روز" else " · زمان‌دار", style = MaterialTheme.typography.bodySmall)
            Surface(shape = RoundedCornerShape(6.dp), color = category?.let { Color(it.colorArgb) } ?: MaterialTheme.colorScheme.outlineVariant) {
                Text(category?.name ?: "بدون دسته", modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp), color = Color.White, style = MaterialTheme.typography.labelSmall)
            }
            Row {
                TextButton(onClick = onEdit) { Text(if (event.recurrenceSeriesId != null) "ویرایش سری" else "ویرایش") }
                TextButton(onClick = onDelete) { Text(if (event.recurrenceSeriesId != null) "حذف سری" else "حذف") }
            }
        }
    }
}

private fun parseFilterDate(raw: String): Int? {
    if (raw.isBlank()) return null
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
