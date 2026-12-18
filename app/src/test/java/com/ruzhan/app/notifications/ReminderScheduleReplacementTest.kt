package com.ruzhan.app.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ReminderScheduleReplacementTest {
    @Test
    fun successfulReplacementSchedulesNewBeforeCancellingObsoleteKeys() {
        val actions = mutableListOf<String>()

        val result = ReminderScheduleReplacement.replace(
            previousKeys = setOf("old-a", "keep"),
            items = listOf("new-a", "keep"),
            keyOf = { it },
            schedule = { item, _ -> actions += "schedule:$item" },
            cancel = { key -> actions += "cancel:$key" },
        )

        assertEquals(setOf("new-a", "keep"), result)
        assertEquals(
            listOf("schedule:new-a", "schedule:keep", "cancel:old-a"),
            actions,
        )
    }

    @Test
    fun failedReplacementCancelsOnlyNewlyScheduledKeysAndPreservesPreviousKeys() {
        val actions = mutableListOf<String>()

        assertThrows(IllegalStateException::class.java) {
            ReminderScheduleReplacement.replace(
                previousKeys = setOf("old-a", "same"),
                items = listOf("new-a", "same", "new-b"),
                keyOf = { it },
                schedule = { item, _ ->
                    actions += "schedule:$item"
                    if (item == "new-b") error("simulated alarm backend failure")
                },
                cancel = { key -> actions += "cancel:$key" },
            )
        }

        assertEquals(
            listOf("schedule:new-a", "schedule:same", "schedule:new-b", "cancel:new-a"),
            actions,
        )
    }

    @Test
    fun emptySuccessfulReplacementCancelsAllPreviousKeys() {
        val cancelled = mutableListOf<String>()

        val result = ReminderScheduleReplacement.replace(
            previousKeys = setOf("old-a", "old-b"),
            items = emptyList<String>(),
            keyOf = { it },
            schedule = { _, _ -> error("nothing should be scheduled") },
            cancel = { cancelled += it },
        )

        assertEquals(emptySet<String>(), result)
        assertEquals(setOf("old-a", "old-b"), cancelled.toSet())
    }
}
