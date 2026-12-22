package com.chefai.cooking.domain.usecase.recipe

import com.chefai.cooking.domain.model.recipe.RecipeDetails
import com.chefai.cooking.domain.repository.recipe.RecipeDetailsRepository
import javax.inject.Inject

class GetRecipeDetails @Inject constructor(
    private val recipeDetailsRepository: RecipeDetailsRepository,
) {
    suspend operator fun invoke(recipeId: String): Result<RecipeDetails> =
        recipeDetailsRepository.getRecipeDetails(recipeId)
}
