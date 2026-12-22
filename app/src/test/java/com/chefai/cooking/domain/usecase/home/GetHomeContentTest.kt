package com.chefai.cooking.domain.usecase.home

import com.chefai.cooking.domain.model.onboarding.DietaryPreference
import com.chefai.cooking.domain.model.onboarding.DietaryPreference.VEGAN
import com.chefai.cooking.domain.model.onboarding.DietaryPreference.VEGETARIAN
import com.chefai.cooking.domain.model.onboarding.OnboardingPreferences
import com.chefai.cooking.domain.model.onboarding.OnboardingState
import com.chefai.cooking.domain.repository.recipe.RecipeLoadException
import com.chefai.cooking.testutil.FakeOnboardingRepository
import com.chefai.cooking.testutil.FakeRecipeRepository
import com.chefai.cooking.testutil.recipe
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetHomeContentTest {

    private val meat = recipe("meat")
    private val veggie = recipe("veggie", VEGETARIAN)
    private val veganDish = recipe("vegan", VEGAN, VEGETARIAN)

    private fun useCase(recipes: FakeRecipeRepository, diets: Set<DietaryPreference> = emptySet()) =
        GetHomeContent(
            recipes,
            FakeOnboardingRepository(OnboardingState(isCompleted = true, preferences = OnboardingPreferences(dietaryPreferences = diets))),
        )

    @Test
    fun withoutDiets_returnsBothListsUnchanged() = runTest {
        val result = useCase(FakeRecipeRepository(featured = listOf(meat), recommended = listOf(meat, veggie))).invoke()
        assertEquals(listOf(meat), result.getOrThrow().featured)
        assertEquals(listOf(meat, veggie), result.getOrThrow().recommended)
    }

    @Test
    fun filtersRecommendedByDiet_butNotFeatured() = runTest {
        val result = useCase(
            FakeRecipeRepository(featured = listOf(meat), recommended = listOf(meat, veggie, veganDish)),
            diets = setOf(VEGETARIAN),
        ).invoke().getOrThrow()
        assertEquals(listOf(meat), result.featured)
        assertEquals(listOf(veggie, veganDish), result.recommended)
    }

    @Test
    fun repositoryFailure_isReturned() = runTest {
        val result = useCase(FakeRecipeRepository().apply { failNext = true }).invoke()
        assertTrue(result.exceptionOrNull() is RecipeLoadException)
    }
}
