package com.droid.freetunnel.data

import java.util.Base64

/**
 * Parses the CSV served by http://www.vpngate.net/api/iphone/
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
object VpnGateCsvParser {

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
            hostName = cols[0],
            ip = cols[1],
            score = cols[2].toLongOrNull() ?: 0,
            pingMs = cols[3].toIntOrNull(),
            speedBps = cols[4].toLongOrNull() ?: 0,
            countryLong = cols[5],
            countryShort = cols[6],
            sessions = cols[7].toIntOrNull() ?: 0,
            logType = cols[11],
            openVpnConfig = config,
        )
    }

    private fun decode(b64: String): String? = try {
        String(Base64.getMimeDecoder().decode(b64.trim()), Charsets.UTF_8)
    } catch (e: IllegalArgumentException) {
        null
    }
}
