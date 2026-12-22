package com.chefai.cooking.domain.repository.recipe

import com.chefai.cooking.domain.model.recipe.Recipe
import com.chefai.cooking.domain.model.recipe.RecipeCategoryPreview

interface RecipeRepository {

    /** Recipes highlighted on Home. Returns a failure wrapping [RecipeLoadException] when unavailable. */
    suspend fun getFeaturedRecipes(): Result<List<Recipe>>

    /** Recipes for "Recommended for You", before any user-specific filtering. */
    suspend fun getRecommendedRecipes(): Result<List<Recipe>>

    /** Every recipe in the catalog (Home's recipes included), each id once. Used by Discover (F03). */
    suspend fun getAllRecipes(): Result<List<Recipe>>

    /** Discover categories in display order, with their representative photos. */
    suspend fun getCategories(): Result<List<RecipeCategoryPreview>>
}

/** Recipe content could not be loaded from its source. */
class RecipeLoadException(cause: Throwable) : Exception(cause)
