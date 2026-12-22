package com.chefai.cooking.domain.model.discover

import com.chefai.cooking.domain.model.recipe.RecipeCategory

/** What a recipe listing opened from Discover shows: one category or one curated collection. */
sealed interface RecipeBrowseSource {
    data class Category(val category: RecipeCategory) : RecipeBrowseSource
    data class Collection(val collection: RecipeCollection) : RecipeBrowseSource
}
