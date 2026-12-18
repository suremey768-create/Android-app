package com.ruzhan.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [EventEntity::class, CategoryEntity::class],
    version = 2,
    exportSchema = true,
)
abstract class RuzhanDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS categories (
                        id TEXT NOT NULL,
                        name TEXT NOT NULL,
                        color_argb INTEGER NOT NULL,
                        is_built_in INTEGER NOT NULL,
                        sort_order INTEGER NOT NULL,
                        PRIMARY KEY(id)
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
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_events_category_id ON events(category_id)",
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_categories_sort_order ON categories(sort_order)",
                )
            }
        }

        fun seedBuiltInCategories(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                INSERT OR IGNORE INTO categories(id, name, color_argb, is_built_in, sort_order)
                VALUES
                    ('personal', 'شخصی', -16776961, 1, 10),
                    ('work', 'کاری', -14336, 1, 20),
                    ('family', 'خانوادگی', -16711936, 1, 30)
                """.trimIndent(),
            )
        }
    }
}
