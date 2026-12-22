package com.chefai.cooking.domain.usecase.discover

import com.chefai.cooking.domain.model.recipe.RecipeCategoryPreview
import com.chefai.cooking.domain.repository.recipe.RecipeRepository
import javax.inject.Inject

/** Categories for Discover, loaded independently of collections so one can fail without the other. */
class GetDiscoverCategories @Inject constructor(
    private val recipeRepository: RecipeRepository,
) {
    suspend operator fun invoke(): Result<List<RecipeCategoryPreview>> = recipeRepository.getCategories()
}
