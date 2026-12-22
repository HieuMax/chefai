package com.chefai.cooking.domain.model.discover

import com.chefai.cooking.domain.model.recipe.Recipe
import com.chefai.cooking.domain.model.recipe.RecipeTag

/**
 * Curated collections on Discover (approved F03 decision: three rule-based collections computed
 * from recipe metadata, not hand-picked lists). Stable [id]s are used in navigation routes.
 */
enum class RecipeCollection(val id: String) {
    QUICK_AND_EASY("quick_and_easy"),
    HEALTHY("healthy"),
    HIGH_PROTEIN("high_protein");

    companion object {
        fun fromId(id: String): RecipeCollection? = entries.firstOrNull { it.id == id }
    }
}

object RecipeCollectionRules {

    /** "Quick & Easy" means ready in this many minutes or fewer. */
    const val QUICK_MAX_MINUTES = 30

    /** Recipes shown in a collection's Discover preview; See All lists the rest. */
    const val PREVIEW_LIMIT = 6

    /** A recipe with unknown preparation time is never considered quick. */
    fun matches(collection: RecipeCollection, recipe: Recipe): Boolean = when (collection) {
        RecipeCollection.QUICK_AND_EASY -> recipe.preparationTimeMinutes?.let { it <= QUICK_MAX_MINUTES } == true
        RecipeCollection.HEALTHY -> RecipeTag.HEALTHY in recipe.tags
        RecipeCollection.HIGH_PROTEIN -> RecipeTag.HIGH_PROTEIN in recipe.tags
    }

    fun filter(collection: RecipeCollection, recipes: List<Recipe>): List<Recipe> =
        recipes.filter { matches(collection, it) }
}

/** A collection's Discover preview: at most [RecipeCollectionRules.PREVIEW_LIMIT] recipes of [totalCount]. */
data class CollectionPreview(
    val collection: RecipeCollection,
    val recipes: List<Recipe>,
    val totalCount: Int,
)
