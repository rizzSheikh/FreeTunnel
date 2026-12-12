package com.droid.freetunnel.core.vpn

import com.droid.freetunnel.provider.Server
import org.junit.Assert.assertEquals
import org.junit.Test

class VpnCommandsTest {
    private val japan = Server("host", "1.2.3.4", 10, "Japan", "JP", "config")

    private fun connect(server: Server?, consentNeeded: Boolean = false, active: Boolean = false) =
        decide(VpnCommand.CONNECT, active, server) { consentNeeded }

    @Test
    fun connectsToTheLastServer() = assertEquals(VpnDecision.Connect(japan), connect(japan))

    @Test
    fun noSavedServerOpensTheApp() {
        assertEquals(VpnDecision.OpenApp, connect(null))
        assertEquals(VpnDecision.OpenApp, connect(japan.copy(openVpnConfig = "")))
    }

    @Test
    fun missingConsentOpensTheApp() = assertEquals(VpnDecision.OpenApp, connect(japan, consentNeeded = true))

    @Test
    fun connectWhileActiveLeavesTheTunnelAlone() =
        assertEquals(VpnDecision.Nothing, connect(japan, active = true))

    @Test
    fun disconnectNeverAsksForConsent() = assertEquals(
        VpnDecision.Disconnect,
        decide(VpnCommand.DISCONNECT, false, null) { error("prepare() must not be called") },
    )
}
