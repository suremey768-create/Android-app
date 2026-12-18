package com.ruzhan.app.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class RuzhanDatabaseMigrationTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun migrationFromVersionOnePreservesEventsAndSeedsCategories() = runBlocking {
        val name = "ruzhan-migration-${UUID.randomUUID()}.db"
        val file = context.getDatabasePath(name)
        file.parentFile?.mkdirs()
        context.deleteDatabase(name)

        val legacy = SQLiteDatabase.openOrCreateDatabase(file, null)
        try {
            legacy.execSQL(
                """
                CREATE TABLE events (
                    id TEXT NOT NULL,
                    title TEXT NOT NULL,
                    description TEXT,
                    date_jdn INTEGER NOT NULL,
                    event_type TEXT NOT NULL,
                    start_minute INTEGER,
                    end_minute INTEGER,
                    created_at INTEGER NOT NULL,
                    updated_at INTEGER NOT NULL,
                    PRIMARY KEY(id)
                )
                """.trimIndent(),
            )
            legacy.execSQL("CREATE INDEX index_events_date_jdn ON events(date_jdn)")
            legacy.execSQL(
                "INSERT INTO events VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                arrayOf<Any?>("legacy-1", "رویداد قدیمی", null, 2460000, "ALL_DAY", null, null, 10L, 10L),
            )
            legacy.version = 1
        } finally {
            legacy.close()
        }

        val migrated = Room.databaseBuilder(context, RuzhanDatabase::class.java, name)
            .addMigrations(RuzhanDatabase.MIGRATION_1_2, RuzhanDatabase.MIGRATION_2_3, RuzhanDatabase.MIGRATION_3_4, RuzhanDatabase.MIGRATION_4_5)
            .allowMainThreadQueries()
            .build()
        try {
            val preserved = migrated.eventDao().findById("legacy-1")
            assertEquals("رویداد قدیمی", preserved?.title)
            assertNull(preserved?.categoryId)

            val categories = migrated.categoryDao().getAll()
            assertEquals(listOf("personal", "work", "family"), categories.map { it.id })
            assertTrue(categories.all { it.isBuiltIn })
        } finally {
            migrated.close()
            context.deleteDatabase(name)
        }
    }

    @Test
    fun migrationFromVersionTwoPreservesCategorizedEventsAndCreatesEmptyRecurrenceTables() = runBlocking {
        val name = "ruzhan-v2-to-v3-${UUID.randomUUID()}.db"
        val file = context.getDatabasePath(name)
        file.parentFile?.mkdirs()
        context.deleteDatabase(name)

        val legacy = SQLiteDatabase.openOrCreateDatabase(file, null)
        try {
            legacy.execSQL(
                """
                CREATE TABLE categories (
                    id TEXT NOT NULL, name TEXT NOT NULL, color_argb INTEGER NOT NULL,
                    is_built_in INTEGER NOT NULL, sort_order INTEGER NOT NULL, PRIMARY KEY(id)
                )
                """.trimIndent(),
            )
            legacy.execSQL("CREATE INDEX index_categories_sort_order ON categories(sort_order)")
            legacy.execSQL(
                """
                CREATE TABLE events (
                    id TEXT NOT NULL, title TEXT NOT NULL, description TEXT, date_jdn INTEGER NOT NULL,
                    event_type TEXT NOT NULL, start_minute INTEGER, end_minute INTEGER,
                    created_at INTEGER NOT NULL, updated_at INTEGER NOT NULL, category_id TEXT,
                    PRIMARY KEY(id),
                    FOREIGN KEY(category_id) REFERENCES categories(id)
                        ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent(),
            )
            legacy.execSQL("CREATE INDEX index_events_date_jdn ON events(date_jdn)")
            legacy.execSQL("CREATE INDEX index_events_category_id ON events(category_id)")
            legacy.execSQL(
                "INSERT INTO categories VALUES (?, ?, ?, ?, ?)",
                arrayOf<Any?>("personal", "شخصی", -16776961, 1, 10),
            )
            legacy.execSQL(
                "INSERT INTO events VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                arrayOf<Any?>("v2-event", "رویداد دسته‌بندی‌شده", null, 2460001, "ALL_DAY", null, null, 11L, 12L, "personal"),
            )
            legacy.version = 2
        } finally {
            legacy.close()
        }

        val migrated = Room.databaseBuilder(context, RuzhanDatabase::class.java, name)
            .addMigrations(RuzhanDatabase.MIGRATION_1_2, RuzhanDatabase.MIGRATION_2_3, RuzhanDatabase.MIGRATION_3_4, RuzhanDatabase.MIGRATION_4_5)
            .allowMainThreadQueries()
            .build()
        try {
            val preserved = migrated.eventDao().findById("v2-event")
            assertEquals("رویداد دسته‌بندی‌شده", preserved?.title)
            assertEquals("personal", preserved?.categoryId)
            assertTrue(migrated.recurrenceDao().getAllSeries().isEmpty())
            assertTrue(migrated.recurrenceDao().getExceptions("v2-event").isEmpty())
            val reminderPreferences = migrated.reminderDao().getPreferences()
            assertEquals(10, reminderPreferences?.timedOffsetMinutes)
            assertEquals(540, reminderPreferences?.allDayMinuteOfDay)
            assertEquals(true, reminderPreferences?.enabled)
        } finally {
            migrated.close()
            context.deleteDatabase(name)
        }
    }

    @Test
    fun holidaysAreVisibleOnlyAfterContentAndRightsReview() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(context, RuzhanDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = database.holidayDao()
            val dataset = HolidayDatasetEntity(
                datasetId = "official-1405",
                jalaliYear = 1405,
                sourceName = "مرکز تقویم مؤسسه ژئوفیزیک دانشگاه تهران",
                sourceDocumentUrl = "https://calendar.ut.ac.ir/documents/2139738/7092644/Calendar-1405.pdf",
                retrievedAtEpochMillis = 1L,
                sourceSha256 = "a".repeat(64),
                verificationStatus = "CONTENT_REVIEWED",
                rightsReviewStatus = "PENDING",
            )
            val holiday = HolidayEntity(
                id = "holiday-1405-01-01",
                datasetId = dataset.datasetId,
                dateJdn = 2461126,
                title = "مناسبت آزمایشی",
                kind = "NATIONAL",
                isPublicHoliday = true,
                sourcePage = 3,
            )
            dao.replaceDataset(dataset, listOf(holiday))
            assertTrue(dao.observeApprovedForDate(holiday.dateJdn).first().isEmpty())

            dao.replaceDataset(dataset.copy(rightsReviewStatus = "CLEARED"), listOf(holiday))
            assertEquals(listOf(holiday), dao.observeApprovedForDate(holiday.dateJdn).first())
        } finally {
            database.close()
        }
    }

    @Test
    fun holidayDatasetRequiresApprovedSourceAndVerifiableProvenance() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(context, RuzhanDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = database.holidayDao()
            val valid = HolidayDatasetEntity(
                datasetId = "validated-1405",
                jalaliYear = 1405,
                sourceName = "مرکز تقویم مؤسسه ژئوفیزیک دانشگاه تهران",
                sourceDocumentUrl = "https://calendar.ut.ac.ir/documents/2139738/7092644/Calendar-1405.pdf",
                retrievedAtEpochMillis = 1L,
                sourceSha256 = "b".repeat(64),
                verificationStatus = "CONTENT_REVIEWED",
                rightsReviewStatus = "PENDING",
            )

            val invalidDatasets = listOf(
                valid.copy(sourceDocumentUrl = "https://calendar.ut.ac.ir.attacker.example/calendar.pdf"),
                valid.copy(sourceDocumentUrl = "https://user@calendar.ut.ac.ir/calendar.pdf"),
                valid.copy(sourceDocumentUrl = "https:/calendar.ut.ac.ir/calendar.pdf"),
                valid.copy(sourceDocumentUrl = "//calendar.ut.ac.ir/calendar.pdf"),
                valid.copy(sourceSha256 = "not-a-sha256"),
                valid.copy(sourceSha256 = null),
                valid.copy(retrievedAtEpochMillis = 0L),
            )
            invalidDatasets.forEachIndexed { index, dataset ->
                var rejected = false
                try {
                    dao.replaceDataset(dataset.copy(datasetId = "invalid-$index"), emptyList())
                } catch (_: IllegalArgumentException) {
                    rejected = true
                }
                assertTrue("Invalid dataset $index should be rejected", rejected)
            }

            dao.replaceDataset(valid, emptyList())
            assertEquals(valid, dao.getDataset(valid.datasetId))
        } finally {
            database.close()
        }
    }

    @Test
    fun replacingHolidayDatasetRollsBackCompletelyOnInsertConflict() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(context, RuzhanDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = database.holidayDao()
            val originalDataset = HolidayDatasetEntity(
                datasetId = "original-1405",
                jalaliYear = 1405,
                sourceName = "مرکز تقویم مؤسسه ژئوفیزیک دانشگاه تهران",
                sourceDocumentUrl = "https://calendar.ut.ac.ir/documents/2139738/7092644/Calendar-1405.pdf",
                retrievedAtEpochMillis = 1L,
                sourceSha256 = "c".repeat(64),
                verificationStatus = "CONTENT_REVIEWED",
                rightsReviewStatus = "CLEARED",
            )
            val originalHoliday = HolidayEntity(
                id = "globally-unique-holiday-id",
                datasetId = originalDataset.datasetId,
                dateJdn = 2461126,
                title = "مناسبت اصلی",
                kind = "NATIONAL",
                isPublicHoliday = true,
                sourcePage = 3,
            )
            dao.replaceDataset(originalDataset, listOf(originalHoliday))

            val replacement = originalDataset.copy(datasetId = "replacement-1405")
            val conflictingHoliday = originalHoliday.copy(
                datasetId = replacement.datasetId,
                title = "مناسبت جایگزین",
            )
            var rejected = false
            try {
                dao.replaceDataset(replacement, listOf(conflictingHoliday))
            } catch (_: Exception) {
                rejected = true
            }

            assertTrue("Primary-key conflict must reject the replacement", rejected)
            assertEquals(originalDataset, dao.getDataset(originalDataset.datasetId))
            assertNull(dao.getDataset(replacement.datasetId))
            assertEquals(listOf(originalHoliday), dao.observeApprovedForDate(originalHoliday.dateJdn).first())
        } finally {
            database.close()
        }
    }

    @Test
    fun recurrenceExceptionsSurviveSeriesUpdateAndCascadeOnSeriesDeletion() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(context, RuzhanDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            database.categoryDao().insert(
                CategoryEntity("personal", "شخصی", -16776961, true, 10),
            )
            val master = EventEntity(
                id = "series-1", title = "جلسه هفتگی", description = null, dateJdn = 100,
                eventType = "TIMED", startMinute = 600, endMinute = 660,
                createdAt = 1, updatedAt = 1, categoryId = "personal",
            )
            val rule = RecurrenceSeriesEntity(
                eventId = master.id, frequency = "WEEKLY", interval = 1,
                weekdaysMask = (1 shl 0) or (1 shl 2), endDateJdn = null, occurrenceCount = null,
            )
            val dao = database.recurrenceDao()
            dao.createSeries(master, rule)
            dao.putException(
                RecurrenceExceptionEntity(
                    seriesEventId = master.id, originalOccurrenceJdn = 102,
                    exceptionType = "CANCELLED", title = null, description = null,
                    dateJdn = null, eventType = null, startMinute = null, endMinute = null,
                    categoryId = null, createdAt = null, updatedAt = null,
                ),
            )
            dao.putException(
                RecurrenceExceptionEntity(
                    seriesEventId = master.id, originalOccurrenceJdn = 104,
                    exceptionType = "OVERRIDE", title = "جلسه جابه‌جا شده",
                    description = "تغییر یک نوبت", dateJdn = 105, eventType = "TIMED",
                    startMinute = 720, endMinute = 780, categoryId = "personal",
                    createdAt = 1, updatedAt = 2,
                ),
            )

            val changedMaster = master.copy(title = "جلسه هفتگی جدید", updatedAt = 3)
            val changedRule = rule.copy(interval = 2)
            assertTrue(dao.updateSeries(changedMaster, changedRule))
            assertEquals("جلسه هفتگی جدید", database.eventDao().findById(master.id)?.title)
            assertEquals(2, dao.findSeries(master.id)?.interval)
            assertEquals(listOf(102, 104), dao.getExceptions(master.id).map { it.originalOccurrenceJdn })

            assertTrue(dao.deleteSeries(master.id))
            assertNull(database.eventDao().findById(master.id))
            assertTrue(dao.getExceptions(master.id).isEmpty())
            assertNull(dao.findSeries(master.id))
        } finally {
            database.close()
        }
    }

    @Test
    fun categoryDeletionReassignsEventsAndBuiltInsCannotBeDeleted() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(context, RuzhanDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val categories = database.categoryDao()
            categories.insert(CategoryEntity("personal", "شخصی", 0xFF0000FF.toInt(), true, 10))
            categories.insert(CategoryEntity("work", "کاری", 0xFFFF8C00.toInt(), true, 20))
            categories.insert(CategoryEntity("family", "خانوادگی", 0xFF008000.toInt(), true, 30))
            val custom = CategoryEntity("custom", "موقت", 0xFF123456.toInt(), false, 40)
            categories.insert(custom)
            database.eventDao().insert(
                EventEntity(
                    id = "categorized", title = "جلسه", description = null, dateJdn = 100,
                    eventType = "ALL_DAY", startMinute = null, endMinute = null,
                    createdAt = 1, updatedAt = 1, categoryId = custom.id,
                ),
            )
            val recurringMaster = EventEntity(
                id = "custom-series", title = "جلسه تکراری", description = null, dateJdn = 101,
                eventType = "ALL_DAY", startMinute = null, endMinute = null,
                createdAt = 2, updatedAt = 2, categoryId = custom.id,
            )
            database.recurrenceDao().createSeries(
                recurringMaster,
                RecurrenceSeriesEntity(
                    eventId = recurringMaster.id, frequency = "DAILY", interval = 1,
                    weekdaysMask = 0, endDateJdn = null, occurrenceCount = null,
                ),
            )
            database.recurrenceDao().putException(
                RecurrenceExceptionEntity(
                    seriesEventId = recurringMaster.id, originalOccurrenceJdn = 102,
                    exceptionType = "OVERRIDE", title = "جلسه جابه‌جا شده",
                    description = null, dateJdn = 103, eventType = "ALL_DAY",
                    startMinute = null, endMinute = null, categoryId = custom.id,
                    createdAt = 2, updatedAt = 3,
                ),
            )

            assertTrue(categories.reassignEventsAndDelete(custom.id, "work"))
            assertEquals("work", database.eventDao().findById("categorized")?.categoryId)
            assertEquals("work", database.eventDao().findById("custom-series")?.categoryId)
            assertEquals(
                "work",
                database.recurrenceDao().getExceptions("custom-series").single().categoryId,
            )
            assertEquals(0, categories.deleteCustomById("personal"))
        } finally {
            database.close()
        }
    }

    @Test
    fun eventReminderSettingsAndMultipleRemindersPersistAndCascade() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(context, RuzhanDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val event = EventEntity(
                id = "reminder-event", title = "یادآور", description = null, dateJdn = 2460000,
                eventType = "TIMED", startMinute = 600, endMinute = null,
                createdAt = 1, updatedAt = 1, categoryId = null,
            )
            database.eventDao().insert(event)
            val dao = database.reminderDao()
            dao.replaceEventReminders(
                EventReminderSettingsEntity(event.id, "CUSTOM"),
                listOf(
                    EventReminderEntity("r-1", event.id, "OFFSET_BEFORE", 10, null, 0),
                    EventReminderEntity("r-2", event.id, "OFFSET_BEFORE", 60, null, 1),
                ),
            )
            assertEquals("CUSTOM", dao.getSettings(event.id)?.mode)
            assertEquals(listOf(10, 60), dao.getReminders(event.id).map { it.offsetMinutes })
            dao.replaceEventReminders(EventReminderSettingsEntity(event.id, "DISABLED"), emptyList())
            assertEquals("DISABLED", dao.getSettings(event.id)?.mode)
            assertTrue(dao.getReminders(event.id).isEmpty())
            dao.replaceEventReminders(EventReminderSettingsEntity(event.id, "INHERIT"), emptyList())
            assertEquals("INHERIT", dao.getSettings(event.id)?.mode)
            database.eventDao().deleteById(event.id)
            assertNull(dao.getSettings(event.id))
            assertTrue(dao.getReminders(event.id).isEmpty())
        } finally {
            database.close()
        }
    }

    @Test
    fun reminderPreferencesDefaultsAreTenMinutesAndNineAm() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(context, RuzhanDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = database.reminderDao()
            dao.putPreferences(ReminderPreferencesEntity())
            assertEquals(10, dao.getPreferences()?.timedOffsetMinutes)
            assertEquals(540, dao.getPreferences()?.allDayMinuteOfDay)
            assertEquals(true, dao.getPreferences()?.enabled)
        } finally {
            database.close()
        }
    }

}
