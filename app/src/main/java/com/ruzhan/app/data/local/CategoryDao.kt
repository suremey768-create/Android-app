package com.ruzhan.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY sort_order ASC, name COLLATE NOCASE ASC, id ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY sort_order ASC, name COLLATE NOCASE ASC, id ASC")
    suspend fun getAll(): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): CategoryEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(category: CategoryEntity)

    @Update
    suspend fun update(category: CategoryEntity): Int

    @Query("DELETE FROM categories WHERE id = :id AND is_built_in = 0")
    suspend fun deleteCustomById(id: String): Int

    @Query("UPDATE events SET category_id = :targetId WHERE category_id = :sourceId")
    suspend fun moveEvents(sourceId: String, targetId: String): Int

    @Query("UPDATE recurrence_exceptions SET category_id = :targetId WHERE category_id = :sourceId")
    suspend fun moveRecurrenceExceptionCategories(sourceId: String, targetId: String): Int

    @Transaction
    suspend fun reassignEventsAndDelete(sourceId: String, targetId: String): Boolean {
        if (sourceId == targetId) return false
        val source = findById(sourceId) ?: return false
        if (source.isBuiltIn || findById(targetId) == null) return false
        moveEvents(sourceId, targetId)
        moveRecurrenceExceptionCategories(sourceId, targetId)
        return deleteCustomById(sourceId) == 1
    }
}
