package com.ruzhan.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * One recurrence rule per master event. The master event remains the canonical
 * source for shared fields; occurrences are expanded only for a bounded date window.
 */
@Entity(
    tableName = "recurrence_series",
    foreignKeys = [
        ForeignKey(
            entity = EventEntity::class,
            parentColumns = ["id"],
            childColumns = ["event_id"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.NO_ACTION,
        ),
    ],
)
data class RecurrenceSeriesEntity(
    @PrimaryKey
    @ColumnInfo(name = "event_id")
    val eventId: String,
    @ColumnInfo(name = "frequency")
    val frequency: String,
    @ColumnInfo(name = "interval")
    val interval: Int,
    /** Saturday=bit 0 through Friday=bit 6. Zero for non-weekly rules. */
    @ColumnInfo(name = "weekdays_mask")
    val weekdaysMask: Int,
    @ColumnInfo(name = "end_date_jdn")
    val endDateJdn: Int?,
    @ColumnInfo(name = "occurrence_count")
    val occurrenceCount: Int?,
)

/**
 * Exceptions are anchored to the original occurrence JDN, even when an override
 * moves that occurrence to a different displayed date.
 */
@Entity(
    tableName = "recurrence_exceptions",
    primaryKeys = ["series_event_id", "original_occurrence_jdn"],
    foreignKeys = [
        ForeignKey(
            entity = RecurrenceSeriesEntity::class,
            parentColumns = ["event_id"],
            childColumns = ["series_event_id"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.NO_ACTION,
        ),
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.RESTRICT,
            onUpdate = ForeignKey.NO_ACTION,
        ),
    ],
    indices = [
        Index(value = ["category_id"], name = "index_recurrence_exceptions_category_id"),
    ],
)
data class RecurrenceExceptionEntity(
    @ColumnInfo(name = "series_event_id")
    val seriesEventId: String,
    @ColumnInfo(name = "original_occurrence_jdn")
    val originalOccurrenceJdn: Int,
    /** CANCELLED or OVERRIDE. */
    @ColumnInfo(name = "exception_type")
    val exceptionType: String,
    /** Override columns are null for CANCELLED and populated for OVERRIDE. */
    @ColumnInfo(name = "title")
    val title: String?,
    @ColumnInfo(name = "description")
    val description: String?,
    @ColumnInfo(name = "date_jdn")
    val dateJdn: Int?,
    @ColumnInfo(name = "event_type")
    val eventType: String?,
    @ColumnInfo(name = "start_minute")
    val startMinute: Int?,
    @ColumnInfo(name = "end_minute")
    val endMinute: Int?,
    @ColumnInfo(name = "category_id")
    val categoryId: String?,
    @ColumnInfo(name = "created_at")
    val createdAt: Long?,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long?,
)
