package com.droid.freetunnel.provider.vpngate

import com.droid.freetunnel.provider.Server
import com.droid.freetunnel.provider.ServerProvider
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

/** Servers of the VPN Gate academic project (University of Tsukuba). */
class VpnGateServerProvider(private val client: OkHttpClient) : ServerProvider {

    // shortcut: cancelling the caller doesn't cancel the HTTP call (it ends at the client's timeouts);
    // switch to suspendCancellableCoroutine if this module ever depends on kotlinx-coroutines.
    override suspend fun fetchServers(): List<Server> = suspendCoroutine { continuation ->
        val request = Request.Builder()
            .url(API_URL)
            .header("User-Agent", "FreeTunnel-Android")
            .build()
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) = continuation.resumeWithException(e)

            override fun onResponse(call: Call, response: Response) {
                val servers = try {
                    response.use(::read)
                } catch (e: IOException) {
                    return continuation.resumeWithException(e)
                }
                continuation.resume(servers)
            }
        })
    }

    private fun read(response: Response): List<Server> {
        if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
        val csv = response.body?.string().orEmpty()
        // A captive portal answers 200 with HTML; don't report that as "no servers".
        if (!csv.startsWith(HEADER)) throw IOException("Unexpected response from the server list")
        return VpnGateCsvParser.parse(csv)
    }

    private companion object {
        const val API_URL = "https://www.vpngate.net/api/iphone/"
        const val HEADER = "*vpn_servers"
    }
}
