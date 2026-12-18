package com.ruzhan.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        EventEntity::class,
        CategoryEntity::class,
        RecurrenceSeriesEntity::class,
        RecurrenceExceptionEntity::class,
        EventReminderSettingsEntity::class,
        EventReminderEntity::class,
        ReminderPreferencesEntity::class,
        HolidayDatasetEntity::class,
        HolidayEntity::class,
    ],
    version = 5,
    exportSchema = true,
)
abstract class RuzhanDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao
    abstract fun categoryDao(): CategoryDao
    abstract fun recurrenceDao(): RecurrenceDao
    abstract fun reminderDao(): ReminderDao
    abstract fun holidayDao(): HolidayDao

    companion object {
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS categories (
                        id TEXT NOT NULL, name TEXT NOT NULL, color_argb INTEGER NOT NULL,
                        is_built_in INTEGER NOT NULL, sort_order INTEGER NOT NULL, PRIMARY KEY(id)
                    )
                    """.trimIndent(),
                )
                seedBuiltInCategories(db)
                db.execSQL(
                    """
                    ALTER TABLE events ADD COLUMN category_id TEXT
                    REFERENCES categories(id) ON UPDATE NO ACTION ON DELETE RESTRICT
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_events_category_id ON events(category_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_categories_sort_order ON categories(sort_order)")
            }
        }

        val MIGRATION_2_3: Migration = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS recurrence_series (
                        event_id TEXT NOT NULL, frequency TEXT NOT NULL, `interval` INTEGER NOT NULL,
                        weekdays_mask INTEGER NOT NULL, end_date_jdn INTEGER, occurrence_count INTEGER,
                        PRIMARY KEY(event_id),
                        FOREIGN KEY(event_id) REFERENCES events(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS recurrence_exceptions (
                        series_event_id TEXT NOT NULL, original_occurrence_jdn INTEGER NOT NULL,
                        exception_type TEXT NOT NULL, title TEXT, description TEXT, date_jdn INTEGER,
                        event_type TEXT, start_minute INTEGER, end_minute INTEGER, category_id TEXT,
                        created_at INTEGER, updated_at INTEGER,
                        PRIMARY KEY(series_event_id, original_occurrence_jdn),
                        FOREIGN KEY(series_event_id) REFERENCES recurrence_series(event_id)
                            ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(category_id) REFERENCES categories(id)
                            ON UPDATE NO ACTION ON DELETE RESTRICT
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_recurrence_exceptions_category_id ON recurrence_exceptions(category_id)")
            }
        }

        val MIGRATION_3_4: Migration = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS event_reminder_settings (
                        event_id TEXT NOT NULL, mode TEXT NOT NULL, PRIMARY KEY(event_id),
                        FOREIGN KEY(event_id) REFERENCES events(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS event_reminders (
                        id TEXT NOT NULL, event_id TEXT NOT NULL, trigger_kind TEXT NOT NULL,
                        offset_minutes INTEGER, minute_of_day INTEGER, sort_order INTEGER NOT NULL,
                        PRIMARY KEY(id),
                        FOREIGN KEY(event_id) REFERENCES event_reminder_settings(event_id)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_event_reminders_event_id ON event_reminders(event_id)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS reminder_preferences (
                        id INTEGER NOT NULL, timed_offset_minutes INTEGER NOT NULL,
                        all_day_minute_of_day INTEGER NOT NULL, enabled INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    "INSERT OR IGNORE INTO reminder_preferences(id, timed_offset_minutes, all_day_minute_of_day, enabled) VALUES (1, 10, 540, 1)",
                )
            }
        }


        val MIGRATION_4_5: Migration = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS holiday_datasets (
                        dataset_id TEXT NOT NULL, jalali_year INTEGER NOT NULL,
                        source_name TEXT NOT NULL, source_document_url TEXT NOT NULL,
                        retrieved_at_epoch_millis INTEGER NOT NULL, source_sha256 TEXT,
                        verification_status TEXT NOT NULL, rights_review_status TEXT NOT NULL,
                        PRIMARY KEY(dataset_id)
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS holidays (
                        id TEXT NOT NULL, dataset_id TEXT NOT NULL, date_jdn INTEGER NOT NULL,
                        title TEXT NOT NULL, kind TEXT NOT NULL, is_public_holiday INTEGER NOT NULL,
                        source_page INTEGER, PRIMARY KEY(id),
                        FOREIGN KEY(dataset_id) REFERENCES holiday_datasets(dataset_id)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_holidays_date_jdn ON holidays(date_jdn)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_holidays_dataset_id ON holidays(dataset_id)")
            }
        }

        fun seedBuiltInCategories(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                INSERT OR IGNORE INTO categories(id, name, color_argb, is_built_in, sort_order)
                VALUES ('personal', 'شخصی', -16776961, 1, 10),
                       ('work', 'کاری', -14336, 1, 20),
                       ('family', 'خانوادگی', -16711936, 1, 30)
                """.trimIndent(),
            )
        }
    }
}
