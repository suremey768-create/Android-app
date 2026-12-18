package com.ruzhan.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Provenance and review record for one annual local holiday dataset. */
@Entity(tableName = "holiday_datasets")
data class HolidayDatasetEntity(
    @PrimaryKey @ColumnInfo(name = "dataset_id") val datasetId: String,
    @ColumnInfo(name = "jalali_year") val jalaliYear: Int,
    @ColumnInfo(name = "source_name") val sourceName: String,
    @ColumnInfo(name = "source_document_url") val sourceDocumentUrl: String,
    @ColumnInfo(name = "retrieved_at_epoch_millis") val retrievedAtEpochMillis: Long,
    @ColumnInfo(name = "source_sha256") val sourceSha256: String?,
    @ColumnInfo(name = "verification_status") val verificationStatus: String,
    @ColumnInfo(name = "rights_review_status") val rightsReviewStatus: String,
)
