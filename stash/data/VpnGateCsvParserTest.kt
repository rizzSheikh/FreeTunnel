package com.droid.freetunnel.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Base64

class VpnGateCsvParserTest {

    private val ovpn = "client\ndev tun\nproto udp\nremote 219.100.37.178 1195\ncipher AES-128-CBC\n"
    private val b64 = Base64.getEncoder().encodeToString(ovpn.toByteArray())

    private val csv = """
        *vpn_servers
        #HostName,IP,Score,Ping,Speed,CountryLong,CountryShort,NumVpnSessions,Uptime,TotalUsers,TotalTraffic,LogType,Operator,Message,OpenVPN_ConfigData_Base64
        public-vpn-198,219.100.37.178,1234567,22,700000000,Japan,JP,61,1468800000,8713240,9384380000000,2weeks,"Daiyuu Nobori, Japan. Academic Use Only.",,$b64
        vpn482193,1.2.3.4,99,-,1000,Korea Republic of,KR,3,1,1,1,2weeks,someone,,$b64
        broken,row
        *
    """.trimIndent()

    @Test fun parsesRowsAndSkipsJunk() {
        val servers = VpnGateCsvParser.parse(csv)
        assertEquals(2, servers.size)
        val jp = servers[0]
        assertEquals("public-vpn-198", jp.hostName)
        assertEquals("JP", jp.countryShort)
        assertEquals(22, jp.pingMs)
        assertEquals("2weeks", jp.logType)
        assertTrue(jp.isUdp)
        assertEquals(ovpn, jp.openVpnConfig)
    }

    @Test fun commaInOperatorDoesNotShiftConfig() {
        assertEquals(ovpn, VpnGateCsvParser.parse(csv)[0].openVpnConfig)
    }

    @Test fun unknownPingIsNull() {
        assertNull(VpnGateCsvParser.parse(csv)[1].pingMs)
    }
}
