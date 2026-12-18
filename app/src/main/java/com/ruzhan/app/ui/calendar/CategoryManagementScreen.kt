package com.ruzhan.app.ui.calendar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ruzhan.app.events.CategoryValidationError
import com.ruzhan.app.events.CategoryWriteResult
import com.ruzhan.app.events.EventCategory
import com.ruzhan.app.events.LocalCategoryRepository
import kotlinx.coroutines.launch

private val CATEGORY_COLORS = listOf(
    "آبی" to 0xFF1976D2.toInt(),
    "نارنجی" to 0xFFFF8F00.toInt(),
    "سبز" to 0xFF388E3C.toInt(),
    "بنفش" to 0xFF7B1FA2.toInt(),
    "قرمز" to 0xFFD32F2F.toInt(),
    "فیروزه‌ای" to 0xFF008C95.toInt(),
)

@Composable
internal fun CategoryManagementScreen(
    repository: LocalCategoryRepository,
    onBack: () -> Unit,
) {
    val categoriesFlow = remember(repository) { repository.observeAll() }
    val categories by categoriesFlow.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<EventCategory?>(null) }
    var creating by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<EventCategory?>(null) }
    var reassignmentTarget by remember { mutableStateOf("personal") }
    var message by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            TextButton(onClick = onBack) { Text("بازگشت به تقویم") }
            Text("مدیریت دسته‌ها", style = MaterialTheme.typography.titleLarge)
        }
        Text(
            "دسته‌های پیش‌فرض قابل حذف یا ویرایش نیستند. می‌توانید دسته‌های دلخواه بسازید.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(onClick = { creating = true; message = null }, modifier = Modifier.fillMaxWidth()) {
            Text("افزودن دسته")
        }
        message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories, key = { it.id }) { category ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            modifier = Modifier.size(18.dp),
                            shape = CircleShape,
                            color = Color(category.colorArgb),
                        ) {}
                        Column(modifier = Modifier.weight(1f)) {
                            Text(category.name, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                if (category.isBuiltIn) "پیش‌فرض و محافظت‌شده" else "دسته دلخواه",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (!category.isBuiltIn) {
                            TextButton(onClick = { editing = category; message = null }) { Text("ویرایش") }
                            TextButton(onClick = {
                                deleting = category
                                reassignmentTarget = categories.firstOrNull { it.id != category.id }?.id ?: "personal"
                            }) { Text("حذف") }
                        }
                    }
                }
            }
        }
    }

    if (creating || editing != null) {
        CategoryEditorDialog(
            category = editing,
            onDismiss = { creating = false; editing = null },
            onSave = { name, color ->
                scope.launch {
                    val result = if (editing == null) repository.create(name, color)
                    else repository.updateCustom(editing!!.id, name, color)
                    when (result) {
                        is CategoryWriteResult.Saved -> {
                            creating = false
                            editing = null
                            message = null
                        }
                        is CategoryWriteResult.Rejected -> message = categoryError(result.error)
                    }
                }
            },
        )
    }

    deleting?.let { category ->
        val targets = categories.filter { it.id != category.id }
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("حذف دسته «${category.name}»") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("رویدادهای این دسته به کدام دسته منتقل شوند؟")
                    targets.forEach { target ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { reassignmentTarget = target.id },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = reassignmentTarget == target.id,
                                onClick = { reassignmentTarget = target.id },
                            )
                            Text(target.name)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        when (val result = repository.deleteCustom(category.id, reassignmentTarget)) {
                            is CategoryWriteResult.Saved -> {
                                deleting = null
                                message = null
                            }
                            is CategoryWriteResult.Rejected -> message = categoryError(result.error)
                        }
                    }
                }) { Text("انتقال و حذف") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("انصراف") } },
        )
    }
}

@Composable
private fun CategoryEditorDialog(
    category: EventCategory?,
    onDismiss: () -> Unit,
    onSave: (String, Int) -> Unit,
) {
    var name by remember(category?.id) { mutableStateOf(category?.name.orEmpty()) }
    var color by remember(category?.id) {
        mutableStateOf(category?.colorArgb ?: CATEGORY_COLORS.first().second)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (category == null) "دسته جدید" else "ویرایش دسته") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("نام دسته") },
                    singleLine = true,
                )
                Text("رنگ دسته", style = MaterialTheme.typography.labelLarge)
                CATEGORY_COLORS.forEach { (label, argb) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { color = argb },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = color == argb, onClick = { color = argb })
                        Surface(
                            modifier = Modifier.size(16.dp),
                            shape = CircleShape,
                            color = Color(argb),
                        ) {}
                        Text(label, modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(name, color) }) { Text("ذخیره") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
    )
}

private fun categoryError(error: CategoryValidationError): String = when (error) {
    CategoryValidationError.EMPTY_NAME -> "نام دسته را وارد کنید."
    CategoryValidationError.NAME_TOO_LONG -> "نام دسته نباید بیش از ۳۲ نویسه باشد."
    CategoryValidationError.DUPLICATE_NAME -> "دسته‌ای با این نام وجود دارد."
    CategoryValidationError.BUILT_IN_PROTECTED -> "دسته‌های پیش‌فرض قابل تغییر نیستند."
    CategoryValidationError.NOT_FOUND -> "دسته پیدا نشد."
    CategoryValidationError.INVALID_REASSIGNMENT -> "دسته مقصد معتبر نیست."
}
