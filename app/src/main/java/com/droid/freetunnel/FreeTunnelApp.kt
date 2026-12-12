package com.droid.freetunnel

import com.droid.freetunnel.core.notification.VpnNotificationHook
import com.droid.freetunnel.di.appModule
import de.blinkt.openvpn.core.ICSOpenVPNApplication
import de.blinkt.openvpn.core.NotificationHook
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

/** The superclass sets up the VPN engine: notification channels and the status relay from its process. */
class FreeTunnelApp : ICSOpenVPNApplication() {
    override fun onCreate() {
        super.onCreate()
        val koin = startKoin {
            androidContext(this@FreeTunnelApp)
            modules(appModule)
        }.koin
        // Only the ":openvpn" process calls it; elsewhere it stays idle.
        NotificationHook.INSTALLED[0] = koin.get<VpnNotificationHook>()
    }
}
