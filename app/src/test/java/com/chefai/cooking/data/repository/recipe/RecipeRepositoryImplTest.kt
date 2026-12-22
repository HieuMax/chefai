package com.chefai.cooking.data.repository.recipe

import com.chefai.cooking.data.source.local.recipe.SeedRecipe
import com.chefai.cooking.data.source.local.recipe.SeedRecipeDataSource
import com.chefai.cooking.domain.model.onboarding.DietaryPreference
import com.chefai.cooking.domain.model.recipe.RecipeDifficulty
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeRepositoryImplTest {

    private val repository = RecipeRepositoryImpl(SeedRecipeDataSource())

    @Test
    fun seed_providesFeaturedAndRecommended_withCompleteMetadata() = runTest {
        val featured = repository.getFeaturedRecipes().getOrThrow()
        val recommended = repository.getRecommendedRecipes().getOrThrow()
        assertEquals(4, featured.size)
        assertEquals(8, recommended.size)
        (featured + recommended).forEach {
            assertTrue(it.name, it.imageUrl!!.startsWith("https://"))
            assertTrue(it.name, it.preparationTimeMinutes!! > 0)
            assertTrue(it.name, it.difficulty != null)
        }
    }

    @Test
    fun seed_idsAreUniqueAcrossSections() = runTest {
        val all = repository.getFeaturedRecipes().getOrThrow() + repository.getRecommendedRecipes().getOrThrow()
        assertEquals(all.size, all.map { it.id }.toSet().size)
    }

    @Test
    fun seed_coversEveryDietSoTheFilterNeverEmptiesRecommendedForASingleDiet() = runTest {
        val recommended = repository.getRecommendedRecipes().getOrThrow()
        DietaryPreference.entries.filter { it != DietaryPreference.NO_RESTRICTIONS }.forEach { diet ->
            assertTrue(diet.id, recommended.any { diet in it.suitableDiets })
        }
    }

    @Test
    fun mapper_dropsRecipesWithoutIdOrName() {
        assertNull(seed(id = " ").toDomain())
        assertNull(seed(name = "").toDomain())
    }

    @Test
    fun mapper_clearsInvalidOptionalMetadata() {
        val recipe = seed(imageUrl = " ", minutes = 0, difficulty = "legendary", diets = setOf("vegan", "keto", "no_restrictions")).toDomain()!!
        assertNull(recipe.imageUrl)
        assertNull(recipe.preparationTimeMinutes)
        assertNull(recipe.difficulty)
        assertEquals(setOf(DietaryPreference.VEGAN), recipe.suitableDiets)
    }

    @Test
    fun mapper_mapsKnownValues_andDropsDuplicateIds() {
        val recipes = listOf(seed(difficulty = "hard"), seed(name = "Duplicate")).toDomain()
        assertEquals(1, recipes.size)
        assertEquals(RecipeDifficulty.HARD, recipes.single().difficulty)
    }

    private fun seed(
        id: String = "1",
        name: String = "Soup",
        imageUrl: String? = "https://example.com/a.jpg",
        minutes: Int? = 10,
        difficulty: String? = "easy",
        diets: Set<String> = emptySet(),
    ) = SeedRecipe(id, name, imageUrl, minutes, difficulty, diets)
}
