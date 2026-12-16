package com.ruzhan.app.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Test

class RuzhanThemeModeTest {
    @Test
    fun eachModeRoundTripsThroughStorageValue() {
        RuzhanThemeMode.entries.forEach { mode ->
            assertEquals(mode, RuzhanThemeMode.fromStoredValue(mode.storageValue))
        }
    }

    @Test
    fun missingOrUnknownValueDefaultsToSystem() {
        assertEquals(RuzhanThemeMode.SYSTEM, RuzhanThemeMode.fromStoredValue(null))
        assertEquals(RuzhanThemeMode.SYSTEM, RuzhanThemeMode.fromStoredValue("unknown"))
        assertEquals(RuzhanThemeMode.SYSTEM, RuzhanThemeMode.fromStoredValue(""))
    }
}
