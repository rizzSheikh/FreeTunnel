package com.droid.freetunnel.feature.onboarding.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

@Serializable
data object OnboardingDestination

fun NavController.navigateToOnboarding(options: NavOptions? = null) = navigate(OnboardingDestination, options)

fun NavGraphBuilder.onboardingDestination(onAccepted: () -> Unit) {
    composable<OnboardingDestination> { OnboardingRoute(onAccepted) }
}
