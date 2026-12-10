package com.droid.freetunnel.core.datastore

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("freetunnel", Context.MODE_PRIVATE)
    private val _onboardingAccepted = MutableStateFlow(prefs.getBoolean(KEY_ACCEPTED, false))
    val onboardingAccepted: StateFlow<Boolean> = _onboardingAccepted.asStateFlow()

    fun acceptOnboarding() {
        prefs.edit().putBoolean(KEY_ACCEPTED, true).apply()
        _onboardingAccepted.value = true
    }

    private companion object {
        const val KEY_ACCEPTED = "intro_accepted"
    }
}
