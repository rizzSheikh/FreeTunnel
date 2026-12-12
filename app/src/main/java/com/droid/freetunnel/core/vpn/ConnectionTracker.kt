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

    // Until the engine starts the profile connect() asked for, its reports come from the old session.
    private var starting = false
    private var expectedProfile: String? = null

    // Between disconnect() (or a failure) and the engine stopping, the engine should not be running.
    private var stopping = false

    // A stopped engine's network watcher can still report "no network" once.
    private var engineStopped = false

    @Synchronized
    fun connect(server: Server, profileUuid: String) {
        starting = true
        expectedProfile = profileUuid
        stopping = false
        engineStopped = false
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

    /** The engine began running the profile [uuid]. */
    @Synchronized
    fun onProfileStarted(uuid: String?) {
        if (uuid != null && uuid == expectedProfile) starting = false
    }

    /**
     * [server] is the one last connected to, and [since] when that connection came up.
     * Returns true when the engine is running although the user doesn't want it to: stop it.
     */
    @Synchronized
    fun onStatus(level: ConnectionStatus, server: Server?, since: Long): Boolean {
        val unwanted = stopping
        if (level == ConnectionStatus.LEVEL_NONETWORK && engineStopped) return false
        engineStopped = level == ConnectionStatus.LEVEL_NOTCONNECTED
        when (level) {
            // Always shown, even after disconnect(): never claim to be off while the tunnel is up.
            ConnectionStatus.LEVEL_CONNECTED -> {
                starting = false
                stopping = false
                if (server != null) _state.value = VpnState.Connected(server, since)
            }
            ConnectionStatus.LEVEL_NOTCONNECTED -> {
                if (!starting) {
                    stopping = false
                    when (_state.value) {
                        is VpnState.Connecting -> fail()
                        is VpnState.Connected -> _state.value = VpnState.Disconnected
                        else -> Unit
                    }
                }
                return false
            }
            ConnectionStatus.LEVEL_AUTH_FAILED,
            ConnectionStatus.LEVEL_WAITING_FOR_USER_INPUT,
            -> {
                if (!stopping) fail()
                stopping = true
                return true
            }
            ConnectionStatus.UNKNOWN_LEVEL -> return false
            // Starting, waiting for the server, no network or paused.
            else -> if (!stopping && !starting && server != null) _state.value = VpnState.Connecting(server)
        }
        return unwanted
    }
}
