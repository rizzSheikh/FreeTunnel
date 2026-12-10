package com.droid.freetunnel.di

import com.droid.freetunnel.core.datastore.AppPreferences
import com.droid.freetunnel.core.model.SelectedServerStore
import com.droid.freetunnel.feature.home.homeModule
import com.droid.freetunnel.feature.onboarding.onboardingModule
import com.droid.freetunnel.feature.servers.serversModule
import com.droid.freetunnel.feature.settings.settingsModule
import com.droid.freetunnel.vpn.VpnController
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

private val coreModule = module {
    singleOf(::AppPreferences)
    singleOf(::SelectedServerStore)
    singleOf(::VpnController)
}

val appModule = module {
    includes(coreModule, onboardingModule, homeModule, serversModule, settingsModule)
}
