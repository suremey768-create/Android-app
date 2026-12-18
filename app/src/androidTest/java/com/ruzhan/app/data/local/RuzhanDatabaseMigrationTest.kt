package com.ruzhan.app.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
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
                arrayOf("legacy-1", "رویداد قدیمی", null, 2460000, "ALL_DAY", null, null, 10L, 10L),
            )
            legacy.version = 1
        } finally {
            legacy.close()
        }

        val migrated = Room.databaseBuilder(context, RuzhanDatabase::class.java, name)
            .addMigrations(RuzhanDatabase.MIGRATION_1_2)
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

            assertTrue(categories.reassignEventsAndDelete(custom.id, "work"))
            assertEquals("work", database.eventDao().findById("categorized")?.categoryId)
            assertEquals(0, categories.deleteCustomById("personal"))
        } finally {
            database.close()
        }
    }
}
