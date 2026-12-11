package com.droid.freetunnel.provider.vpngate

import kotlinx.coroutines.test.runTest
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.util.Base64

class VpnGateServerProviderTest {

    private val config = Base64.getEncoder().encodeToString("client\nremote 192.0.2.1 1194\n".toByteArray())
    private val header = "*vpn_servers\n#HostName,IP,Score,Ping,Speed,CountryLong,CountryShort," +
        "NumVpnSessions,Uptime,TotalUsers,TotalTraffic,LogType,Operator,Message,OpenVPN_ConfigData_Base64\n"

    /** Answers every request from memory, so no test touches the network. */
    private fun provider(code: Int, body: String) = VpnGateServerProvider(
        OkHttpClient.Builder().addInterceptor(
            Interceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(code)
                    .message("")
                    .body(body.toResponseBody())
                    .build()
            },
        ).build(),
    )

    private suspend fun failureOf(provider: VpnGateServerProvider): Throwable? =
        runCatching { provider.fetchServers() }.exceptionOrNull()

    @Test fun success() = runTest {
        val row = "vpn1,192.0.2.1,1,22,1,Japan,JP,1,1,1,1,2weeks,op,,$config\n*\n"
        val servers = provider(200, header + row).fetchServers()
        assertEquals(listOf("vpn1.opengw.net"), servers.map { it.host })
    }

    @Test fun httpErrorFails() = runTest {
        val failure = failureOf(provider(500, "oops"))
        assertTrue(failure is IOException)
        assertEquals("HTTP 500", failure?.message)
    }

    @Test fun emptyListIsNotAFailure() = runTest {
        assertEquals(0, provider(200, "$header*\n").fetchServers().size)
    }

    @Test fun pageThatIsNotTheListFails() = runTest {
        assertTrue(failureOf(provider(200, "<html>Sign in to Wi-Fi</html>")) is IOException)
    }

    @Test fun networkErrorFails() = runTest {
        val offline = OkHttpClient.Builder()
            .addInterceptor(Interceptor { throw IOException("offline") })
            .build()
        assertEquals("offline", failureOf(VpnGateServerProvider(offline))?.message)
    }
}
