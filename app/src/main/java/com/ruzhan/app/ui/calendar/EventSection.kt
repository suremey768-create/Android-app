package com.ruzhan.app.ui.calendar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ruzhan.app.calendar.core.JalaliCalendarCandidate
import com.ruzhan.app.calendar.core.JalaliDate
import com.ruzhan.app.events.CalendarEvent
import com.ruzhan.app.events.EventDraft
import com.ruzhan.app.events.EventType
import com.ruzhan.app.events.EventValidationError
import com.ruzhan.app.events.EventWriteResult
import com.ruzhan.app.events.LocalEventRepository
import kotlinx.coroutines.launch

@Composable
internal fun EventSection(date: JalaliDate, repository: LocalEventRepository) {
    val dateJdn = remember(date) {
        JalaliCalendarCandidate.toJdn(date.year, date.month, date.day).toInt()
    }
    val eventsFlow = remember(repository, dateJdn) { repository.observeForDate(dateJdn) }
    val events by eventsFlow.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var editorEvent by remember { mutableStateOf<CalendarEvent?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var deleteEvent by remember { mutableStateOf<CalendarEvent?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("رویدادهای این روز", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Button(onClick = { editorEvent = null; showEditor = true; message = null }) {
                    Text("افزودن رویداد")
                }
            }
            if (events.isEmpty()) {
                Text("برای این روز هنوز رویدادی ثبت نشده است.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                events.forEach { event ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable {
                            editorEvent = event
                            showEditor = true
                            message = null
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(event.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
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
            message?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        }
    }

    if (showEditor) {
        EventEditorDialog(
            dateJdn = dateJdn,
            event = editorEvent,
            onDismiss = { showEditor = false },
            onSave = { draft ->
                if (editorEvent == null) repository.create(draft) else repository.update(editorEvent!!.id, draft)
            },
            onSaved = { showEditor = false; message = null },
            onDelete = if (editorEvent != null) ({ deleteEvent = editorEvent; showEditor = false }) else null,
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
                        runCatching { repository.delete(event.id) }
                            .onSuccess { deleted -> message = if (deleted) null else "رویداد پیدا نشد." }
                            .onFailure { message = "حذف رویداد انجام نشد. دوباره تلاش کنید." }
                    }
                }) { Text("حذف") }
            },
            dismissButton = { TextButton(onClick = { deleteEvent = null }) { Text("انصراف") } },
        )
    }
}

@Composable
private fun EventEditorDialog(
    dateJdn: Int,
    event: CalendarEvent?,
    onDismiss: () -> Unit,
    onSave: suspend (EventDraft) -> EventWriteResult,
    onSaved: () -> Unit,
    onDelete: (() -> Unit)?,
) {
    var title by remember(event?.id) { mutableStateOf(event?.title.orEmpty()) }
    var description by remember(event?.id) { mutableStateOf(event?.description.orEmpty()) }
    var type by remember(event?.id) { mutableStateOf(event?.type ?: EventType.ALL_DAY) }
    var start by remember(event?.id) { mutableStateOf(event?.startMinute?.let(::formatMinute).orEmpty()) }
    var end by remember(event?.id) { mutableStateOf(event?.endMinute?.let(::formatMinute).orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text(if (event == null) "رویداد جدید" else "ویرایش رویداد") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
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
                    RadioButton(selected = type == EventType.ALL_DAY, onClick = { type = EventType.ALL_DAY })
                    Text("تمام‌روز")
                    RadioButton(selected = type == EventType.TIMED, onClick = { type = EventType.TIMED })
                    Text("زمان‌دار")
                }
                if (type == EventType.TIMED) {
                    OutlinedTextField(
                        value = start, onValueChange = { start = it; error = null },
                        label = { Text("ساعت شروع (مثلاً 09:30)") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = end, onValueChange = { end = it; error = null },
                        label = { Text("ساعت پایان (اختیاری)") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            TextButton(enabled = !saving, onClick = {
                val startMinute = if (type == EventType.TIMED) parseMinute(start) else null
                val endMinute = if (type == EventType.TIMED && end.isNotBlank()) parseMinute(end) else null
                if (type == EventType.TIMED && (startMinute == null || (end.isNotBlank() && endMinute == null))) {
                    error = "زمان را با قالب ساعت:دقیقه وارد کنید."
                    return@TextButton
                }
                val draft = EventDraft(
                    title = title,
                    description = description,
                    dateJdn = dateJdn,
                    type = type,
                    startMinute = startMinute,
                    endMinute = endMinute,
                )
                scope.launch {
                    saving = true
                    try {
                        when (val result = onSave(draft)) {
                            is EventWriteResult.Saved -> onSaved()
                            is EventWriteResult.Rejected -> error = validationMessage(result.error)
                            EventWriteResult.NotFound -> error = "این رویداد دیگر وجود ندارد."
                        }
                    } catch (_: Exception) {
                        error = "ذخیره رویداد انجام نشد. دوباره تلاش کنید."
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
