package com.ruzhan.app.ui.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ruzhan.app.data.local.ReminderDao
import com.ruzhan.app.data.local.ReminderPreferencesEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun ReminderPreferencesDialog(
    reminderDao: ReminderDao,
    notificationPermissionGranted: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onDismiss: () -> Unit,
    onSaved: () -> Unit,
) {
    var enabled by remember { mutableStateOf(true) }
    var timedOffset by remember { mutableStateOf("10") }
    var allDayTime by remember { mutableStateOf("09:00") }
    var loaded by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(reminderDao) {
        val preferences = withContext(Dispatchers.IO) {
            reminderDao.getPreferences() ?: ReminderPreferencesEntity()
        }
        enabled = preferences.enabled
        timedOffset = preferences.timedOffsetMinutes.toString()
        allDayTime = "%02d:%02d".format(
            preferences.allDayMinuteOfDay / 60,
            preferences.allDayMinuteOfDay % 60,
        )
        loaded = true
    }

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text("تنظیم یادآور رویدادها") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = enabled, onCheckedChange = { enabled = it; error = null })
                    Text("فعال بودن یادآورهای رویداد")
                }
                OutlinedTextField(
                    value = timedOffset,
                    onValueChange = { timedOffset = it; error = null },
                    enabled = loaded && enabled,
                    label = { Text("یادآور رویداد زمان‌دار (دقیقه قبل)") },
                    supportingText = { Text("مقدار مجاز: ۱ تا ۵۲۵۶۰۰ دقیقه") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = allDayTime,
                    onValueChange = { allDayTime = it; error = null },
                    enabled = loaded && enabled,
                    label = { Text("ساعت یادآور رویداد تمام‌روز") },
                    supportingText = { Text("ساعت محلی دستگاه، مانند 09:00") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (!notificationPermissionGranted) {
                    Text(
                        "برای نمایش یادآورها باید اجازه اعلان‌های برنامه را از اندروید فعال کنید.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    TextButton(onClick = onRequestNotificationPermission) {
                        Text("درخواست اجازه اعلان")
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                if (!loaded) Text("در حال بارگذاری تنظیمات…", style = MaterialTheme.typography.bodySmall)
                Text(
                    "زمان‌بندی تقریبی است؛ اندروید ممکن است اعلان را کمی زودتر یا دیرتر نمایش دهد.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = loaded && !saving,
                onClick = {
                    val offset = normalizeDigits(timedOffset).toIntOrNull()
                    val time = parseLocalTime(allDayTime)
                    if (enabled && (offset == null || offset !in 1..525600)) {
                        error = "فاصله یادآور باید عددی بین ۱ تا ۵۲۵۶۰۰ دقیقه باشد."
                        return@TextButton
                    }
                    if (enabled && time == null) {
                        error = "ساعت باید در قالب ساعت:دقیقه و بین 00:00 تا 23:59 باشد."
                        return@TextButton
                    }
                    saving = true
                    scope.launch {
                        withContext(Dispatchers.IO) {
                            reminderDao.putPreferences(
                                ReminderPreferencesEntity(
                                    timedOffsetMinutes = offset ?: ReminderPreferencesEntity.DEFAULT_TIMED_OFFSET_MINUTES,
                                    allDayMinuteOfDay = time ?: ReminderPreferencesEntity.DEFAULT_ALL_DAY_MINUTE_OF_DAY,
                                    enabled = enabled,
                                ),
                            )
                        }
                        saving = false
                        onSaved()
                        onDismiss()
                    }
                },
            ) { Text("ذخیره") }
        },
        dismissButton = {
            TextButton(enabled = !saving, onClick = onDismiss) { Text("انصراف") }
        },
    )
}

private fun normalizeDigits(value: String): String = buildString {
    value.forEach { ch ->
        append(
            when (ch) {
                in '۰'..'۹' -> ('0'.code + ch.code - '۰'.code).toChar()
                in '٠'..'٩' -> ('0'.code + ch.code - '٠'.code).toChar()
                else -> ch
            },
        )
    }
}

private fun parseLocalTime(value: String): Int? {
    val parts = normalizeDigits(value.trim()).split(':')
    if (parts.size != 2) return null
    val hour = parts[0].toIntOrNull() ?: return null
    val minute = parts[1].toIntOrNull() ?: return null
    if (hour !in 0..23 || minute !in 0..59) return null
    return hour * 60 + minute
}
