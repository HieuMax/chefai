package com.chefai.cooking.domain.usecase.recipe

import com.chefai.cooking.domain.model.recipe.Recipe
import com.chefai.cooking.domain.model.recipe.RecipeFilters
import com.chefai.cooking.domain.model.recipe.RecipeSearchRules
import com.chefai.cooking.domain.repository.recipe.RecipeRepository
import javax.inject.Inject

class SearchRecipes @Inject constructor(
    private val recipeRepository: RecipeRepository,
) {
    suspend operator fun invoke(query: String, filters: RecipeFilters): Result<List<Recipe>> =
        recipeRepository.getAllRecipes().map { RecipeSearchRules.filter(it, query, filters) }
}
