package com.ruzhan.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RecurrenceDao {
    @Query("SELECT * FROM recurrence_series WHERE event_id = :eventId LIMIT 1")
    suspend fun findSeries(eventId: String): RecurrenceSeriesEntity?

    @Query("SELECT * FROM recurrence_series ORDER BY event_id ASC")
    suspend fun getAllSeries(): List<RecurrenceSeriesEntity>

    @Query("SELECT * FROM recurrence_series ORDER BY event_id ASC")
    fun observeAllSeries(): Flow<List<RecurrenceSeriesEntity>>

    @Query("SELECT * FROM recurrence_exceptions ORDER BY series_event_id, original_occurrence_jdn")
    fun observeAllExceptions(): Flow<List<RecurrenceExceptionEntity>>

    @Query(
        """
        SELECT * FROM recurrence_exceptions
        WHERE series_event_id = :eventId
        ORDER BY original_occurrence_jdn ASC
        """,
    )
    suspend fun getExceptions(eventId: String): List<RecurrenceExceptionEntity>

    @Query(
        """
        SELECT * FROM recurrence_exceptions
        WHERE series_event_id = :eventId
          AND original_occurrence_jdn = :originalOccurrenceJdn
        LIMIT 1
        """,
    )
    suspend fun findException(eventId: String, originalOccurrenceJdn: Int): RecurrenceExceptionEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSeries(series: RecurrenceSeriesEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putException(exception: RecurrenceExceptionEntity)

    @Query(
        """
        DELETE FROM recurrence_exceptions
        WHERE series_event_id = :eventId
          AND original_occurrence_jdn = :originalOccurrenceJdn
        """,
    )
    suspend fun deleteException(eventId: String, originalOccurrenceJdn: Int): Int

    @Query("DELETE FROM recurrence_exceptions WHERE series_event_id = :eventId")
    suspend fun clearExceptions(eventId: String): Int

    @Transaction
    suspend fun createSeries(master: EventEntity, rule: RecurrenceSeriesEntity) {
        require(master.id == rule.eventId) { "series key must match master event id" }
        insertMasterEvent(master)
        insertSeries(rule)
    }

    @Transaction
    suspend fun updateSeries(master: EventEntity, rule: RecurrenceSeriesEntity): Boolean {
        require(master.id == rule.eventId) { "series key must match master event id" }
        if (findSeries(master.id) == null) return false
        if (updateMasterEvent(master) == 0) return false
        check(updateSeriesRule(rule) == 1) { "recurrence rule disappeared during series update" }
        return true
    }

    @Transaction
    suspend fun deleteSeries(eventId: String): Boolean {
        if (findSeries(eventId) == null) return false
        return deleteMasterEvent(eventId) > 0
    }

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMasterEvent(event: EventEntity)

    @Update
    suspend fun updateMasterEvent(event: EventEntity): Int

    @Update
    suspend fun updateSeriesRule(rule: RecurrenceSeriesEntity): Int

    @Query("DELETE FROM events WHERE id = :eventId")
    suspend fun deleteMasterEvent(eventId: String): Int
}
