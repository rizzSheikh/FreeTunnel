package com.droid.freetunnel.core.model

data class Server(
    val hostName: String,
    val ip: String,
    val pingMs: Int?,
    val countryLong: String,
    val countryShort: String,
) {
    val displayHost: String get() = "$hostName.opengw.net"
}

// shortcut: hardcoded servers for the static UI, replace with stash/data when wiring real data.
val sampleServers = listOf(
    Server("vpn-jp-01", "203.0.113.10", 24, "Japan", "JP"),
    Server("vpn-kr-02", "203.0.113.27", 58, "Korea", "KR"),
    Server("vpn-th-03", "198.51.100.8", 96, "Thailand", "TH"),
    Server("vpn-us-04", "198.51.100.44", 142, "United States", "US"),
    Server("vpn-ru-05", "192.0.2.15", 230, "Russia", "RU"),
    Server("vpn-vn-06", "192.0.2.63", null, "Vietnam", "VN"),
)
