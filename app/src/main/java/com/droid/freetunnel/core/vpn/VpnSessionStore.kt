package com.droid.freetunnel.core.vpn

import android.content.Context
import com.droid.freetunnel.provider.Server

/** Remembers what the tunnel is connected to, because it keeps running after the app is closed. */
internal class VpnSessionStore(context: Context) {
    private val prefs = context.getSharedPreferences("vpn_session", Context.MODE_PRIVATE)

    val server: Server?
        get() {
            val host = prefs.getString("host", null) ?: return null
            return Server(
                host = host,
                ip = prefs.getString("ip", "").orEmpty(),
                pingMs = prefs.getInt("ping", -1).takeIf { it >= 0 },
                countryName = prefs.getString("countryName", "").orEmpty(),
                countryCode = prefs.getString("countryCode", "").orEmpty(),
                openVpnConfig = prefs.getString("config", "").orEmpty(), // to reconnect from the notification
            )
        }

    val connectedSince: Long get() = prefs.getLong("since", 0)

    fun start(server: Server) {
        prefs.edit()
            .putString("host", server.host)
            .putString("ip", server.ip)
            .putInt("ping", server.pingMs ?: -1)
            .putString("countryName", server.countryName)
            .putString("countryCode", server.countryCode)
            .putString("config", server.openVpnConfig)
            .remove("since")
            .apply()
    }

    /** Keeps the first time, so reopening the app doesn't restart the timer. */
    fun markConnected() {
        if (connectedSince == 0L) prefs.edit().putLong("since", System.currentTimeMillis()).apply()
    }

    /** The tunnel is down: the next connection, however it starts, gets a fresh timer. */
    fun markDisconnected() {
        prefs.edit().remove("since").apply()
    }
}
