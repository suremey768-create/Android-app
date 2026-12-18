package com.ruzhan.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminder_preferences")
data class ReminderPreferencesEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    @ColumnInfo(name = "timed_offset_minutes") val timedOffsetMinutes: Int = DEFAULT_TIMED_OFFSET_MINUTES,
    @ColumnInfo(name = "all_day_minute_of_day") val allDayMinuteOfDay: Int = DEFAULT_ALL_DAY_MINUTE_OF_DAY,
    val enabled: Boolean = true,
) {
    companion object {
        const val SINGLETON_ID = 1
        const val DEFAULT_TIMED_OFFSET_MINUTES = 10
        const val DEFAULT_ALL_DAY_MINUTE_OF_DAY = 540
    }
}
