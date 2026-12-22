package com.chefai.cooking.domain.model.recipe

/**
 * Meal categories a recipe belongs to (approved F03 decision: the six spec categories).
 * Stable [id]s are what data sources and navigation routes store; display text comes from resources.
 */
enum class RecipeCategory(val id: String) {
    BREAKFAST("breakfast"),
    LUNCH("lunch"),
    DINNER("dinner"),
    DESSERT("dessert"),
    SNACK("snack"),
    DRINK("drink");

    companion object {
        fun fromId(id: String): RecipeCategory? = entries.firstOrNull { it.id == id }
    }
}

/** A category as Discover presents it: [imageUrl] is a representative photo, null when none is configured. */
data class RecipeCategoryPreview(
    val category: RecipeCategory,
    val imageUrl: String? = null,
)
