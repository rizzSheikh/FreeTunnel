package com.droid.freetunnel.data

/** One public relay server from the VPN Gate list. */
data class Server(
    val hostName: String,
    val ip: String,
    val score: Long,
    /** Ping in ms as reported by VPN Gate, or null when unknown. */
    val pingMs: Int?,
    /** Line speed in bits per second. */
    val speedBps: Long,
    val countryLong: String,
    val countryShort: String,
    val sessions: Int,
    /** Logging policy reported by the operator, e.g. "2weeks". */
    val logType: String,
    /** Full OpenVPN .ovpn config, already Base64-decoded. */
    val openVpnConfig: String,
) {
    /** DDNS name shown in the UI (VPN Gate names resolve under opengw.net). */
    val displayHost: String get() = "$hostName.opengw.net"

    /** True when the config uses UDP, which is usually faster than TCP 443. */
    val isUdp: Boolean get() = PROTO_UDP.containsMatchIn(openVpnConfig)

    private companion object {
        val PROTO_UDP = Regex("""(?m)^\s*proto\s+udp""")
    }
}
