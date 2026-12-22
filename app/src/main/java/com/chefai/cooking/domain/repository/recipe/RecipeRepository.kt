package com.chefai.cooking.domain.repository.recipe

import com.chefai.cooking.domain.model.recipe.Recipe

interface RecipeRepository {

    /** Recipes highlighted on Home. Returns a failure wrapping [RecipeLoadException] when unavailable. */
    suspend fun getFeaturedRecipes(): Result<List<Recipe>>

    /** Recipes for "Recommended for You", before any user-specific filtering. */
    suspend fun getRecommendedRecipes(): Result<List<Recipe>>
}

/** Recipe content could not be loaded from its source. */
class RecipeLoadException(cause: Throwable) : Exception(cause)
