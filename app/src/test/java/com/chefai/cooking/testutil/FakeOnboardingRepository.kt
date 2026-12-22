package com.chefai.cooking.testutil

import com.chefai.cooking.domain.model.onboarding.OnboardingPreferences
import com.chefai.cooking.domain.model.onboarding.OnboardingState
import com.chefai.cooking.domain.repository.onboarding.OnboardingPersistenceException
import com.chefai.cooking.domain.repository.onboarding.OnboardingRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import java.io.IOException

class FakeOnboardingRepository(initial: OnboardingState = OnboardingState()) : OnboardingRepository {

    val state = MutableStateFlow(initial)
    val completeCalls = mutableListOf<OnboardingPreferences>()
    var failNextComplete = false

    /** When set, completeOnboarding suspends until it is completed (to test in-flight behavior). */
    var completeGate: CompletableDeferred<Unit>? = null

    /** When set, observing throws (to test unexpected startup errors). */
    var observeError: Throwable? = null

    override fun observeOnboardingState(): Flow<OnboardingState> {
        observeError?.let { throw it }
        return state
    }

    override suspend fun completeOnboarding(preferences: OnboardingPreferences): Result<Unit> {
        completeCalls += preferences
        completeGate?.await()
        if (failNextComplete) {
            failNextComplete = false
            return Result.failure(OnboardingPersistenceException(IOException("disk full")))
        }
        state.value = OnboardingState(isCompleted = true, preferences = preferences)
        return Result.success(Unit)
    }
}
