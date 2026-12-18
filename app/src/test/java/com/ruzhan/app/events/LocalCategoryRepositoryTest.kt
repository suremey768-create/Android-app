package com.ruzhan.app.events

import com.ruzhan.app.data.local.CategoryDao
import com.ruzhan.app.data.local.CategoryEntity
import com.ruzhan.app.data.local.EventEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalCategoryRepositoryTest {
    private class FakeCategoryDao : CategoryDao {
        private val rows = linkedMapOf<String, CategoryEntity>()
        val events = linkedMapOf<String, EventEntity>()
        private val stream = MutableStateFlow<List<CategoryEntity>>(emptyList())

        init {
            listOf(
                CategoryEntity(BuiltInCategories.PERSONAL_ID, "شخصی", 0xFF0000FF.toInt(), true, 10),
                CategoryEntity(BuiltInCategories.WORK_ID, "کاری", 0xFFFF8C00.toInt(), true, 20),
                CategoryEntity(BuiltInCategories.FAMILY_ID, "خانوادگی", 0xFF008000.toInt(), true, 30),
            ).forEach { rows[it.id] = it }
            publish()
        }

        override fun observeAll(): Flow<List<CategoryEntity>> = stream
        override suspend fun getAll() = rows.values.sortedBy { it.sortOrder }
        override suspend fun findById(id: String) = rows[id]
        override suspend fun insert(category: CategoryEntity) {
            check(category.id !in rows)
            check(rows.values.none { it.name.equals(category.name, ignoreCase = true) })
            rows[category.id] = category
            publish()
        }
        override suspend fun update(category: CategoryEntity): Int {
            if (category.id !in rows) return 0
            rows[category.id] = category
            publish()
            return 1
        }
        override suspend fun deleteCustomById(id: String): Int {
            val row = rows[id] ?: return 0
            if (row.isBuiltIn) return 0
            rows.remove(id)
            publish()
            return 1
        }
        override suspend fun moveEvents(sourceId: String, targetId: String): Int {
            var moved = 0
            events.entries.toList().forEach { (id, event) ->
                if (event.categoryId == sourceId) {
                    events[id] = event.copy(categoryId = targetId)
                    moved++
                }
            }
            return moved
        }
        override suspend fun moveRecurrenceExceptionCategories(sourceId: String, targetId: String): Int = 0
        override suspend fun reassignEventsAndDelete(sourceId: String, targetId: String): Boolean {
            val source = rows[sourceId] ?: return false
            if (source.isBuiltIn || sourceId == targetId || targetId !in rows) return false
            moveEvents(sourceId, targetId)
            return deleteCustomById(sourceId) == 1
        }
        private fun publish() { stream.value = rows.values.sortedBy { it.sortOrder } }
    }

    private val dao = FakeCategoryDao()
    private var nextId = 0
    private val repository = LocalCategoryRepository(dao) { "custom-${++nextId}" }

    @Test
    fun builtInsAreSeededInStableOrderAndCannotBeRenamedOrDeleted() = runBlocking {
        assertEquals(
            listOf("personal", "work", "family"),
            repository.getAll().map { it.id },
        )
        assertEquals(
            CategoryWriteResult.Rejected(CategoryValidationError.BUILT_IN_PROTECTED),
            repository.rename("work", "دفتر"),
        )
        assertEquals(
            CategoryWriteResult.Rejected(CategoryValidationError.BUILT_IN_PROTECTED),
            repository.deleteCustom("family", "personal"),
        )
    }

    @Test
    fun createsNormalizesNameAndRejectsDuplicate() = runBlocking {
        val created = repository.create("  دانشگاه  ", 0xFF123456.toInt())
        assertTrue(created is CategoryWriteResult.Saved)
        assertEquals("دانشگاه", (created as CategoryWriteResult.Saved).category.name)
        assertEquals(
            CategoryWriteResult.Rejected(CategoryValidationError.DUPLICATE_NAME),
            repository.create("دانشگاه", 0),
        )
    }

    @Test
    fun rejectsEmptyAndOverlongNames() = runBlocking {
        assertEquals(
            CategoryWriteResult.Rejected(CategoryValidationError.EMPTY_NAME),
            repository.create("   ", 0),
        )
        assertEquals(
            CategoryWriteResult.Rejected(CategoryValidationError.NAME_TOO_LONG),
            repository.create("الف".repeat(33), 0),
        )
    }

    @Test
    fun customCategoryCanBeRenamedAndRecolored() = runBlocking {
        val category = (repository.create("پروژه", 1) as CategoryWriteResult.Saved).category
        val renamed = repository.rename(category.id, "مشتریان") as CategoryWriteResult.Saved
        assertEquals("مشتریان", renamed.category.name)
        val recolored = repository.recolor(category.id, 0xFFABCDEF.toInt()) as CategoryWriteResult.Saved
        assertEquals(0xFFABCDEF.toInt(), recolored.category.colorArgb)
    }

    @Test
    fun deletionMovesEventsToSelectedCategoryBeforeRemovingCustomCategory() = runBlocking {
        val custom = (repository.create("موقت", 1) as CategoryWriteResult.Saved).category
        dao.events["event-1"] = EventEntity(
            id = "event-1", title = "جلسه", description = null, dateJdn = 100,
            eventType = "ALL_DAY", startMinute = null, endMinute = null,
            createdAt = 1, updatedAt = 1, categoryId = custom.id,
        )
        val deleted = repository.deleteCustom(custom.id, BuiltInCategories.WORK_ID)
        assertTrue(deleted is CategoryWriteResult.Saved)
        assertEquals(BuiltInCategories.WORK_ID, dao.events.getValue("event-1").categoryId)
        assertFalse(repository.getAll().any { it.id == custom.id })
    }

    @Test
    fun deletionRejectsSelfAndMissingReassignmentTargets() = runBlocking {
        val custom = (repository.create("موقت", 1) as CategoryWriteResult.Saved).category
        assertEquals(
            CategoryWriteResult.Rejected(CategoryValidationError.INVALID_REASSIGNMENT),
            repository.deleteCustom(custom.id, custom.id),
        )
        assertEquals(
            CategoryWriteResult.Rejected(CategoryValidationError.INVALID_REASSIGNMENT),
            repository.deleteCustom(custom.id, "missing"),
        )
    }
}
