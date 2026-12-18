package com.ruzhan.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "event_reminder_settings",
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
data class EventReminderSettingsEntity(
    @PrimaryKey @ColumnInfo(name = "event_id") val eventId: String,
    /** INHERIT, CUSTOM, or DISABLED. */
    @ColumnInfo(name = "mode") val mode: String,
)
