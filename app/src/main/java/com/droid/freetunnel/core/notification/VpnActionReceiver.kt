package com.droid.freetunnel.core.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.droid.freetunnel.core.vpn.VpnCommand
import com.droid.freetunnel.core.vpn.VpnCommands
import com.droid.freetunnel.core.vpn.VpnSessionStore
import com.droid.freetunnel.core.vpn.VpnState
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** The notification's buttons. Runs in the app's main process, starting it if needed. */
class VpnActionReceiver : BroadcastReceiver(), KoinComponent {
    private val commands: VpnCommands by inject()
    private val notifier: AppNotifier by inject()

    override fun onReceive(context: Context, intent: Intent) {
        val command = VpnCommand.entries.find { it.name == intent.action } ?: return
        if (commands.run(command)) return
        // Another VPN app took the permission: rebuilt, Connect opens the app to ask again.
        val server = VpnSessionStore(context).server ?: return
        notifier.show(vpnNotification(VpnState.Disconnected, server.countryName))
    }
}
