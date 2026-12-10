package com.droid.freetunnel

import android.app.Application
import com.droid.freetunnel.data.ServerRepository
import com.droid.freetunnel.vpn.VpnController

/** Tiny manual DI container — no framework needed at this size. */
class FreeTunnelApp : Application() {
    val repository by lazy { ServerRepository() }
    val vpn by lazy { VpnController(this) }
}
