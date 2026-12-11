package com.droid.freetunnel.provider

/** One VPN server, whichever provider it came from. */
data class Server(
    /** Host name shown in the UI. */
    val host: String,
    val ip: String,
    /** Ping in ms, or null when unknown. */
    val pingMs: Int?,
    val countryName: String,
    /** Two-letter country code. */
    val countryCode: String,
    /** Full OpenVPN .ovpn config. */
    val openVpnConfig: String,
)
