package com.droid.freetunnel.provider.vpngate

import com.droid.freetunnel.provider.Server
import java.util.Base64

/**
 * Parses the CSV served by https://www.vpngate.net/api/iphone/
 *
 * Format:
 *   *vpn_servers
 *   #HostName,IP,Score,Ping,Speed,CountryLong,CountryShort,NumVpnSessions,Uptime,
 *    TotalUsers,TotalTraffic,LogType,Operator,Message,OpenVPN_ConfigData_Base64
 *   ...rows...
 *   *
 *
 * Operator/Message are free text and may contain commas, so we read the fixed
 * columns from the left and the Base64 config from the far right.
 *
 * Pure Kotlin, no Android dependencies, so it is unit-testable on the JVM.
 */
internal object VpnGateCsvParser {

    fun parse(csv: String): List<Server> =
        csv.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("*") && !it.startsWith("#") }
            .mapNotNull(::parseRow)
            .toList()

    private fun parseRow(line: String): Server? {
        val cols = line.split(',')
        if (cols.size < 15) return null
        val config = decode(cols.last()) ?: return null
        if (!config.contains("remote ")) return null

        return Server(
            // VPN Gate host names resolve under opengw.net.
            host = "${cols[0]}.opengw.net",
            ip = cols[1],
            pingMs = cols[3].toIntOrNull(),
            countryName = cols[5],
            countryCode = cols[6],
            openVpnConfig = config,
        )
    }

    private fun decode(b64: String): String? = try {
        String(Base64.getMimeDecoder().decode(b64.trim()), Charsets.UTF_8)
    } catch (e: IllegalArgumentException) {
        null
    }
}
