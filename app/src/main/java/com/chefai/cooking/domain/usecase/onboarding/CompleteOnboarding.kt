package com.chefai.cooking.domain.usecase.onboarding

import com.chefai.cooking.domain.model.onboarding.OnboardingPreferences
import com.chefai.cooking.domain.repository.onboarding.OnboardingRepository
import javax.inject.Inject

/**
 * Saves the selected preferences and marks onboarding as completed, in one write.
 *
 * The spec's separate SaveOnboardingPreferences use case is folded in here: F01 never saves
 * preferences without completing, and a single write keeps the two from diverging. Preference
 * editing (F14) can add its own use case when it needs one.
 */
class CompleteOnboarding @Inject constructor(
    private val onboardingRepository: OnboardingRepository,
) {
    suspend operator fun invoke(preferences: OnboardingPreferences): Result<Unit> =
        onboardingRepository.completeOnboarding(preferences)
}
