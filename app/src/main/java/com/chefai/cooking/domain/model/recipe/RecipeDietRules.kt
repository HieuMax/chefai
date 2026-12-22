package com.chefai.cooking.domain.model.recipe

import com.chefai.cooking.domain.model.onboarding.DietaryPreference

/**
 * Dietary filtering for recommendations (approved F02 decision: "simple diet filter").
 *
 * A recipe matches when it satisfies every restriction the user selected. "No restrictions"
 * and an empty selection both mean that no recipe is filtered out. Goals and experience are not used.
 */
object RecipeDietRules {

    fun matches(recipe: Recipe, userDiets: Set<DietaryPreference>): Boolean =
        recipe.suitableDiets.containsAll(userDiets - DietaryPreference.NO_RESTRICTIONS)

    fun filter(recipes: List<Recipe>, userDiets: Set<DietaryPreference>): List<Recipe> =
        recipes.filter { matches(it, userDiets) }
}
