package com.ruzhan.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface HolidayDao {
    @Query("SELECT * FROM holidays WHERE date_jdn BETWEEN :fromJdn AND :throughJdn ORDER BY date_jdn, title")
    suspend fun getBetween(fromJdn: Int, throughJdn: Int): List<HolidayEntity>

    @Query("SELECT * FROM holidays WHERE date_jdn = :dateJdn ORDER BY title")
    suspend fun getForDate(dateJdn: Int): List<HolidayEntity>

    @Query("""
        SELECT h.* FROM holidays AS h
        INNER JOIN holiday_datasets AS d ON d.dataset_id = h.dataset_id
        WHERE h.date_jdn = :dateJdn
          AND d.verification_status = 'CONTENT_REVIEWED'
          AND d.rights_review_status = 'CLEARED'
        ORDER BY h.is_public_holiday DESC, h.title
    """)
    fun observeApprovedForDate(dateJdn: Int): Flow<List<HolidayEntity>>

    @Query("SELECT * FROM holiday_datasets ORDER BY jalali_year DESC")
    suspend fun getDatasets(): List<HolidayDatasetEntity>

    @Query("SELECT * FROM holiday_datasets WHERE dataset_id = :datasetId LIMIT 1")
    suspend fun getDataset(datasetId: String): HolidayDatasetEntity?

    @Transaction
    suspend fun replaceDataset(dataset: HolidayDatasetEntity, holidays: List<HolidayEntity>) {
        require(dataset.datasetId.isNotBlank())
        require(dataset.jalaliYear in 1..9999)
        require(dataset.sourceName.isNotBlank() && dataset.sourceDocumentUrl.startsWith("https://"))
        require(dataset.verificationStatus in setOf("UNVERIFIED", "SOURCE_VERIFIED", "CONTENT_REVIEWED"))
        require(dataset.rightsReviewStatus in setOf("UNKNOWN", "PENDING", "CLEARED", "RESTRICTED"))
        require(holidays.all { it.datasetId == dataset.datasetId })
        require(holidays.all {
            it.id.isNotBlank() && it.title.isNotBlank() &&
                it.kind in setOf("NATIONAL", "RELIGIOUS", "INTERNATIONAL", "OTHER")
        })
        require(holidays.map { it.id }.distinct().size == holidays.size)
        require(holidays.map { it.dateJdn to it.title }.distinct().size == holidays.size)
        require(holidays.all { it.sourcePage == null || it.sourcePage > 0 })
        deleteDataset(dataset.datasetId)
        insertDataset(dataset)
        if (holidays.isNotEmpty()) insertHolidays(holidays)
    }

    @Query("DELETE FROM holiday_datasets WHERE dataset_id = :datasetId")
    suspend fun deleteDataset(datasetId: String): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertDataset(dataset: HolidayDatasetEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertHolidays(holidays: List<HolidayEntity>)
}
