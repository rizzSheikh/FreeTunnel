package com.droid.freetunnel.core.notification

import android.app.Notification
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import com.droid.freetunnel.core.vpn.VpnState
import com.droid.freetunnel.core.widget.WidgetState
import com.droid.freetunnel.core.widget.VpnWidgetReceiver
import de.blinkt.openvpn.core.ConnectionStatus
import de.blinkt.openvpn.core.NotificationHook
import de.blinkt.openvpn.core.VpnStatus

/**
 * The VPN notification. It runs in the engine's process, so it lives as long as the tunnel does,
 * even after the app's own process is gone.
 */
class VpnNotificationHook(private val context: Context, private val notifier: AppNotifier) : NotificationHook, VpnStatus.StateListener {
    private var server = ""
    private var inSession = false
    private var listening = false
    private var widgetShows: Pair<WidgetState, String>? = null

    @Synchronized
    override fun build(context: Context, status: ConnectionStatus, profileName: String?, original: Notification): Notification {
        val state = sessionState(status, profileName.orEmpty()) ?: return original
        server = profileName.orEmpty()
        inSession = true
        updateWidget(if (state is VpnState.Connected) WidgetState.CONNECTED else WidgetState.CONNECTING)
        notifier.cancel(vpnNotification(state, server).id) // the "disconnected" one from before
        if (!listening) {
            listening = true
            // Posted: the engine may be iterating its listeners right now.
            Handler(Looper.getMainLooper()).post { VpnStatus.addStateListener(this) }
        }
        // The engine posts it under its own id, so there is only ever one.
        return notifier.build(vpnNotification(state, server))
    }

    @Synchronized
    override fun updateState(state: String, logmessage: String, localizedResId: Int, level: ConnectionStatus, intent: Intent?) {
        val over = level == ConnectionStatus.LEVEL_NOTCONNECTED || level == ConnectionStatus.LEVEL_AUTH_FAILED
        if (!over || !inSession) return
        inSession = false
        notifier.show(vpnNotification(VpnState.Disconnected, server))
        updateWidget(WidgetState.DISCONNECTED)
    }

    // The widget lives in the main process. Sent on changes only: build() also runs for every byte count.
    private fun updateWidget(state: WidgetState) {
        if (widgetShows == state to server) return
        widgetShows = state to server
        context.sendBroadcast(VpnWidgetReceiver.intent(context, state, server))
    }

    override fun setConnectedVPN(uuid: String?) = Unit
}
