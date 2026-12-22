package com.chefai.cooking.data.source.local.recipe

import com.chefai.cooking.domain.model.onboarding.DietaryPreference
import com.chefai.cooking.domain.model.recipe.Recipe
import com.chefai.cooking.domain.model.recipe.RecipeDetails
import com.chefai.cooking.domain.model.recipe.RecipeDifficulty
import com.chefai.cooking.domain.model.recipe.RecipeIngredient
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Recipe as stored in Room and in Firestore. Enum values are stable ids; unknown ones are dropped. */
@Serializable
data class StoredRecipe(
    val id: String,
    val name: String,
    val imageUrl: String? = null,
    val minutes: Int? = null,
    val difficulty: String? = null,
    val diets: List<String> = emptyList(),
    val description: String? = null,
    val cuisine: String? = null,
    val servings: Int? = null,
    val ingredients: List<StoredIngredient> = emptyList(),
    val steps: List<String> = emptyList(),
    val aiGenerated: Boolean = false,
) {
    fun toDomain() = RecipeDetails(
        recipe = Recipe(
            id = id,
            name = name,
            imageUrl = imageUrl,
            preparationTimeMinutes = minutes,
            difficulty = RecipeDifficulty.entries.firstOrNull { it.id == difficulty },
            suitableDiets = DietaryPreference.entries.filterTo(mutableSetOf()) { it.id in diets },
        ),
        description = description,
        cuisine = cuisine,
        servings = servings,
        ingredients = ingredients.map { RecipeIngredient(it.name, it.quantity) },
        steps = steps,
        isAiGenerated = aiGenerated,
    )

    fun toJson(): String = json.encodeToString(this)

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        /** Null for damaged data, so one bad record cannot break a list. */
        fun fromJson(payload: String): StoredRecipe? = runCatching { json.decodeFromString<StoredRecipe>(payload) }.getOrNull()
    }
}

@Serializable
data class StoredIngredient(val name: String, val quantity: String? = null)

fun RecipeDetails.toStored() = StoredRecipe(
    id = recipe.id,
    name = recipe.name,
    imageUrl = recipe.imageUrl,
    minutes = recipe.preparationTimeMinutes,
    difficulty = recipe.difficulty?.id,
    diets = recipe.suitableDiets.map { it.id },
    description = description,
    cuisine = cuisine,
    servings = servings,
    ingredients = ingredients.map { StoredIngredient(it.name, it.quantity) },
    steps = steps,
    aiGenerated = isAiGenerated,
)
