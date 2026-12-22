package com.chefai.cooking.domain.usecase.discover

import com.chefai.cooking.domain.model.discover.CollectionPreview
import com.chefai.cooking.domain.model.discover.RecipeCollection
import com.chefai.cooking.domain.model.discover.RecipeCollectionRules
import com.chefai.cooking.domain.repository.recipe.RecipeRepository
import javax.inject.Inject

/**
 * Curated collection previews for Discover, in [RecipeCollection] order. Collections with no
 * matching recipe are left out so Discover never shows an empty carousel (F03 §6).
 * Not personalized (approved F03 decision).
 */
class GetDiscoverCollections @Inject constructor(
    private val recipeRepository: RecipeRepository,
) {
    suspend operator fun invoke(): Result<List<CollectionPreview>> =
        recipeRepository.getAllRecipes().map { recipes ->
            RecipeCollection.entries.mapNotNull { collection ->
                val matching = RecipeCollectionRules.filter(collection, recipes)
                if (matching.isEmpty()) {
                    null
                } else {
                    CollectionPreview(
                        collection = collection,
                        recipes = matching.take(RecipeCollectionRules.PREVIEW_LIMIT),
                        totalCount = matching.size,
                    )
                }
            }
        }
}
