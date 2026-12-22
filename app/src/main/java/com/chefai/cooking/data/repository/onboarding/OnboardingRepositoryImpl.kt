package com.chefai.cooking.data.repository.onboarding

import com.chefai.cooking.data.source.local.onboarding.OnboardingLocalDataSource
import com.chefai.cooking.domain.model.onboarding.OnboardingPreferences
import com.chefai.cooking.domain.model.onboarding.OnboardingState
import com.chefai.cooking.domain.repository.onboarding.OnboardingPersistenceException
import com.chefai.cooking.domain.repository.onboarding.OnboardingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

class OnboardingRepositoryImpl @Inject constructor(
    private val localDataSource: OnboardingLocalDataSource,
) : OnboardingRepository {

    override fun observeOnboardingState(): Flow<OnboardingState> =
        localDataSource.stored.map { it.toDomain() }

    override suspend fun completeOnboarding(preferences: OnboardingPreferences): Result<Unit> =
        try {
            localDataSource.save(preferences.toStored(completed = true))
            Result.success(Unit)
        } catch (error: IOException) {
            Result.failure(OnboardingPersistenceException(error))
        }
}
