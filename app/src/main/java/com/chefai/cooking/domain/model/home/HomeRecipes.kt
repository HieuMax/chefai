package com.chefai.cooking.domain.model.home

import com.chefai.cooking.domain.model.recipe.Recipe

/** Recipe content shown on Home. [recommended] is already filtered by the user's diets. */
data class HomeRecipes(
    val featured: List<Recipe>,
    val recommended: List<Recipe>,
) {
    val isEmpty: Boolean get() = featured.isEmpty() && recommended.isEmpty()
}
