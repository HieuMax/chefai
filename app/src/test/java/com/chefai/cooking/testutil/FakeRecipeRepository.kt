package com.chefai.cooking.testutil

import com.chefai.cooking.domain.model.onboarding.DietaryPreference
import com.chefai.cooking.domain.model.recipe.Recipe
import com.chefai.cooking.domain.model.recipe.RecipeCategory
import com.chefai.cooking.domain.model.recipe.RecipeCategoryPreview
import com.chefai.cooking.domain.model.recipe.RecipeTag
import com.chefai.cooking.domain.repository.recipe.RecipeLoadException
import com.chefai.cooking.domain.repository.recipe.RecipeRepository
import kotlinx.coroutines.CompletableDeferred
import java.io.IOException

class FakeRecipeRepository(
    var featured: List<Recipe> = emptyList(),
    var recommended: List<Recipe> = emptyList(),
    var all: List<Recipe> = emptyList(),
    var categories: List<RecipeCategoryPreview> = emptyList(),
) : RecipeRepository {

    /** Home: the next featured load fails. */
    var failNext = false
    var loadCount = 0

    /** Discover: the next catalog / categories load fails. */
    var failNextAll = false
    var failNextCategories = false
    var allLoadCount = 0
    var categoriesLoadCount = 0

    /** When set, loading suspends until it is completed (to test in-flight behavior). */
    var gate: CompletableDeferred<Unit>? = null

    override suspend fun getFeaturedRecipes(): Result<List<Recipe>> {
        loadCount++
        gate?.await()
        if (failNext) {
            failNext = false
            return failure()
        }
        return Result.success(featured)
    }

    override suspend fun getRecommendedRecipes(): Result<List<Recipe>> = Result.success(recommended)

    override suspend fun getAllRecipes(): Result<List<Recipe>> {
        allLoadCount++
        gate?.await()
        if (failNextAll) {
            failNextAll = false
            return failure()
        }
        return Result.success(all)
    }

    override suspend fun getCategories(): Result<List<RecipeCategoryPreview>> {
        categoriesLoadCount++
        gate?.await()
        if (failNextCategories) {
            failNextCategories = false
            return failure()
        }
        return Result.success(categories)
    }

    private fun <T> failure(): Result<T> = Result.failure(RecipeLoadException(IOException("offline")))
}

fun recipe(id: String, vararg diets: DietaryPreference) =
    Recipe(id = id, name = "Recipe $id", suitableDiets = diets.toSet())

fun discoverRecipe(
    id: String,
    minutes: Int? = null,
    categories: Set<RecipeCategory> = emptySet(),
    tags: Set<RecipeTag> = emptySet(),
) = Recipe(id = id, name = "Recipe $id", preparationTimeMinutes = minutes, categories = categories, tags = tags)
