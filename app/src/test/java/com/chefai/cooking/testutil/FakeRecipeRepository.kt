package com.chefai.cooking.testutil

import com.chefai.cooking.domain.model.onboarding.DietaryPreference
import com.chefai.cooking.domain.model.recipe.Recipe
import com.chefai.cooking.domain.repository.recipe.RecipeLoadException
import com.chefai.cooking.domain.repository.recipe.RecipeRepository
import kotlinx.coroutines.CompletableDeferred
import java.io.IOException

class FakeRecipeRepository(
    var featured: List<Recipe> = emptyList(),
    var recommended: List<Recipe> = emptyList(),
) : RecipeRepository {

    var failNext = false
    var loadCount = 0

    /** When set, loading suspends until it is completed (to test in-flight behavior). */
    var gate: CompletableDeferred<Unit>? = null

    override suspend fun getFeaturedRecipes(): Result<List<Recipe>> {
        loadCount++
        gate?.await()
        if (failNext) {
            failNext = false
            return Result.failure(RecipeLoadException(IOException("offline")))
        }
        return Result.success(featured)
    }

    override suspend fun getRecommendedRecipes(): Result<List<Recipe>> = Result.success(recommended)
}

fun recipe(id: String, vararg diets: DietaryPreference) =
    Recipe(id = id, name = "Recipe $id", suitableDiets = diets.toSet())
