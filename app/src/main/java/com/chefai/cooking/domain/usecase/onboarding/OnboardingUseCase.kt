package com.chefai.cooking.domain.usecase.onboarding

import javax.inject.Inject

data class OnboardingUseCase @Inject constructor(
    val observeOnboardingState: ObserveOnboardingState,
    val completeOnboarding: CompleteOnboarding,
)
