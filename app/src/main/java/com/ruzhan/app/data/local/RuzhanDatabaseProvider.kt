package com.ruzhan.app.data.local

import android.content.Context
import androidx.room.Room

/** Thread-safe, lazy process singleton; retains only the application context. */
object RuzhanDatabaseProvider {
    @Volatile private var instance: RuzhanDatabase? = null

    fun get(context: Context): RuzhanDatabase = instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
            context.applicationContext,
            RuzhanDatabase::class.java,
            DATABASE_NAME,
        )
            .addMigrations(
                RuzhanDatabase.MIGRATION_1_2,
                RuzhanDatabase.MIGRATION_2_3,
                RuzhanDatabase.MIGRATION_3_4,
                RuzhanDatabase.MIGRATION_4_5,
            )
            .addCallback(
                object : androidx.room.RoomDatabase.Callback() {
                    override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                        RuzhanDatabase.seedBuiltInCategories(db)
                        RuzhanDatabase.MIGRATION_3_4.migrate(db)
                    }
                },
            )
            .build()
            .also { instance = it }
    }

    private const val DATABASE_NAME = "ruzhan_events.db"
}
