package com.chefai.cooking.domain.usecase.home

import com.chefai.cooking.domain.model.home.HomeRecipes
import com.chefai.cooking.domain.model.recipe.RecipeDietRules
import com.chefai.cooking.domain.repository.onboarding.OnboardingRepository
import com.chefai.cooking.domain.repository.recipe.RecipeRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Loads Home's featured and recommended recipes. Recommendations are filtered by the dietary
 * preferences saved during onboarding ([RecipeDietRules]); featured recipes are shown to everyone.
 */
class GetHomeContent @Inject constructor(
    private val recipeRepository: RecipeRepository,
    private val onboardingRepository: OnboardingRepository,
) {
    suspend operator fun invoke(): Result<HomeRecipes> {
        val featured = recipeRepository.getFeaturedRecipes().getOrElse { return Result.failure(it) }
        val recommended = recipeRepository.getRecommendedRecipes().getOrElse { return Result.failure(it) }
        val diets = onboardingRepository.observeOnboardingState().first().preferences.dietaryPreferences
        return Result.success(
            HomeRecipes(
                featured = featured,
                recommended = RecipeDietRules.filter(recommended, diets),
            ),
        )
    }
}
