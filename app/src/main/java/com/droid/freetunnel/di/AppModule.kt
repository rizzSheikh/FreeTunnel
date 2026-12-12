package com.droid.freetunnel.di

import com.droid.freetunnel.core.datastore.AppPreferences
import com.droid.freetunnel.core.model.SelectedServerStore
import com.droid.freetunnel.core.notification.AppNotifier
import com.droid.freetunnel.core.notification.VpnNotificationHook
import com.droid.freetunnel.core.servers.CachingServerRepository
import com.droid.freetunnel.core.servers.ServerRepository
import com.droid.freetunnel.core.vpn.OpenVpnController
import com.droid.freetunnel.core.vpn.VpnCommands
import com.droid.freetunnel.core.vpn.VpnController
import com.droid.freetunnel.core.widget.WidgetStateStore
import com.droid.freetunnel.feature.home.homeModule
import com.droid.freetunnel.feature.onboarding.onboardingModule
import com.droid.freetunnel.feature.servers.serversModule
import com.droid.freetunnel.feature.settings.settingsModule
import com.droid.freetunnel.provider.ServerProvider
import com.droid.freetunnel.provider.vpngate.VpnGateServerProvider
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

private val coreModule = module {
    singleOf(::AppPreferences)
    singleOf(::SelectedServerStore)
    singleOf(::OpenVpnController) bind VpnController::class
    singleOf(::AppNotifier)
    singleOf(::VpnCommands)
    singleOf(::WidgetStateStore)
    singleOf(::VpnNotificationHook)
}

private val serverModule = module {
    single {
        HttpClient(Android) {
            engine {
                connectTimeout = 15_000
                socketTimeout = 30_000
            }
        }
    }
    // To change where servers come from, change this binding.
    singleOf(::VpnGateServerProvider) bind ServerProvider::class
    singleOf(::CachingServerRepository) bind ServerRepository::class
}

val appModule = module {
    includes(coreModule, serverModule, onboardingModule, homeModule, serversModule, settingsModule)
}
