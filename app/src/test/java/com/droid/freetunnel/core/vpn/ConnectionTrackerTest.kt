package com.droid.freetunnel.core.vpn

import com.droid.freetunnel.server
import de.blinkt.openvpn.core.ConnectionStatus
import de.blinkt.openvpn.core.ConnectionStatus.LEVEL_AUTH_FAILED
import de.blinkt.openvpn.core.ConnectionStatus.LEVEL_CONNECTED
import de.blinkt.openvpn.core.ConnectionStatus.LEVEL_CONNECTING_NO_SERVER_REPLY_YET
import de.blinkt.openvpn.core.ConnectionStatus.LEVEL_NOTCONNECTED
import de.blinkt.openvpn.core.ConnectionStatus.LEVEL_START
import org.junit.Assert.assertEquals
import org.junit.Test

class ConnectionTrackerTest {

    private val server = server("a")
    private val tracker = ConnectionTracker("failed")
    private val state get() = tracker.state.value

    private fun report(vararg levels: ConnectionStatus) = levels.forEach { tracker.onStatus(it, server, since = 7) }

    @Test fun connects() {
        tracker.connect(server)
        report(LEVEL_NOTCONNECTED) // left over from before
        assertEquals(VpnState.Connecting(server), state)
        report(LEVEL_START, LEVEL_CONNECTING_NO_SERVER_REPLY_YET, LEVEL_CONNECTED)
        assertEquals(VpnState.Connected(server, 7), state)
    }

    @Test fun engineGivingUpIsAnError() {
        tracker.connect(server)
        report(LEVEL_START, LEVEL_NOTCONNECTED)
        assertEquals(VpnState.Error("failed"), state)
    }

    @Test fun rejectedLoginStaysAnError() {
        tracker.connect(server)
        report(LEVEL_START, LEVEL_AUTH_FAILED, LEVEL_NOTCONNECTED)
        assertEquals(VpnState.Error("failed"), state)
    }

    @Test fun disconnectingIgnoresLateReports() {
        tracker.connect(server)
        report(LEVEL_START)
        tracker.disconnect()
        report(LEVEL_CONNECTING_NO_SERVER_REPLY_YET, LEVEL_NOTCONNECTED)
        assertEquals(VpnState.Disconnected, state)
    }

    @Test fun picksUpATunnelThatIsAlreadyRunning() {
        report(LEVEL_CONNECTED)
        assertEquals(VpnState.Connected(server, 7), state)
        report(LEVEL_NOTCONNECTED) // stopped from the notification
        assertEquals(VpnState.Disconnected, state)
    }

    @Test fun aTunnelThatStaysUpAfterDisconnectIsStillShown() {
        report(LEVEL_CONNECTED)
        tracker.disconnect()
        report(LEVEL_CONNECTED)
        assertEquals(VpnState.Connected(server, 7), state)
    }

    @Test fun idleEngineMeansDisconnected() {
        report(LEVEL_NOTCONNECTED)
        assertEquals(VpnState.Disconnected, state)
    }
}
