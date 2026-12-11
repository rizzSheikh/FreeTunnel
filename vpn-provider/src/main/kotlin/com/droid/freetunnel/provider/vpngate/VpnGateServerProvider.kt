package com.droid.freetunnel.provider.vpngate

import com.droid.freetunnel.provider.Server
import com.droid.freetunnel.provider.ServerProvider
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import java.io.IOException

/** Servers of the VPN Gate academic project (University of Tsukuba). */
class VpnGateServerProvider(private val client: HttpClient) : ServerProvider {

    override suspend fun fetchServers(): List<Server> {
        val response = client.get(API_URL) { header(HttpHeaders.UserAgent, "FreeTunnel-Android") }
        if (!response.status.isSuccess()) throw IOException("HTTP ${response.status.value}")
        val csv = response.bodyAsText()
        // A captive portal answers 200 with HTML; don't report that as "no servers".
        if (!csv.startsWith(HEADER)) throw IOException("Unexpected response from the server list")
        return VpnGateCsvParser.parse(csv)
    }

    private companion object {
        const val API_URL = "https://www.vpngate.net/api/iphone/"
        const val HEADER = "*vpn_servers"
    }
}
