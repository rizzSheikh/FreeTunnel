package com.droid.freetunnel.feature.onboarding.viewmodel

sealed interface OnboardingUiEvent {
    data object Accept : OnboardingUiEvent
}
