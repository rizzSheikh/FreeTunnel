package com.droid.freetunnel.core.vpn

import com.droid.freetunnel.provider.Server
import de.blinkt.openvpn.core.ConnectionStatus
import de.blinkt.openvpn.core.ConnectionStatus.LEVEL_AUTH_FAILED
import de.blinkt.openvpn.core.ConnectionStatus.LEVEL_CONNECTED
import de.blinkt.openvpn.core.ConnectionStatus.LEVEL_CONNECTING_NO_SERVER_REPLY_YET
import de.blinkt.openvpn.core.ConnectionStatus.LEVEL_NONETWORK
import de.blinkt.openvpn.core.ConnectionStatus.LEVEL_NOTCONNECTED
import de.blinkt.openvpn.core.ConnectionStatus.LEVEL_START
import de.blinkt.openvpn.core.ConnectionStatus.LEVEL_CONNECTING_SERVER_REPLIED
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConnectionTrackerTest {

    private val server = Server("a", "", 10, "Japan", "JP", "")
    private val tracker = ConnectionTracker("failed")
    private val state get() = tracker.state.value

    private fun report(vararg levels: ConnectionStatus) = levels.map { tracker.onStatus(it, server, since = 7) }

    private fun connect() {
        tracker.connect(server, "new")
        tracker.onProfileStarted("new")
    }

    @Test fun connects() {
        tracker.connect(server, "new")
        report(LEVEL_NOTCONNECTED) // left over from before
        assertEquals(VpnState.Connecting(server), state)
        tracker.onProfileStarted("new")
        report(LEVEL_START, LEVEL_CONNECTING_NO_SERVER_REPLY_YET, LEVEL_CONNECTED)
        assertEquals(VpnState.Connected(server, 7), state)
    }

    @Test fun engineGivingUpIsAnError() {
        connect()
        report(LEVEL_START, LEVEL_NOTCONNECTED)
        assertEquals(VpnState.Error("failed"), state)
    }

    @Test fun rejectedLoginStaysAnError() {
        connect()
        report(LEVEL_START, LEVEL_AUTH_FAILED, LEVEL_NOTCONNECTED)
        assertEquals(VpnState.Error("failed"), state)
    }

    @Test fun disconnectingIgnoresLateReports() {
        connect()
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

    @Test fun lateReportsFromTheOldSessionDontFailTheNewOne() {
        report(LEVEL_CONNECTED)
        tracker.disconnect()
        tracker.connect(server, "new")
        report(LEVEL_CONNECTING_SERVER_REPLIED, LEVEL_NOTCONNECTED) // the old engine winding down
        assertEquals(VpnState.Connecting(server), state)
        tracker.onProfileStarted("old")
        report(LEVEL_NOTCONNECTED)
        assertEquals(VpnState.Connecting(server), state)
    }

    @Test fun anEngineStillStartingAfterCancelIsStoppedAgain() {
        connect()
        tracker.disconnect()
        assertEquals(listOf(true, true), report(LEVEL_START, LEVEL_CONNECTING_NO_SERVER_REPLY_YET))
        assertEquals(VpnState.Disconnected, state)
        assertEquals(listOf(false), report(LEVEL_NOTCONNECTED))
    }

    @Test fun aTunnelThatComesUpAfterCancelIsStopped() {
        connect()
        tracker.disconnect()
        assertTrue(report(LEVEL_CONNECTED).single())
        assertEquals(VpnState.Connected(server, 7), state) // shown until it really is down
        report(LEVEL_NOTCONNECTED)
        assertEquals(VpnState.Disconnected, state)
    }

    @Test fun aFailedLoginStopsTheEngine() {
        connect()
        assertEquals(listOf(true, true), report(LEVEL_AUTH_FAILED, LEVEL_CONNECTING_SERVER_REPLIED))
        assertEquals(VpnState.Error("failed"), state)
    }

    @Test fun noNetworkAfterTheEngineStoppedIsNotAConnection() {
        connect()
        report(LEVEL_START, LEVEL_NONETWORK)
        tracker.disconnect()
        report(LEVEL_NOTCONNECTED, LEVEL_NONETWORK)
        assertEquals(VpnState.Disconnected, state)
    }

    @Test fun picksUpATunnelThatIsWaitingForANetwork() {
        report(LEVEL_NONETWORK)
        assertEquals(VpnState.Connecting(server), state)
    }

    @Test fun aNormalConnectionIsLeftRunning() {
        connect()
        assertFalse(report(LEVEL_START, LEVEL_CONNECTED).any { it })
    }
}
