package com.droid.freetunnel.core.notification

import com.droid.freetunnel.R
import com.droid.freetunnel.core.notification.AppNotification.Text
import com.droid.freetunnel.core.vpn.VpnState
import com.droid.freetunnel.provider.Server
import de.blinkt.openvpn.core.ConnectionStatus

private const val SESSION_ID = 1

/** What to show for [state]. [lastServer] is where Connect would go once the session is over. */
fun vpnNotification(state: VpnState, lastServer: String): AppNotification = when (state) {
    is VpnState.Connecting -> session(R.string.notification_connecting, state.server.countryName)
    is VpnState.Connected -> session(R.string.notification_connected, state.server.countryName)
    VpnState.Disconnected, is VpnState.Error -> AppNotification(
        id = SESSION_ID,
        channel = AppChannel.VPN,
        title = Text(R.string.notification_disconnected),
        text = Text(R.string.notification_last_server, lastServer),
        actions = listOf(NotificationAction.CONNECT),
    )
}

private fun session(title: Int, server: String) = AppNotification(
    id = SESSION_ID,
    channel = AppChannel.VPN,
    // The engine's first notification comes before it knows the server.
    title = if (server.isBlank()) Text(R.string.notification_starting) else Text(title, server),
    actions = listOf(NotificationAction.DISCONNECT),
    ongoing = true,
)

/** The engine's report as app state, or null to leave the engine's own notification (it is stopping or asking). */
internal fun sessionState(level: ConnectionStatus, server: String): VpnState? {
    // Only the name is known in the engine's process.
    val named = Server(server, "", null, server, "", "")
    return when (level) {
        ConnectionStatus.LEVEL_CONNECTED -> VpnState.Connected(named, 0)
        ConnectionStatus.LEVEL_NOTCONNECTED,
        ConnectionStatus.LEVEL_AUTH_FAILED,
        ConnectionStatus.LEVEL_WAITING_FOR_USER_INPUT,
        ConnectionStatus.UNKNOWN_LEVEL,
        -> null
        else -> VpnState.Connecting(named)
    }
}
