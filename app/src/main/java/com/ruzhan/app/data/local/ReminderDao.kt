package com.ruzhan.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface ReminderDao {
    @Query("SELECT * FROM event_reminder_settings WHERE event_id = :eventId LIMIT 1")
    suspend fun getSettings(eventId: String): EventReminderSettingsEntity?

    @Query("SELECT * FROM event_reminders WHERE event_id = :eventId ORDER BY sort_order, id")
    suspend fun getReminders(eventId: String): List<EventReminderEntity>

    @Query("SELECT * FROM reminder_preferences WHERE id = 1 LIMIT 1")
    suspend fun getPreferences(): ReminderPreferencesEntity?

    @Query("SELECT * FROM event_reminder_settings ORDER BY event_id")
    suspend fun getAllSettings(): List<EventReminderSettingsEntity>

    @Query("SELECT * FROM event_reminders ORDER BY event_id, sort_order, id")
    suspend fun getAllReminders(): List<EventReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putPreferences(preferences: ReminderPreferencesEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putSettings(settings: EventReminderSettingsEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReminders(reminders: List<EventReminderEntity>)

    @Query("DELETE FROM event_reminders WHERE event_id = :eventId")
    suspend fun deleteReminders(eventId: String): Int

    @Query("DELETE FROM event_reminder_settings WHERE event_id = :eventId")
    suspend fun deleteSettings(eventId: String): Int

    @Transaction
    suspend fun replaceEventReminders(
        settings: EventReminderSettingsEntity,
        reminders: List<EventReminderEntity>,
    ) {
        require(settings.mode in setOf("INHERIT", "CUSTOM", "DISABLED"))
        require(reminders.all { it.eventId == settings.eventId })
        require(
            when (settings.mode) {
                "CUSTOM" -> reminders.isNotEmpty()
                else -> reminders.isEmpty()
            },
        ) { "Only CUSTOM reminder settings may contain reminder rows." }
        require(reminders.map { it.id }.distinct().size == reminders.size)
        require(reminders.all { reminder ->
            when (reminder.triggerKind) {
                "OFFSET_BEFORE" -> reminder.offsetMinutes != null &&
                    reminder.offsetMinutes in 1..525600 && reminder.minuteOfDay == null
                "ALL_DAY_AT" -> reminder.minuteOfDay != null &&
                    reminder.minuteOfDay in 0..1439 && reminder.offsetMinutes == null
                else -> false
            }
        })
        deleteReminders(settings.eventId)
        putSettings(settings)
        if (reminders.isNotEmpty()) insertReminders(reminders)
    }
}
