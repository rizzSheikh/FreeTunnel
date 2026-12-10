package com.droid.freetunnel.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

class ServerRepository(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build(),
) {
    @Volatile private var cache: List<Server> = emptyList()
    @Volatile var lastUpdatedMillis: Long = 0L
        private set

    /** Fetches the list, sorted best first (low ping, then high score). */
    suspend fun servers(forceRefresh: Boolean = false): List<Server> {
        if (!forceRefresh && cache.isNotEmpty()) return cache
        val csv = withContext(Dispatchers.IO) { download() }
        val parsed = VpnGateCsvParser.parse(csv)
            .sortedWith(compareBy<Server> { it.pingMs ?: Int.MAX_VALUE }.thenByDescending { it.score })
        if (parsed.isEmpty()) throw IOException("VPN Gate returned no usable servers")
        cache = parsed
        lastUpdatedMillis = System.currentTimeMillis()
        return parsed
    }

    fun fastest(): Server? = cache.firstOrNull()

    private fun download(): String {
        val req = Request.Builder()
            .url(API_URL)
            .header("User-Agent", "FreeTunnel-Android/0.1 (+https://github.com/FreeTunnel)")
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) throw IOException("HTTP ${resp.code}")
            return resp.body?.string() ?: throw IOException("Empty body")
        }
    }

    companion object {
        const val API_URL = "http://www.vpngate.net/api/iphone/"
    }
}
