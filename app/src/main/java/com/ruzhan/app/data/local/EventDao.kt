package com.ruzhan.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
    @Query("""
        SELECT * FROM events WHERE date_jdn = :dateJdn
        ORDER BY CASE event_type WHEN 'ALL_DAY' THEN 0 ELSE 1 END,
                 start_minute ASC, created_at ASC, id ASC
    """)
    fun observeForDate(dateJdn: Int): Flow<List<EventEntity>>

    @Query("""
        SELECT * FROM events WHERE date_jdn = :dateJdn
        ORDER BY CASE event_type WHEN 'ALL_DAY' THEN 0 ELSE 1 END,
                 start_minute ASC, created_at ASC, id ASC
    """)
    suspend fun getForDate(dateJdn: Int): List<EventEntity>

    @Query("""
        SELECT * FROM events
        ORDER BY date_jdn ASC,
                 CASE event_type WHEN 'ALL_DAY' THEN 0 ELSE 1 END,
                 start_minute ASC, created_at ASC, id ASC
    """)
    fun observeAll(): Flow<List<EventEntity>>

    @Query("""
        SELECT * FROM events
        WHERE (:query = '' OR
               replace(replace(replace(replace(title, 'ي', 'ی'), 'ى', 'ی'), 'ك', 'ک'), char(8204), ' ')
                   LIKE '%' || :query || '%' COLLATE NOCASE)
          AND (:categoryId IS NULL OR category_id = :categoryId)
          AND (:fromJdn IS NULL OR date_jdn >= :fromJdn)
          AND (:throughJdn IS NULL OR date_jdn <= :throughJdn)
        ORDER BY date_jdn ASC,
                 CASE event_type WHEN 'ALL_DAY' THEN 0 ELSE 1 END,
                 start_minute ASC, created_at ASC, id ASC
    """)
    fun observeFiltered(
        query: String,
        categoryId: String?,
        fromJdn: Int?,
        throughJdn: Int?,
    ): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): EventEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(event: EventEntity)

    @Update
    suspend fun update(event: EventEntity): Int

    @Query("DELETE FROM events WHERE id = :id")
    suspend fun deleteById(id: String): Int
}
