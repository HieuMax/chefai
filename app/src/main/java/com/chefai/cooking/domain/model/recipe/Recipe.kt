package com.chefai.cooking.domain.model.recipe

import com.chefai.cooking.domain.model.onboarding.DietaryPreference

/** Stable [id]s are what data sources store; display text comes from resources. */
enum class RecipeDifficulty(val id: String) {
    EASY("easy"),
    MEDIUM("medium"),
    HARD("hard"),
}

/**
 * Shared recipe model (F02 §8), reused by Discover, Search and Recipe Detail.
 *
 * Only [id] and [name] are required. Missing optional metadata must not break the UI (F02 §6).
 */
data class Recipe(
    val id: String,
    val name: String,
    val imageUrl: String? = null,
    val preparationTimeMinutes: Int? = null,
    val difficulty: RecipeDifficulty? = null,
    /** Diets this recipe satisfies. Empty means it is not known to suit any restriction. */
    val suitableDiets: Set<DietaryPreference> = emptySet(),
    /** Meal categories (F03). Empty means the recipe appears in no category. */
    val categories: Set<RecipeCategory> = emptySet(),
    /** Editorial traits used by curated collections (F03). */
    val tags: Set<RecipeTag> = emptySet(),
)
