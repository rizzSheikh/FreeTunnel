package com.droid.freetunnel.core.vpn

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import android.os.RemoteException
import com.droid.freetunnel.R
import com.droid.freetunnel.provider.Server
import de.blinkt.openvpn.VpnProfile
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
import java.io.IOException
import java.io.StringReader
import de.blinkt.openvpn.R as EngineR

/**
 * [VpnController] on the ics-openvpn engine. The tunnel runs in the ":openvpn" process and
 * outlives the UI; FreeTunnelApp relays its status into [VpnStatus].
 * The caller must hold the VPN permission (VpnService.prepare) before [connect].
 */
class OpenVpnController(private val context: Context) :
    VpnController, VpnStatus.StateListener, VpnStatus.ByteCountListener {

    private val session = VpnSessionStore(context)
    private val tracker = ConnectionTracker(context.getString(R.string.vpn_failed))
    override val state: StateFlow<VpnState> = tracker.state

    private val _traffic = MutableStateFlow(Traffic())
    override val traffic: StateFlow<Traffic> = _traffic.asStateFlow()

    init {
        VpnStatus.addStateListener(this)
        VpnStatus.addByteCountListener(this)
    }

    override fun connect(server: Server) {
        val profile = try {
            profileFor(server)
        } catch (e: ConfigParser.ConfigParseError) {
            return tracker.fail(context.getString(R.string.vpn_bad_config))
        } catch (e: IOException) {
            return tracker.fail(context.getString(R.string.vpn_bad_config))
        }
        tracker.connect(server, profile.uuidString)
        session.start(server)
        val problem = profile.checkProfile(context)
        if (problem != EngineR.string.no_error_found) return tracker.fail(context.getString(problem))
        ProfileManager.setTemporaryProfile(context, profile)
        VPNLaunchHelper.startOpenVpn(profile, context, "user", true)
    }

    private fun profileFor(server: Server): VpnProfile {
        val parser = ConfigParser()
        parser.parseConfig(StringReader(server.openVpnConfig))
        return parser.convertProfile().apply {
            mName = server.countryName.ifBlank { server.host } // shown in the notification
            mProfileCreator = context.packageName
            // Give up on a dead server instead of retrying forever.
            mConnectRetryMax = "1"
            mConnections.forEach {
                it.mConnectTimeout = CONNECT_TIMEOUT_SECONDS
                it.mUseCustomConfig = false
                it.mCustomConfiguration = ""
            }
            // The config comes from the network: pass OpenVPN only the options the engine understands.
            mUseCustomConfig = false
            mCustomConfigOptions = ""
        }
    }

    override fun disconnect() {
        tracker.disconnect()
        _traffic.value = Traffic()
        stopEngine()
    }

    // Before the engine's management thread is up, stopVPN does nothing and returns false;
    // updateState then asks again on the engine's next report.
    private fun stopEngine() {
        ProfileManager.setConnectedVpnProfileDisconnected(context)
        val service = Intent(context, OpenVPNService::class.java).setAction(OpenVPNService.START_SERVICE)
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, binder: IBinder) {
                try {
                    IOpenVPNServiceInternal.Stub.asInterface(binder).stopVPN(false)
                } catch (e: RemoteException) {
                    VpnStatus.logException(e)
                }
                context.unbindService(this)
            }

            override fun onServiceDisconnected(name: ComponentName) = Unit
        }
        context.bindService(service, connection, Context.BIND_AUTO_CREATE)
    }

    override fun updateState(state: String, logmessage: String, localizedResId: Int, level: ConnectionStatus, intent: Intent?) {
        when (level) {
            ConnectionStatus.LEVEL_CONNECTED -> session.markConnected()
            ConnectionStatus.LEVEL_NOTCONNECTED -> session.markDisconnected()
            else -> Unit
        }
        if (tracker.onStatus(level, session.server, session.connectedSince)) stopEngine()
        if (level != ConnectionStatus.LEVEL_CONNECTED) _traffic.value = Traffic()
    }

    override fun setConnectedVPN(uuid: String?) = tracker.onProfileStarted(uuid)

    override fun updateByteCount(`in`: Long, out: Long, diffIn: Long, diffOut: Long) {
        _traffic.value = Traffic(
            downBps = diffIn * 8 / BYTE_COUNT_SECONDS,
            upBps = diffOut * 8 / BYTE_COUNT_SECONDS,
        )
    }

    private companion object {
        const val CONNECT_TIMEOUT_SECONDS = 30

        /** How often the engine reports byte counts. */
        const val BYTE_COUNT_SECONDS = 2
    }
}
