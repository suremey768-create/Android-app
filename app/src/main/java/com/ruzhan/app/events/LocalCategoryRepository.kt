package com.ruzhan.app.events

import com.ruzhan.app.data.local.CategoryDao
import com.ruzhan.app.data.local.CategoryEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.Normalizer
import java.util.Locale
import java.util.UUID

/** Local-only category operations. Built-ins are immutable and custom deletion is transactional. */
class LocalCategoryRepository(
    private val dao: CategoryDao,
    private val idFactory: () -> String = { UUID.randomUUID().toString().lowercase(Locale.ROOT) },
) {
    fun observeAll(): Flow<List<EventCategory>> =
        dao.observeAll().map { rows -> rows.map { it.toDomain() } }

    suspend fun getAll(): List<EventCategory> = dao.getAll().map { it.toDomain() }

    suspend fun create(name: String, colorArgb: Int): CategoryWriteResult {
        val normalized = normalizeName(name) ?: return CategoryWriteResult.Rejected(
            if (name.isBlank()) CategoryValidationError.EMPTY_NAME else CategoryValidationError.NAME_TOO_LONG,
        )
        if (hasDuplicate(normalized)) return CategoryWriteResult.Rejected(CategoryValidationError.DUPLICATE_NAME)
        val nextOrder = (dao.getAll().maxOfOrNull { it.sortOrder } ?: 30) + 10
        val entity = CategoryEntity(idFactory(), normalized, colorArgb, false, nextOrder)
        dao.insert(entity)
        return CategoryWriteResult.Saved(entity.toDomain())
    }

    suspend fun updateCustom(id: String, name: String, colorArgb: Int): CategoryWriteResult {
        val category = dao.findById(id) ?: return CategoryWriteResult.Rejected(CategoryValidationError.NOT_FOUND)
        if (category.isBuiltIn) return CategoryWriteResult.Rejected(CategoryValidationError.BUILT_IN_PROTECTED)
        val normalized = normalizeName(name) ?: return CategoryWriteResult.Rejected(
            if (name.isBlank()) CategoryValidationError.EMPTY_NAME else CategoryValidationError.NAME_TOO_LONG,
        )
        if (hasDuplicate(normalized, excludingId = id)) {
            return CategoryWriteResult.Rejected(CategoryValidationError.DUPLICATE_NAME)
        }
        val updated = category.copy(name = normalized, colorArgb = colorArgb)
        dao.update(updated)
        return CategoryWriteResult.Saved(updated.toDomain())
    }

    suspend fun rename(id: String, name: String): CategoryWriteResult {
        val category = dao.findById(id) ?: return CategoryWriteResult.Rejected(CategoryValidationError.NOT_FOUND)
        if (category.isBuiltIn) return CategoryWriteResult.Rejected(CategoryValidationError.BUILT_IN_PROTECTED)
        val normalized = normalizeName(name) ?: return CategoryWriteResult.Rejected(
            if (name.isBlank()) CategoryValidationError.EMPTY_NAME else CategoryValidationError.NAME_TOO_LONG,
        )
        if (hasDuplicate(normalized, excludingId = id)) {
            return CategoryWriteResult.Rejected(CategoryValidationError.DUPLICATE_NAME)
        }
        val updated = category.copy(name = normalized)
        dao.update(updated)
        return CategoryWriteResult.Saved(updated.toDomain())
    }

    suspend fun recolor(id: String, colorArgb: Int): CategoryWriteResult {
        val category = dao.findById(id) ?: return CategoryWriteResult.Rejected(CategoryValidationError.NOT_FOUND)
        if (category.isBuiltIn) return CategoryWriteResult.Rejected(CategoryValidationError.BUILT_IN_PROTECTED)
        val updated = category.copy(colorArgb = colorArgb)
        dao.update(updated)
        return CategoryWriteResult.Saved(updated.toDomain())
    }

    suspend fun deleteCustom(id: String, reassignToId: String): CategoryWriteResult {
        val category = dao.findById(id) ?: return CategoryWriteResult.Rejected(CategoryValidationError.NOT_FOUND)
        if (category.isBuiltIn) return CategoryWriteResult.Rejected(CategoryValidationError.BUILT_IN_PROTECTED)
        if (id == reassignToId || dao.findById(reassignToId) == null) {
            return CategoryWriteResult.Rejected(CategoryValidationError.INVALID_REASSIGNMENT)
        }
        return if (dao.reassignEventsAndDelete(id, reassignToId)) {
            CategoryWriteResult.Saved(category.toDomain())
        } else {
            CategoryWriteResult.Rejected(CategoryValidationError.NOT_FOUND)
        }
    }

    private suspend fun hasDuplicate(name: String, excludingId: String? = null): Boolean {
        val key = duplicateKey(name)
        return dao.getAll().any { it.id != excludingId && duplicateKey(it.name) == key }
    }

    private fun normalizeName(value: String): String? {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) return null
        if (trimmed.codePointCount(0, trimmed.length) > BuiltInCategories.MAX_NAME_LENGTH) return null
        return trimmed
    }

    private fun duplicateKey(value: String): String =
        Normalizer.normalize(value, Normalizer.Form.NFKC).lowercase(Locale.ROOT)

    private fun CategoryEntity.toDomain() = EventCategory(id, name, colorArgb, isBuiltIn, sortOrder)
}
