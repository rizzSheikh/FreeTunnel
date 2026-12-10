package com.droid.freetunnel.vpn

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import de.blinkt.openvpn.core.ConfigParser
import de.blinkt.openvpn.core.ConnectionStatus
import de.blinkt.openvpn.core.IOpenVPNServiceInternal
import de.blinkt.openvpn.core.OpenVPNService
import de.blinkt.openvpn.core.ProfileManager
import de.blinkt.openvpn.core.VPNLaunchHelper
import de.blinkt.openvpn.core.VpnStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.droid.freetunnel.data.Server
import java.io.StringReader

/** UI-facing connection state. */
sealed interface VpnState {
    data object Disconnected : VpnState
    data class Connecting(val server: Server) : VpnState
    data class Connected(val server: Server, val sinceMillis: Long) : VpnState
    data class Error(val message: String) : VpnState
}

data class Traffic(val downBps: Long = 0, val upBps: Long = 0)

/**
 * Thin wrapper around the ics-openvpn engine.
 * Call [android.net.VpnService.prepare] from the Activity before [connect].
 */
class VpnController(private val appContext: Context) :
    VpnStatus.StateListener, VpnStatus.ByteCountListener {

    private val _state = MutableStateFlow<VpnState>(VpnState.Disconnected)
    val state: StateFlow<VpnState> = _state.asStateFlow()

    private val _traffic = MutableStateFlow(Traffic())
    val traffic: StateFlow<Traffic> = _traffic.asStateFlow()

    private var current: Server? = null
    private var service: IOpenVPNServiceInternal? = null

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            service = IOpenVPNServiceInternal.Stub.asInterface(binder)
        }
        override fun onServiceDisconnected(name: ComponentName?) { service = null }
    }

    init {
        VpnStatus.addStateListener(this)
        VpnStatus.addByteCountListener(this)
        val intent = Intent(appContext, OpenVPNService::class.java).setAction(OpenVPNService.START_SERVICE)
        appContext.bindService(intent, connection, Context.BIND_AUTO_CREATE)
    }

    fun connect(server: Server) {
        try {
            val parser = ConfigParser()
            parser.parseConfig(StringReader(server.openVpnConfig))
            val profile = parser.convertProfile().apply {
                mName = "${server.countryShort} ${server.hostName}"
                // VPN Gate publishes these public credentials for every server;
                // they are ignored when the config does not ask for auth-user-pass.
                mUsername = "vpn"
                mPassword = "vpn"
            }
            ProfileManager.setTemporaryProfile(appContext, profile)
            current = server
            _state.value = VpnState.Connecting(server)
            VPNLaunchHelper.startOpenVpn(profile, appContext, "user tapped connect", true)
        } catch (e: Exception) {
            _state.value = VpnState.Error(e.message ?: "Could not read server config")
        }
    }

    fun disconnect() {
        ProfileManager.setConntectedVpnProfileDisconnected(appContext)
        service?.stopVPN(false)
        _state.value = VpnState.Disconnected
    }

    // --- ics-openvpn callbacks (may arrive on any thread) ---

    override fun updateState(
        state: String?, logmessage: String?, localizedResId: Int,
        level: ConnectionStatus?, intent: Intent?,
    ) {
        val server = current
        _state.value = when (level) {
            ConnectionStatus.LEVEL_CONNECTED ->
                if (server != null) VpnState.Connected(server, System.currentTimeMillis()) else VpnState.Disconnected
            ConnectionStatus.LEVEL_START,
            ConnectionStatus.LEVEL_CONNECTING_NO_SERVER_REPLY_YET,
            ConnectionStatus.LEVEL_CONNECTING_SERVER_REPLIED ->
                if (server != null) VpnState.Connecting(server) else VpnState.Disconnected
            ConnectionStatus.LEVEL_AUTH_FAILED -> VpnState.Error("Server rejected the login")
            ConnectionStatus.LEVEL_NONETWORK -> VpnState.Error("No network")
            else -> VpnState.Disconnected
        }
    }

    override fun setConnectedVPN(uuid: String?) = Unit

    override fun updateByteCount(inBytes: Long, outBytes: Long, diffIn: Long, diffOut: Long) {
        // ics-openvpn reports roughly every 2 s (OpenVPNManagementThread.mBytecountInterval)
        _traffic.value = Traffic(downBps = diffIn * 8 / 2, upBps = diffOut * 8 / 2)
    }
}
