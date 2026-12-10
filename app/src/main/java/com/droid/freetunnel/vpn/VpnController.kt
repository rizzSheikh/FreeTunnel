package com.droid.freetunnel.vpn

import com.droid.freetunnel.core.model.Server
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** UI-facing connection state. */
sealed interface VpnState {
    data object Disconnected : VpnState
    data class Connecting(val server: Server) : VpnState
    data class Connected(val server: Server, val sinceMillis: Long) : VpnState
    data class Error(val message: String) : VpnState
}

data class Traffic(val downBps: Long = 0, val upBps: Long = 0)

// shortcut: UI-only placeholder that never connects, replace with the ics-openvpn wrapper once the UI is done.
class VpnController {
    val state: StateFlow<VpnState> = MutableStateFlow(VpnState.Disconnected)
    val traffic: StateFlow<Traffic> = MutableStateFlow(Traffic())
    fun connect(server: Server) = Unit
    fun disconnect() = Unit
}
