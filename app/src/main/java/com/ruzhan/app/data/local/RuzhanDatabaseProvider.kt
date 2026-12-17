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
        ).build().also { instance = it }
    }

    private const val DATABASE_NAME = "ruzhan_events.db"
}
