package com.ruzhan.app.events

import com.ruzhan.app.data.local.EventDao
import com.ruzhan.app.data.local.EventEntity
import com.ruzhan.app.data.local.RecurrenceDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.Locale
import java.util.UUID

/** Local-only data boundary; no network, analytics, or logging dependencies. */
class LocalEventRepository(
    private val dao: EventDao,
    private val clock: () -> Long = System::currentTimeMillis,
    private val idFactory: () -> String = { UUID.randomUUID().toString().lowercase(Locale.ROOT) },
    private val recurrenceDao: RecurrenceDao? = null,
) {
    fun observeForDate(dateJdn: Int): Flow<List<CalendarEvent>> =
        dao.observeForDate(dateJdn).map { rows -> rows.map { it.toDomain() } }

    /**
     * Reactive calendar projection that combines standalone events with bounded
     * virtual occurrences. Kept separate from legacy CRUD flows until the UI
     * supplies explicit occurrence-vs-series actions.
     */
    fun observeCalendarForDate(dateJdn: Int): Flow<List<CalendarEvent>> {
        val recurrence = recurrenceDao ?: return observeForDate(dateJdn)
        return combine(
            dao.observeAll(),
            recurrence.observeAllSeries(),
            recurrence.observeAllExceptions(),
        ) { eventRows, seriesRows, exceptionRows ->
            val eventsById = eventRows.associateBy { it.id }
            val seriesIds = seriesRows.mapTo(hashSetOf()) { it.eventId }
            val standalone = eventRows
                .filter { it.dateJdn == dateJdn && it.id !in seriesIds }
                .map { it.toDomain() }
            val recurring = seriesRows.flatMap { series ->
                val master = eventsById[series.eventId] ?: return@flatMap emptyList()
                val exceptions = exceptionRows.filter { it.seriesEventId == series.eventId }
                RecurrenceOccurrenceExpander.forDate(master, series, exceptions, dateJdn)
            }
            (standalone + recurring).sortedWith(
                compareBy<CalendarEvent> { if (it.type == EventType.ALL_DAY) 0 else 1 }
                    .thenBy { it.startMinute ?: -1 }
                    .thenBy { it.createdAt }
                    .thenBy { it.id },
            )
        }
    }

    suspend fun getForDate(dateJdn: Int): List<CalendarEvent> =
        dao.getForDate(dateJdn).map { it.toDomain() }

    fun observeAll(): Flow<List<CalendarEvent>> =
        dao.observeAll().map { rows -> rows.map { it.toDomain() } }

    fun observeFiltered(
        query: String,
        categoryId: String?,
        fromJdn: Int?,
        throughJdn: Int?,
    ): Flow<List<CalendarEvent>> =
        dao.observeFiltered(query.trim(), categoryId, fromJdn, throughJdn)
            .map { rows -> rows.map { it.toDomain() } }

    suspend fun create(draft: EventDraft): EventWriteResult {
        val normalized = when (val result = EventValidator.validate(draft)) {
            is EventValidationResult.Invalid -> return EventWriteResult.Rejected(result.error)
            is EventValidationResult.Valid -> result.normalized
        }
        val now = clock()
        val entity = normalized.toEntity(idFactory(), now, now)
        dao.insert(entity)
        return EventWriteResult.Saved(entity.toDomain())
    }

    suspend fun update(id: String, draft: EventDraft): EventWriteResult {
        val normalized = when (val result = EventValidator.validate(draft)) {
            is EventValidationResult.Invalid -> return EventWriteResult.Rejected(result.error)
            is EventValidationResult.Valid -> result.normalized
        }
        val previous = dao.findById(id) ?: return EventWriteResult.NotFound
        val updatedAt = if (previous.updatedAt == Long.MAX_VALUE) Long.MAX_VALUE
            else maxOf(clock(), previous.createdAt, previous.updatedAt + 1L)
        val updated = normalized.toEntity(previous.id, previous.createdAt, updatedAt)
        if (dao.update(updated) == 0) return EventWriteResult.NotFound
        return EventWriteResult.Saved(updated.toDomain())
    }

    suspend fun delete(id: String): Boolean = dao.deleteById(id) > 0

    private fun EventDraft.toEntity(id: String, createdAt: Long, updatedAt: Long) = EventEntity(
        id = id, title = title, description = description, dateJdn = dateJdn,
        eventType = type.name, startMinute = startMinute, endMinute = endMinute,
        createdAt = createdAt, updatedAt = updatedAt, categoryId = categoryId,
    )

    private fun EventEntity.toDomain() = CalendarEvent(
        id = id, title = title, description = description, dateJdn = dateJdn,
        type = EventType.valueOf(eventType), startMinute = startMinute, endMinute = endMinute,
        createdAt = createdAt, updatedAt = updatedAt, categoryId = categoryId,
    )
}
