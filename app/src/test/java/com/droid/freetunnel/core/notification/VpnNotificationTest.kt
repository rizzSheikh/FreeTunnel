package com.droid.freetunnel.core.notification

import com.droid.freetunnel.R
import com.droid.freetunnel.core.vpn.VpnState
import com.droid.freetunnel.provider.Server
import de.blinkt.openvpn.core.ConnectionStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VpnNotificationTest {
    private val japan = Server("host", "1.2.3.4", 10, "Japan", "JP", "config")

    private fun check(state: VpnState, title: Int, action: NotificationAction, ongoing: Boolean) {
        val shown = vpnNotification(state, "Japan")
        assertEquals(title, shown.title.res)
        assertEquals(listOf(action), shown.actions)
        assertEquals(ongoing, shown.ongoing)
    }

    @Test
    fun eachStateHasItsTitleAndButton() {
        check(VpnState.Connecting(japan), R.string.notification_connecting, NotificationAction.DISCONNECT, true)
        check(VpnState.Connected(japan, 0), R.string.notification_connected, NotificationAction.DISCONNECT, true)
        check(VpnState.Disconnected, R.string.notification_disconnected, NotificationAction.CONNECT, false)
        check(VpnState.Error("x"), R.string.notification_disconnected, NotificationAction.CONNECT, false)
        assertEquals("Japan", vpnNotification(VpnState.Connecting(japan), "").title.arg)
    }

    @Test
    fun noServerNameYet() {
        val unnamed = japan.copy(countryName = "")
        assertEquals(R.string.notification_starting, vpnNotification(VpnState.Connecting(unnamed), "").title.res)
    }

    @Test
    fun engineReportsBecomeStates() {
        fun title(level: ConnectionStatus) =
            sessionState(level, "Japan")?.let { vpnNotification(it, "Japan").title.res }

        assertEquals(R.string.notification_connecting, title(ConnectionStatus.LEVEL_START))
        assertEquals(R.string.notification_connecting, title(ConnectionStatus.LEVEL_NONETWORK))
        assertEquals(R.string.notification_connected, title(ConnectionStatus.LEVEL_CONNECTED))
        assertNull(title(ConnectionStatus.LEVEL_NOTCONNECTED))
        assertNull(title(ConnectionStatus.LEVEL_WAITING_FOR_USER_INPUT))
    }
}
