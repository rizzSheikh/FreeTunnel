package com.droid.freetunnel.core.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.VpnService
import com.droid.freetunnel.core.vpn.VpnController
import com.droid.freetunnel.core.vpn.VpnSessionStore
import com.droid.freetunnel.core.vpn.VpnState
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** The notification's buttons. Runs in the app's main process, starting it if needed. */
class VpnActionReceiver : BroadcastReceiver(), KoinComponent {
    private val vpn: VpnController by inject()
    private val notifier: AppNotifier by inject()

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            NotificationAction.DISCONNECT.name -> vpn.disconnect()
            NotificationAction.CONNECT.name -> {
                val server = VpnSessionStore(context).server ?: return
                if (server.openVpnConfig.isEmpty()) return
                if (VpnService.prepare(context) == null) {
                    vpn.connect(server)
                } else {
                    // Another VPN app took the permission: rebuilt, Connect opens the app to ask again.
                    notifier.show(vpnNotification(VpnState.Disconnected, server.countryName))
                }
            }
        }
    }
}
