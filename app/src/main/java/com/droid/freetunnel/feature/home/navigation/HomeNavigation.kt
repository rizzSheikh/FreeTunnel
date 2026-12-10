package com.droid.freetunnel.feature.home.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

@Serializable
data object HomeDestination

fun NavController.navigateToHome(options: NavOptions? = null) = navigate(HomeDestination, options)

fun NavGraphBuilder.homeDestination(onPickServer: () -> Unit) {
    composable<HomeDestination> { HomeRoute(onPickServer) }
}
