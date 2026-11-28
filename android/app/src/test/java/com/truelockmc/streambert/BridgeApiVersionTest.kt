package com.truelockmc.streambert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Stage 1 JVM unit tests (run in CI via `gradle test`). */
class BridgeApiVersionTest {
    @Test
    fun stage1ApiVersionIs1() {
        assertEquals(1, AndroidBridge.API_VERSION)
    }

    @Test
    fun apiVersionIsPositiveAndStable() {
        assertTrue(AndroidBridge.API_VERSION >= 1)
    }
}
