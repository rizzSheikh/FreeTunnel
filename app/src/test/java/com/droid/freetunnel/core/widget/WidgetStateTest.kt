package com.droid.freetunnel.core.widget

import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetStateTest {
    @Test
    fun aDeadTunnelIsNeverShownAsUp() {
        WidgetState.entries.forEach {
            assertEquals(WidgetState.DISCONNECTED, shownState(it, tunnelRunning = false))
            assertEquals(it, shownState(it, tunnelRunning = true))
        }
    }
}
