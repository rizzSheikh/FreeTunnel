package com.droid.freetunnel.core.vpn

import com.droid.freetunnel.provider.Server
import de.blinkt.openvpn.core.ConnectionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Turns what the user asked for and what the engine reports into [VpnState]. */
internal class ConnectionTracker(private val failureMessage: String) {

    private val _state = MutableStateFlow<VpnState>(VpnState.Disconnected)
    val state: StateFlow<VpnState> = _state.asStateFlow()

    // Between connect() and the engine's first report, "not connected" is old news.
    private var starting = false

    // Between disconnect() and the engine stopping, "still connecting" is old news.
    private var stopping = false

    @Synchronized
    fun connect(server: Server) {
        starting = true
        stopping = false
        _state.value = VpnState.Connecting(server)
    }

    @Synchronized
    fun disconnect() {
        starting = false
        stopping = true
        _state.value = VpnState.Disconnected
    }

    @Synchronized
    fun fail(message: String = failureMessage) {
        starting = false
        _state.value = VpnState.Error(message)
    }

    /** [server] is the one last connected to, and [since] when that connection came up. */
    @Synchronized
    fun onStatus(level: ConnectionStatus, server: Server?, since: Long) {
        when (level) {
            // Always shown, even after disconnect(): never claim to be off while the tunnel is up.
            ConnectionStatus.LEVEL_CONNECTED -> {
                starting = false
                stopping = false
                if (server != null) _state.value = VpnState.Connected(server, since)
            }
            ConnectionStatus.LEVEL_NOTCONNECTED -> if (!starting) {
                stopping = false
                when (_state.value) {
                    is VpnState.Connecting -> fail()
                    is VpnState.Connected -> _state.value = VpnState.Disconnected
                    else -> Unit
                }
            }
            ConnectionStatus.LEVEL_AUTH_FAILED,
            ConnectionStatus.LEVEL_WAITING_FOR_USER_INPUT,
            -> if (!stopping) fail()
            ConnectionStatus.UNKNOWN_LEVEL -> Unit
            // Starting, waiting for the server, no network or paused.
            else -> if (!stopping && server != null) {
                starting = false
                _state.value = VpnState.Connecting(server)
            }
        }
    }
}
