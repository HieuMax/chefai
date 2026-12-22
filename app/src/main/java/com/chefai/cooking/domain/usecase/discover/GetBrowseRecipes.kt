package com.chefai.cooking.domain.usecase.discover

import com.chefai.cooking.domain.model.discover.RecipeBrowseSource
import com.chefai.cooking.domain.model.discover.RecipeCollectionRules
import com.chefai.cooking.domain.model.recipe.Recipe
import com.chefai.cooking.domain.repository.recipe.RecipeRepository
import javax.inject.Inject

/** Every recipe in one category or collection, in catalog order (the "See All" and category listings). */
class GetBrowseRecipes @Inject constructor(
    private val recipeRepository: RecipeRepository,
) {
    suspend operator fun invoke(source: RecipeBrowseSource): Result<List<Recipe>> =
        recipeRepository.getAllRecipes().map { recipes ->
            when (source) {
                is RecipeBrowseSource.Category -> recipes.filter { source.category in it.categories }
                is RecipeBrowseSource.Collection -> RecipeCollectionRules.filter(source.collection, recipes)
            }
        }
}
