package com.chefai.cooking.domain.model.ai

import com.chefai.cooking.domain.model.onboarding.DietaryPreference
import com.chefai.cooking.domain.model.recipe.RecipeDetails
import com.chefai.cooking.domain.model.recipe.RecipeDifficulty

/** Generator form (F08 §8.1). Only [ingredients] is required. */
data class RecipeGenerationRequest(
    val ingredients: List<String>,
    val diets: Set<DietaryPreference> = emptySet(),
    val cuisine: String? = null,
    val maxMinutes: Int? = null,
    val difficulty: RecipeDifficulty? = null,
    val servings: Int = DEFAULT_SERVINGS,
    val instructions: String? = null,
) {
    companion object {
        const val DEFAULT_SERVINGS = 2
        const val MAX_INGREDIENTS = 20
        const val MAX_INGREDIENT_LENGTH = 60
        const val MAX_INSTRUCTIONS_LENGTH = 300
        val SERVINGS_RANGE = 1..12
    }
}

object IngredientRules {

    /**
     * Adds [input] (one name, or several separated by commas or new lines) to [current]. Blank and
     * repeated names are dropped, ignoring case, and the list stops at the request limit.
     */
    fun add(current: List<String>, input: String): List<String> =
        (current + input.split(',', '\n').map { it.trim().take(RecipeGenerationRequest.MAX_INGREDIENT_LENGTH) })
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
            .take(RecipeGenerationRequest.MAX_INGREDIENTS)
}

/** A suggestion from the photo, never a fact: the user confirms the list before it is used (F10 §6.2). */
data class RecognizedIngredient(
    val name: String,
    val isConfident: Boolean,
)

data class ChatMessage(
    val text: String,
    val isFromUser: Boolean,
)

data class AssistantReply(
    val text: String,
    val suggestions: List<String>,
)

/** What the assistant knows about the dish; [currentStep] is 1-based and set only from Cooking Mode. */
data class AssistantContext(
    val recipe: RecipeDetails,
    val currentStep: Int?,
)
