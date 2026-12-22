package com.chefai.cooking.data.repository.recipe

import com.chefai.cooking.domain.model.recipe.Recipe
import com.chefai.cooking.domain.model.recipe.RecipeDetails
import com.chefai.cooking.domain.model.recipe.RecipeIngredient
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

/** Null when the meal has no usable ingredients or instructions. */
fun JsonObject.toRecipeDetails(recipe: Recipe): RecipeDetails? {
    val ingredients = (1..MAX_INGREDIENTS).mapNotNull { index ->
        text("strIngredient$index")?.let { RecipeIngredient(it, text("strMeasure$index")) }
    }
    val steps = splitInstructions(text("strInstructions").orEmpty())
    if (ingredients.isEmpty() || steps.isEmpty()) return null
    return RecipeDetails(recipe = recipe, cuisine = text("strArea"), ingredients = ingredients, steps = steps)
}

/**
 * Turns free-form instructions into steps: one per line, without "Step 1" headings or numbering.
 * A single block of text is split into groups of sentences, so Cooking Mode still has steps.
 */
internal fun splitInstructions(instructions: String): List<String> {
    val lines = instructions.lines()
        .map { it.trim().replace(LEADING_NUMBER, "") }
        .filter { line -> line.any(Char::isLetter) && !STEP_HEADING.matches(line) }
    return if (lines.size > 1) {
        lines
    } else {
        lines.flatMap { it.split(SENTENCE_END) }.chunked(SENTENCES_PER_STEP) { it.joinToString(" ") }
    }
}

private fun JsonObject.text(key: String): String? =
    get(key)?.jsonPrimitive?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }

private const val MAX_INGREDIENTS = 20
private const val SENTENCES_PER_STEP = 2
private val STEP_HEADING = Regex("(?i)step\\s*\\d+\\W*")
private val LEADING_NUMBER = Regex("^(?i:step\\s*)?\\d+\\s*[.):-]\\s*")
private val SENTENCE_END = Regex("(?<=[.!?])\\s+")
