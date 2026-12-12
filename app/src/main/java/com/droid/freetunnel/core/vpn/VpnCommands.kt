package com.droid.freetunnel.core.vpn

import android.content.Context
import android.net.VpnService
import com.droid.freetunnel.core.widget.WidgetState
import com.droid.freetunnel.core.widget.WidgetStateStore
import com.droid.freetunnel.provider.Server

/** What the notification, widget and shortcuts can ask for. */
enum class VpnCommand { CONNECT, DISCONNECT }

internal sealed interface VpnDecision {
    data class Connect(val server: Server) : VpnDecision
    data object Disconnect : VpnDecision
    data object OpenApp : VpnDecision
    data object Nothing : VpnDecision
}

/** [consentNeeded] is only asked before connecting: VpnService.prepare() can cut another app's VPN. */
internal fun decide(
    command: VpnCommand,
    active: Boolean,
    lastServer: Server?,
    consentNeeded: () -> Boolean,
): VpnDecision = when {
    command == VpnCommand.DISCONNECT -> VpnDecision.Disconnect
    active -> VpnDecision.Nothing
    lastServer == null || lastServer.openVpnConfig.isEmpty() || consentNeeded() -> VpnDecision.OpenApp
    else -> VpnDecision.Connect(lastServer)
}

/** Connect and Disconnect from outside the app's screens. */
class VpnCommands(
    private val context: Context,
    private val vpn: VpnController,
    private val widget: WidgetStateStore,
) {
    /** False when only the app can carry on, so the caller should lead the user there. */
    fun run(command: VpnCommand): Boolean {
        // A just-started process hasn't heard from the engine yet, but the stored state has.
        val active = vpn.state.value is VpnState.Connecting || vpn.state.value is VpnState.Connected ||
            widget.refresh().state != WidgetState.DISCONNECTED
        val decision = decide(command, active, VpnSessionStore(context).server) {
            VpnService.prepare(context) != null
        }
        when (decision) {
            is VpnDecision.Connect -> vpn.connect(decision.server)
            VpnDecision.Disconnect -> vpn.disconnect()
            VpnDecision.OpenApp -> return false
            VpnDecision.Nothing -> Unit
        }
        return true
    }
}
