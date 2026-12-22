package com.chefai.cooking.domain.model.recipe

import com.chefai.cooking.domain.model.onboarding.DietaryPreference

/** Search filters (F04). Null or empty means "any"; active filters are combined with AND. */
data class RecipeFilters(
    val maxMinutes: Int? = null,
    val difficulty: RecipeDifficulty? = null,
    val diets: Set<DietaryPreference> = emptySet(),
) {
    val isActive: Boolean get() = this != RecipeFilters()
}

object RecipeSearchRules {

    /**
     * Every word of [query] must appear in the recipe name, so word order does not matter.
     * A recipe with unknown time or difficulty never matches a filter on that value.
     */
    fun filter(recipes: List<Recipe>, query: String, filters: RecipeFilters): List<Recipe> {
        val words = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return recipes.filter { recipe ->
            val name = recipe.name.lowercase()
            words.all { it in name } &&
                (filters.maxMinutes == null || recipe.preparationTimeMinutes?.let { it <= filters.maxMinutes } == true) &&
                (filters.difficulty == null || recipe.difficulty == filters.difficulty) &&
                RecipeDietRules.matches(recipe, filters.diets)
        }
    }
}
