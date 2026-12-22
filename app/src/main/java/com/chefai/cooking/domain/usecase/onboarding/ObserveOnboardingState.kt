package com.chefai.cooking.domain.usecase.onboarding

import com.chefai.cooking.domain.model.onboarding.OnboardingState
import com.chefai.cooking.domain.repository.onboarding.OnboardingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Persisted onboarding state; used by startup routing to choose Onboarding or Home. */
class ObserveOnboardingState @Inject constructor(
    private val onboardingRepository: OnboardingRepository,
) {
    operator fun invoke(): Flow<OnboardingState> = onboardingRepository.observeOnboardingState()
}
