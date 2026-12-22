package com.chefai.cooking.domain.repository.recipe

import com.chefai.cooking.domain.model.recipe.RecipeDetails

interface RecipeDetailsRepository {
    /** Catalog or AI-generated recipe. Once opened, a recipe stays available offline. */
    suspend fun getRecipeDetails(recipeId: String): Result<RecipeDetails>
}
