package com.droid.freetunnel.core.vpn

import com.droid.freetunnel.provider.Server
import kotlinx.coroutines.flow.StateFlow

/** UI-facing connection state. */
sealed interface VpnState {
    data object Disconnected : VpnState
    data class Connecting(val server: Server) : VpnState
    data class Connected(val server: Server, val sinceMillis: Long) : VpnState
    data class Error(val message: String) : VpnState
}

data class Traffic(val downBps: Long = 0, val upBps: Long = 0)

interface VpnController {
    val state: StateFlow<VpnState>
    val traffic: StateFlow<Traffic>
    fun connect(server: Server)
    fun disconnect()
}
