package com.chefai.cooking.domain.repository.onboarding

import com.chefai.cooking.domain.model.onboarding.OnboardingPreferences
import com.chefai.cooking.domain.model.onboarding.OnboardingState
import kotlinx.coroutines.flow.Flow

interface OnboardingRepository {

    /** Persisted onboarding state. Emits defaults (not completed, empty preferences) when nothing is stored. */
    fun observeOnboardingState(): Flow<OnboardingState>

    /**
     * Persists [preferences] and the completion flag in a single atomic write, so completion is never
     * stored without its preferences. Returns a failure when local storage cannot be written.
     */
    suspend fun completeOnboarding(preferences: OnboardingPreferences): Result<Unit>
}

/** Local storage could not be read or written. */
class OnboardingPersistenceException(cause: Throwable) : Exception(cause)
