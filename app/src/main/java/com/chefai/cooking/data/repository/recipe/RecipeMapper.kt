package com.chefai.cooking.data.repository.recipe

import com.chefai.cooking.data.source.local.recipe.SeedCategory
import com.chefai.cooking.data.source.local.recipe.SeedRecipe
import com.chefai.cooking.domain.model.onboarding.DietaryPreference
import com.chefai.cooking.domain.model.recipe.Recipe
import com.chefai.cooking.domain.model.recipe.RecipeCategory
import com.chefai.cooking.domain.model.recipe.RecipeCategoryPreview
import com.chefai.cooking.domain.model.recipe.RecipeDifficulty
import com.chefai.cooking.domain.model.recipe.RecipeTag

private val difficultyById = RecipeDifficulty.entries.associateBy { it.id }
private val dietById = DietaryPreference.entries.associateBy { it.id }
private val categoryById = RecipeCategory.entries.associateBy { it.id }
private val tagById = RecipeTag.entries.associateBy { it.id }

/**
 * Validates untrusted source data: a recipe without an id or name is dropped (null), while invalid
 * optional metadata (unknown difficulty, diet, category or tag, non-positive time, blank image)
 * is cleared instead.
 */
fun SeedRecipe.toDomain(): Recipe? {
    if (id.isBlank() || name.isBlank()) return null
    return Recipe(
        id = id,
        name = name.trim(),
        imageUrl = imageUrl?.takeIf { it.isNotBlank() },
        preparationTimeMinutes = preparationTimeMinutes?.takeIf { it > 0 },
        difficulty = difficultyId?.let { difficultyById[it] },
        suitableDiets = dietIds.mapNotNullTo(mutableSetOf()) { dietById[it] }
            // "No restrictions" is a user choice, not a property a recipe can have.
            .apply { remove(DietaryPreference.NO_RESTRICTIONS) },
        categories = categoryIds.mapNotNullTo(mutableSetOf()) { categoryById[it] },
        tags = tagIds.mapNotNullTo(mutableSetOf()) { tagById[it] },
    )
}

/** Maps a list, skipping invalid entries and duplicate ids so lazy-list keys stay unique. */
fun List<SeedRecipe>.toDomain(): List<Recipe> = mapNotNull { it.toDomain() }.distinctBy { it.id }

/**
 * Maps seed categories in their order, dropping unknown and repeated ids. The photo is the cover
 * recipe's image; a missing or unknown cover leaves it null (the UI shows a placeholder).
 */
fun List<SeedCategory>.toDomain(recipes: List<Recipe>): List<RecipeCategoryPreview> {
    val imageById = recipes.associate { it.id to it.imageUrl }
    return mapNotNull { seed ->
        categoryById[seed.id]?.let { RecipeCategoryPreview(it, seed.coverRecipeId?.let(imageById::get)) }
    }.distinctBy { it.category }
}
