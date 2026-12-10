package com.droid.freetunnel.feature.onboarding.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.droid.freetunnel.core.datastore.AppPreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class OnboardingViewModel(private val preferences: AppPreferences) : ViewModel() {

    val state = preferences.onboardingAccepted
        .map { OnboardingUiState(accepted = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OnboardingUiState(preferences.onboardingAccepted.value))

    fun onEvent(event: OnboardingUiEvent) {
        when (event) {
            OnboardingUiEvent.Accept -> preferences.acceptOnboarding()
        }
    }
}
