package com.ruzhan.app.notifications

/**
 * Replaces a set of scheduled reminder identities without retiring the previous
 * generation until every new item has been accepted by the scheduling backend.
 */
internal object ReminderScheduleReplacement {
    fun <T> replace(
        previousKeys: Set<String>,
        items: List<T>,
        keyOf: (T) -> String,
        schedule: (T, String) -> Unit,
        cancel: (String) -> Unit,
    ): Set<String> {
        val scheduled = linkedSetOf<String>()
        try {
            items.forEach { item ->
                val key = keyOf(item)
                schedule(item, key)
                scheduled += key
            }
        } catch (failure: Exception) {
            (scheduled - previousKeys).forEach(cancel)
            throw failure
        }

        (previousKeys - scheduled).forEach(cancel)
        return scheduled
    }
}
