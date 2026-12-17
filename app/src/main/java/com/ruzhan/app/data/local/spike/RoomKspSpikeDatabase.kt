package com.ruzhan.app.data.local.spike

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase

/**
 * Compile-time-only probe for Room/KSP compatibility.
 * This database is intentionally not instantiated or connected to the app UI.
 */
@Entity(tableName = "room_ksp_spike")
data class RoomKspSpikeEntity(
    @PrimaryKey val id: Long,
    val label: String
)

@Dao
interface RoomKspSpikeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: RoomKspSpikeEntity)

    @Query("SELECT * FROM room_ksp_spike WHERE id = :id LIMIT 1")
    fun findById(id: Long): RoomKspSpikeEntity?
}

@Database(
    entities = [RoomKspSpikeEntity::class],
    version = 1,
    exportSchema = true
)
abstract class RoomKspSpikeDatabase : RoomDatabase() {
    abstract fun spikeDao(): RoomKspSpikeDao
}

/**
 * Forces Kotlin compilation to resolve Room's generated implementation.
 * A successful compile therefore proves that KSP ran and emitted the adapter.
 */
internal fun roomKspGeneratedImplementationName(): String =
    RoomKspSpikeDatabase_Impl::class.java.simpleName
