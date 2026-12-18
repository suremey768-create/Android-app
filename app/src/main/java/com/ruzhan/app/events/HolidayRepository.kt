package com.ruzhan.app.events

import com.ruzhan.app.data.local.HolidayDao
import com.ruzhan.app.data.local.HolidayEntity
import kotlinx.coroutines.flow.Flow

/** Exposes only entries whose content and redistribution rights have both been reviewed. */
class HolidayRepository(private val dao: HolidayDao) {
    fun observeForDate(dateJdn: Int): Flow<List<HolidayEntity>> =
        dao.observeApprovedForDate(dateJdn)
}
