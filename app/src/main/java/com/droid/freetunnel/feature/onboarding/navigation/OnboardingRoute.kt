package com.droid.freetunnel.feature.onboarding.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.droid.freetunnel.feature.onboarding.ui.OnboardingScreen
import com.droid.freetunnel.feature.onboarding.viewmodel.OnboardingViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun OnboardingRoute(onAccepted: () -> Unit, viewModel: OnboardingViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.accepted) { if (state.accepted) onAccepted() }
    OnboardingScreen(viewModel::onEvent)
}
