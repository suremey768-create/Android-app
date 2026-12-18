package com.ruzhan.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "event_reminders",
    foreignKeys = [
        ForeignKey(
            entity = EventReminderSettingsEntity::class,
            parentColumns = ["event_id"],
            childColumns = ["event_id"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.NO_ACTION,
        ),
    ],
    indices = [Index(value = ["event_id"], name = "index_event_reminders_event_id")],
)
data class EventReminderEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: String,
    @ColumnInfo(name = "event_id") val eventId: String,
    /** OFFSET_BEFORE for timed events; ALL_DAY_AT for all-day events. */
    @ColumnInfo(name = "trigger_kind") val triggerKind: String,
    @ColumnInfo(name = "offset_minutes") val offsetMinutes: Int?,
    /** Local minute-of-day in 0..1439, used only by ALL_DAY_AT. */
    @ColumnInfo(name = "minute_of_day") val minuteOfDay: Int?,
    @ColumnInfo(name = "sort_order") val sortOrder: Int,
)
