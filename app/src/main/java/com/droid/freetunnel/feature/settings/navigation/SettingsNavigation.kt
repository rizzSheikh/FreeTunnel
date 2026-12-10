package com.droid.freetunnel.feature.settings.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

@Serializable
data object SettingsDestination

fun NavController.navigateToSettings(options: NavOptions? = null) = navigate(SettingsDestination, options)

fun NavGraphBuilder.settingsDestination() {
    composable<SettingsDestination> { SettingsRoute() }
}
