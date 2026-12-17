package com.ruzhan.app.data.local.spike

import org.junit.Assert.assertEquals
import org.junit.Test

class RoomKspSpikeGeneratedCodeTest {
    @Test
    fun roomKspProcessorGeneratesDatabaseImplementation() {
        assertEquals(
            "RoomKspSpikeDatabase_Impl",
            roomKspGeneratedImplementationName()
        )
    }
}
