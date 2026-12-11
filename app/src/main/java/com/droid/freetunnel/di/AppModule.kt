package com.droid.freetunnel.di

import com.droid.freetunnel.core.datastore.AppPreferences
import com.droid.freetunnel.core.model.SelectedServerStore
import com.droid.freetunnel.core.servers.CachingServerRepository
import com.droid.freetunnel.core.servers.ServerRepository
import com.droid.freetunnel.core.vpn.OpenVpnController
import com.droid.freetunnel.core.vpn.VpnController
import com.droid.freetunnel.feature.home.homeModule
import com.droid.freetunnel.feature.onboarding.onboardingModule
import com.droid.freetunnel.feature.servers.serversModule
import com.droid.freetunnel.feature.settings.settingsModule
import com.droid.freetunnel.provider.ServerProvider
import com.droid.freetunnel.provider.vpngate.VpnGateServerProvider
import okhttp3.OkHttpClient
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import java.util.concurrent.TimeUnit

private val coreModule = module {
    singleOf(::AppPreferences)
    singleOf(::SelectedServerStore)
    singleOf(::OpenVpnController) bind VpnController::class
}

private val serverModule = module {
    single {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }
    // To change where servers come from, change this binding.
    singleOf(::VpnGateServerProvider) bind ServerProvider::class
    singleOf(::CachingServerRepository) bind ServerRepository::class
}

val appModule = module {
    includes(coreModule, serverModule, onboardingModule, homeModule, serversModule, settingsModule)
}
