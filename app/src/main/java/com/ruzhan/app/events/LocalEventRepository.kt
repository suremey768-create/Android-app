package com.ruzhan.app.events

import com.ruzhan.app.data.local.EventDao
import com.ruzhan.app.data.local.EventEntity
import com.ruzhan.app.data.local.RecurrenceDao
import com.ruzhan.app.data.local.RecurrenceExceptionEntity
import kotlinx.coroutines.CancellationException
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

    /**
     * Management view returns canonical master rows for recurring series.
     * Individual virtual occurrences are managed from their calendar dates.
     */
    fun observeFiltered(
        query: String,
        categoryId: String?,
        fromJdn: Int?,
        throughJdn: Int?,
    ): Flow<List<CalendarEvent>> {
        val filtered = dao.observeFiltered(normalizePersianSearchText(query), categoryId, fromJdn, throughJdn)
        val recurrence = recurrenceDao ?: return filtered.map { rows -> rows.map { it.toDomain() } }
        return combine(filtered, recurrence.observeAllSeries()) { rows, seriesRows ->
            val seriesIds = seriesRows.mapTo(hashSetOf()) { it.eventId }
            rows.map { row ->
                val event = row.toDomain()
                if (row.id in seriesIds) event.copy(recurrenceSeriesId = row.id) else event
            }
        }
    }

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

    /** Creates the master event and its rule atomically. */
    suspend fun createRecurring(draft: EventDraft, rule: RecurrenceRule): RecurrenceWriteResult {
        val recurrence = recurrenceDao ?: return RecurrenceWriteResult.Failed(RecurrenceWriteError.STORAGE_UNAVAILABLE)
        val normalized = when (val result = EventValidator.validate(draft)) {
            is EventValidationResult.Invalid -> return RecurrenceWriteResult.Rejected(result.error)
            is EventValidationResult.Valid -> result.normalized
        }
        val id = idFactory()
        val now = clock()
        val master = normalized.toEntity(id, now, now)
        val ruleEntity = try {
            rule.toEntity(id)
        } catch (_: IllegalArgumentException) {
            return RecurrenceWriteResult.Failed(RecurrenceWriteError.INVALID_RULE)
        }
        return withStorageFailureFallback(
            onFailure = { RecurrenceWriteResult.Failed(RecurrenceWriteError.STORAGE_UNAVAILABLE) },
        ) {
            recurrence.createSeries(master, ruleEntity)
            RecurrenceWriteResult.Saved(master.toDomain())
        }
    }

    /** Updates shared fields/rule for the entire series; occurrence exceptions remain intact. */
    suspend fun updateRecurringSeries(
        seriesId: String,
        draft: EventDraft,
        rule: RecurrenceRule,
    ): RecurrenceWriteResult {
        val recurrence = recurrenceDao ?: return RecurrenceWriteResult.Failed(RecurrenceWriteError.STORAGE_UNAVAILABLE)
        val previous = dao.findById(seriesId) ?: return RecurrenceWriteResult.NotFound
        if (recurrence.findSeries(seriesId) == null) return RecurrenceWriteResult.NotFound
        val normalized = when (val result = EventValidator.validate(draft)) {
            is EventValidationResult.Invalid -> return RecurrenceWriteResult.Rejected(result.error)
            is EventValidationResult.Valid -> result.normalized
        }
        val updatedAt = if (previous.updatedAt == Long.MAX_VALUE) Long.MAX_VALUE
            else maxOf(clock(), previous.createdAt, previous.updatedAt + 1L)
        val master = normalized.toEntity(previous.id, previous.createdAt, updatedAt)
        val ruleEntity = try {
            rule.toEntity(seriesId)
        } catch (_: IllegalArgumentException) {
            return RecurrenceWriteResult.Failed(RecurrenceWriteError.INVALID_RULE)
        }
        return withStorageFailureFallback(
            onFailure = { RecurrenceWriteResult.Failed(RecurrenceWriteError.STORAGE_UNAVAILABLE) },
        ) {
            if (recurrence.updateSeries(master, ruleEntity)) {
                RecurrenceWriteResult.Saved(master.toDomain())
            } else RecurrenceWriteResult.NotFound
        }
    }

    /** Returns the canonical master row for editing an entire series. */
    suspend fun getRecurringMaster(seriesId: String): CalendarEvent? {
        val recurrence = recurrenceDao ?: return null
        if (recurrence.findSeries(seriesId) == null) return null
        return dao.findById(seriesId)?.toDomain()
    }

    /** Updates shared fields across every occurrence while retaining the rule and exceptions. */
    suspend fun updateRecurringMaster(seriesId: String, draft: EventDraft): EventWriteResult {
        val recurrence = recurrenceDao ?: return EventWriteResult.Failed
        val series = recurrence.findSeries(seriesId) ?: return EventWriteResult.NotFound
        val rule = try { series.toDomainRule() } catch (_: IllegalArgumentException) { return EventWriteResult.Failed }
        return when (val result = updateRecurringSeries(seriesId, draft, rule)) {
            is RecurrenceWriteResult.Saved -> EventWriteResult.Saved(result.event)
            is RecurrenceWriteResult.Rejected -> EventWriteResult.Rejected(result.error)
            RecurrenceWriteResult.NotFound -> EventWriteResult.NotFound
            is RecurrenceWriteResult.Failed -> EventWriteResult.Failed
        }
    }

    /** Edits only one occurrence, anchored to its immutable original JDN key. */
    suspend fun updateRecurringOccurrence(seriesId: String, originalOccurrenceJdn: Int, draft: EventDraft): EventWriteResult =
        when (val result = overrideOccurrence(seriesId, originalOccurrenceJdn, draft)) {
            is RecurrenceWriteResult.Saved -> EventWriteResult.Saved(result.event)
            is RecurrenceWriteResult.Rejected -> EventWriteResult.Rejected(result.error)
            RecurrenceWriteResult.NotFound -> EventWriteResult.NotFound
            is RecurrenceWriteResult.Failed -> EventWriteResult.Failed
        }

    /** Cancels only one occurrence. */
    suspend fun deleteRecurringOccurrence(seriesId: String, originalOccurrenceJdn: Int): Boolean =
        cancelOccurrence(seriesId, originalOccurrenceJdn) is RecurrenceWriteResult.Saved
    suspend fun deleteRecurringSeries(seriesId: String): Boolean =
        recurrenceDao?.deleteSeries(seriesId) ?: false

    /** Stores a one-occurrence override using its immutable original JDN key. */
    suspend fun overrideOccurrence(
        seriesId: String,
        originalOccurrenceJdn: Int,
        draft: EventDraft,
    ): RecurrenceWriteResult {
        val recurrence = recurrenceDao ?: return RecurrenceWriteResult.Failed(RecurrenceWriteError.STORAGE_UNAVAILABLE)
        val master = dao.findById(seriesId) ?: return RecurrenceWriteResult.NotFound
        val series = recurrence.findSeries(seriesId) ?: return RecurrenceWriteResult.NotFound
        if (!isOccurrence(master, series, originalOccurrenceJdn)) {
            return RecurrenceWriteResult.Failed(RecurrenceWriteError.NOT_AN_OCCURRENCE)
        }
        val normalized = when (val result = EventValidator.validate(draft)) {
            is EventValidationResult.Invalid -> return RecurrenceWriteResult.Rejected(result.error)
            is EventValidationResult.Valid -> result.normalized
        }
        val previous = recurrence.findException(seriesId, originalOccurrenceJdn)
        val now = clock()
        val exception = RecurrenceExceptionEntity(
            seriesEventId = seriesId,
            originalOccurrenceJdn = originalOccurrenceJdn,
            exceptionType = "OVERRIDE",
            title = normalized.title,
            description = normalized.description,
            dateJdn = normalized.dateJdn,
            eventType = normalized.type.name,
            startMinute = normalized.startMinute,
            endMinute = normalized.endMinute,
            categoryId = normalized.categoryId,
            createdAt = previous?.createdAt ?: now,
            updatedAt = if (previous?.updatedAt == Long.MAX_VALUE) Long.MAX_VALUE
                else maxOf(now, (previous?.updatedAt ?: (now - 1L)) + 1L),
        )
        return withStorageFailureFallback(
            onFailure = { RecurrenceWriteResult.Failed(RecurrenceWriteError.STORAGE_UNAVAILABLE) },
        ) {
            recurrence.putException(exception)
            RecurrenceWriteResult.Saved(
                CalendarEvent(
                    id = "$seriesId@$originalOccurrenceJdn",
                    title = normalized.title,
                    description = normalized.description,
                    dateJdn = normalized.dateJdn,
                    type = normalized.type,
                    startMinute = normalized.startMinute,
                    endMinute = normalized.endMinute,
                    createdAt = exception.createdAt ?: master.createdAt,
                    updatedAt = exception.updatedAt ?: master.updatedAt,
                    categoryId = normalized.categoryId,
                    recurrenceSeriesId = seriesId,
                    originalOccurrenceJdn = originalOccurrenceJdn,
                    isRecurrenceOverride = true,
                ),
            )
        }
    }

    /** Cancels only one occurrence; unrelated occurrences and the master remain untouched. */
    suspend fun cancelOccurrence(seriesId: String, originalOccurrenceJdn: Int): RecurrenceWriteResult {
        val recurrence = recurrenceDao ?: return RecurrenceWriteResult.Failed(RecurrenceWriteError.STORAGE_UNAVAILABLE)
        val master = dao.findById(seriesId) ?: return RecurrenceWriteResult.NotFound
        val series = recurrence.findSeries(seriesId) ?: return RecurrenceWriteResult.NotFound
        if (!isOccurrence(master, series, originalOccurrenceJdn)) {
            return RecurrenceWriteResult.Failed(RecurrenceWriteError.NOT_AN_OCCURRENCE)
        }
        val previous = recurrence.findException(seriesId, originalOccurrenceJdn)
        val now = clock()
        return withStorageFailureFallback(
            onFailure = { RecurrenceWriteResult.Failed(RecurrenceWriteError.STORAGE_UNAVAILABLE) },
        ) {
            recurrence.putException(
                RecurrenceExceptionEntity(
                    seriesEventId = seriesId,
                    originalOccurrenceJdn = originalOccurrenceJdn,
                    exceptionType = "CANCELLED",
                    title = null, description = null, dateJdn = null, eventType = null,
                    startMinute = null, endMinute = null, categoryId = null,
                    createdAt = previous?.createdAt ?: now,
                    updatedAt = if (previous?.updatedAt == Long.MAX_VALUE) Long.MAX_VALUE
                        else maxOf(now, (previous?.updatedAt ?: (now - 1L)) + 1L),
                ),
            )
            RecurrenceWriteResult.Saved(master.toDomain())
        }
    }

    suspend fun restoreOccurrence(seriesId: String, originalOccurrenceJdn: Int): Boolean =
        recurrenceDao?.deleteException(seriesId, originalOccurrenceJdn)?.let { it > 0 } ?: false

    private fun isOccurrence(
        master: EventEntity,
        series: com.ruzhan.app.data.local.RecurrenceSeriesEntity,
        originalOccurrenceJdn: Int,
    ): Boolean = try {
        RecurrenceCalculator.occurrencesBetween(
            master.dateJdn,
            series.toDomainRule(),
            originalOccurrenceJdn,
            originalOccurrenceJdn,
        ).isNotEmpty()
    } catch (_: IllegalArgumentException) {
        false
    }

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

/**
 * Converts storage failures into a domain fallback without swallowing coroutine cancellation.
 */
internal suspend fun <T> withStorageFailureFallback(
    onFailure: () -> T,
    operation: suspend () -> T,
): T = try {
    operation()
} catch (cancelled: CancellationException) {
    throw cancelled
} catch (_: Exception) {
    onFailure()
}

/** Normalizes common Arabic/Persian character variants for consistent title search. */
internal fun normalizePersianSearchText(value: String): String =
    value.trim()
        .replace('ي', 'ی')
        .replace('ى', 'ی')
        .replace('ك', 'ک')
        .replace('\u200C', ' ')
        .replace(Regex("\\s+"), " ")
        .trim()
