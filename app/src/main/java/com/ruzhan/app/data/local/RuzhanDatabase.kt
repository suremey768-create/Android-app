package com.ruzhan.app.data.local
import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [EventEntity::class], version = 1, exportSchema = true)
abstract class RuzhanDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao
}
