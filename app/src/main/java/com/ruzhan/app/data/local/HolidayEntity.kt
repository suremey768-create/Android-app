package com.ruzhan.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "holidays",
    foreignKeys = [
        ForeignKey(
            entity = HolidayDatasetEntity::class,
            parentColumns = ["dataset_id"],
            childColumns = ["dataset_id"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.NO_ACTION,
        ),
    ],
    indices = [
        Index(value = ["date_jdn"], name = "index_holidays_date_jdn"),
        Index(value = ["dataset_id"], name = "index_holidays_dataset_id"),
    ],
)
data class HolidayEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: String,
    @ColumnInfo(name = "dataset_id") val datasetId: String,
    @ColumnInfo(name = "date_jdn") val dateJdn: Int,
    @ColumnInfo(name = "title") val title: String,
    /** NATIONAL, RELIGIOUS, INTERNATIONAL, or OTHER. */
    @ColumnInfo(name = "kind") val kind: String,
    @ColumnInfo(name = "is_public_holiday") val isPublicHoliday: Boolean,
    @ColumnInfo(name = "source_page") val sourcePage: Int?,
)
