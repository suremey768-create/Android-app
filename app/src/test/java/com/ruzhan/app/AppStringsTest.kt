package com.ruzhan.app

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * JVM unit test for the deterministic string function of the spike.
 *
 * Runs on the JVM only: it requires no Android device, emulator, or
 * Robolectric, and executes through the standard Gradle `test` task.
 */
class AppStringsTest {

    @Test
    fun welcomeMessage_returnsExpectedPersianText() {
        assertEquals("به روژان خوش آمدید", AppStrings.welcomeMessage())
    }

    @Test
    fun welcomeMessage_isDeterministic() {
        val first = AppStrings.welcomeMessage()
        val second = AppStrings.welcomeMessage()
        assertEquals(first, second)
    }

    @Test
    fun appName_isRuzhanInPersian() {
        assertEquals("روژان", AppStrings.APP_NAME)
    }
}
