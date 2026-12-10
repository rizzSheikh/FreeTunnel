package com.droid.freetunnel.feature.servers.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

@Serializable
data object ServersDestination

fun NavController.navigateToServers(options: NavOptions? = null) = navigate(ServersDestination, options)

fun NavGraphBuilder.serversDestination(onServerSelected: () -> Unit) {
    composable<ServersDestination> { ServersRoute(onServerSelected) }
}
