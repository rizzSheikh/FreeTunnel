package com.droid.freetunnel.feature.onboarding

import com.droid.freetunnel.feature.onboarding.viewmodel.OnboardingViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val onboardingModule = module {
    viewModelOf(::OnboardingViewModel)
}
