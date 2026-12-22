package com.chefai.cooking.di.repository

import com.chefai.cooking.data.repository.account.AuthRepositoryImpl
import com.chefai.cooking.data.repository.ai.AiChefRepositoryImpl
import com.chefai.cooking.data.repository.analytics.FirebaseAnalyticsTracker
import com.chefai.cooking.data.repository.config.FirebaseRemoteSettings
import com.chefai.cooking.data.repository.favorite.FavoriteRepositoryImpl
import com.chefai.cooking.data.repository.monetization.RewardRepositoryImpl
import com.chefai.cooking.data.repository.monetization.SubscriptionRepositoryImpl
import com.chefai.cooking.data.repository.monetization.UsageRepositoryImpl
import com.chefai.cooking.data.repository.onboarding.OnboardingRepositoryImpl
import com.chefai.cooking.data.repository.recipe.RecipeDetailsRepositoryImpl
import com.chefai.cooking.data.repository.recipe.RecipeRepositoryImpl
import com.chefai.cooking.data.repository.sync.SyncRepositoryImpl
import com.chefai.cooking.domain.repository.account.AuthRepository
import com.chefai.cooking.domain.repository.ai.AiChefRepository
import com.chefai.cooking.domain.repository.analytics.AnalyticsTracker
import com.chefai.cooking.domain.repository.config.RemoteSettings
import com.chefai.cooking.domain.repository.favorite.FavoriteRepository
import com.chefai.cooking.domain.repository.monetization.RewardRepository
import com.chefai.cooking.domain.repository.monetization.SubscriptionRepository
import com.chefai.cooking.domain.repository.monetization.UsageRepository
import com.chefai.cooking.domain.repository.onboarding.OnboardingRepository
import com.chefai.cooking.domain.repository.recipe.RecipeDetailsRepository
import com.chefai.cooking.domain.repository.recipe.RecipeRepository
import com.chefai.cooking.domain.repository.sync.SyncRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {

    @Binds
    @Singleton
    fun bindOnboardingRepository(onboardingRepositoryImpl: OnboardingRepositoryImpl): OnboardingRepository

    @Binds
    @Singleton
    fun bindRecipeRepository(recipeRepositoryImpl: RecipeRepositoryImpl): RecipeRepository

    @Binds
    @Singleton
    fun bindAiChefRepository(impl: AiChefRepositoryImpl): AiChefRepository

    @Binds
    @Singleton
    fun bindRecipeDetailsRepository(impl: RecipeDetailsRepositoryImpl): RecipeDetailsRepository

    @Binds
    @Singleton
    fun bindFavoriteRepository(impl: FavoriteRepositoryImpl): FavoriteRepository

    @Binds
    @Singleton
    fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    fun bindUsageRepository(impl: UsageRepositoryImpl): UsageRepository

    @Binds
    @Singleton
    fun bindSubscriptionRepository(impl: SubscriptionRepositoryImpl): SubscriptionRepository

    @Binds
    @Singleton
    fun bindRewardRepository(impl: RewardRepositoryImpl): RewardRepository

    @Binds
    @Singleton
    fun bindSyncRepository(impl: SyncRepositoryImpl): SyncRepository

    @Binds
    @Singleton
    fun bindRemoteSettings(impl: FirebaseRemoteSettings): RemoteSettings

    @Binds
    @Singleton
    fun bindAnalyticsTracker(impl: FirebaseAnalyticsTracker): AnalyticsTracker
}
