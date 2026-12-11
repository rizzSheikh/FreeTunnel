package com.droid.freetunnel.feature.settings.viewmodel

/** All of these open another app or a system page, so the Route handles them. */
sealed interface SettingsUiEvent {
    data object OpenVpnSettings : SettingsUiEvent
    data object OpenPrivacy : SettingsUiEvent
    data object OpenSourceCode : SettingsUiEvent
    data object OpenServerSource : SettingsUiEvent
}
