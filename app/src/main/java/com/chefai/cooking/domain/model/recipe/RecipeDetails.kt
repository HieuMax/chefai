package com.chefai.cooking.domain.model.recipe

/** [quantity] is free text ("800 g", "to taste"): neither recipe source guarantees numeric amounts. */
data class RecipeIngredient(
    val name: String,
    val quantity: String? = null,
)

/** Everything needed to cook a recipe. Shared by catalog recipes (F05) and AI-generated ones (F09). */
data class RecipeDetails(
    val recipe: Recipe,
    val description: String? = null,
    val cuisine: String? = null,
    val servings: Int? = null,
    val ingredients: List<RecipeIngredient>,
    /** In cooking order; never empty. */
    val steps: List<String>,
    val isAiGenerated: Boolean = false,
)
