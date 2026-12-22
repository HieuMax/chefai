package com.chefai.cooking.di.repository

import com.chefai.cooking.data.repository.onboarding.OnboardingRepositoryImpl
import com.chefai.cooking.data.repository.recipe.RecipeRepositoryImpl
import com.chefai.cooking.domain.repository.onboarding.OnboardingRepository
import com.chefai.cooking.domain.repository.recipe.RecipeRepository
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
}
