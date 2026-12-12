package com.droid.freetunnel.core.widget

import android.app.ActivityManager
import android.content.Context
import de.blinkt.openvpn.core.OpenVPNService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The widget's copy of the VPN state. Only the main process touches it. */
class WidgetStateStore(private val context: Context) {
    private val prefs = context.getSharedPreferences("vpn_widget", Context.MODE_PRIVATE)
    private val _status = MutableStateFlow(WidgetStatus())
    val status: StateFlow<WidgetStatus> = _status.asStateFlow()

    fun save(state: WidgetState, server: String) {
        val name = server.ifBlank { prefs.getString(KEY_SERVER, "").orEmpty() }
        prefs.edit().putString(KEY_STATE, state.name).putString(KEY_SERVER, name).apply()
        _status.value = WidgetStatus(state, name)
    }

    /** Reads the stored state again and checks it against the engine's service. */
    fun refresh(): WidgetStatus {
        val stored = WidgetState.entries.find { it.name == prefs.getString(KEY_STATE, null) }
            ?: WidgetState.DISCONNECTED
        return WidgetStatus(shownState(stored, tunnelRunning()), prefs.getString(KEY_SERVER, "").orEmpty())
            .also { _status.value = it }
    }

    // Not the ":openvpn" process: the app keeps that one up for status reports, tunnel or not.
    @Suppress("DEPRECATION") // still lists the caller's own services
    private fun tunnelRunning() = context.getSystemService(ActivityManager::class.java)
        .getRunningServices(Int.MAX_VALUE)
        .any { it.started && it.service.className == OpenVPNService::class.java.name }

    private companion object {
        const val KEY_STATE = "state"
        const val KEY_SERVER = "server"
    }
}
