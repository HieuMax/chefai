package com.chefai.cooking.data.repository.recipe

import com.chefai.cooking.data.source.local.recipe.SeedCategory
import com.chefai.cooking.data.source.local.recipe.SeedRecipe
import com.chefai.cooking.data.source.local.recipe.SeedRecipeDataSource
import com.chefai.cooking.domain.model.onboarding.DietaryPreference
import com.chefai.cooking.domain.model.discover.RecipeCollection
import com.chefai.cooking.domain.model.discover.RecipeCollectionRules
import com.chefai.cooking.domain.model.recipe.Recipe
import com.chefai.cooking.domain.model.recipe.RecipeCategory
import com.chefai.cooking.domain.model.recipe.RecipeCategoryPreview
import com.chefai.cooking.domain.model.recipe.RecipeDifficulty
import com.chefai.cooking.domain.model.recipe.RecipeTag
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

    @Test
    fun catalog_containsHomeRecipes_onceEach_withCompleteMetadata() = runTest {
        val all = repository.getAllRecipes().getOrThrow()
        val home = repository.getFeaturedRecipes().getOrThrow() + repository.getRecommendedRecipes().getOrThrow()
        assertTrue(all.containsAll(home))
        assertEquals(all.size, all.map { it.id }.toSet().size)
        all.forEach {
            assertTrue(it.name, it.imageUrl!!.startsWith("https://"))
            assertTrue(it.name, it.preparationTimeMinutes!! > 0)
            assertTrue(it.name, it.difficulty != null)
            assertTrue(it.name, it.categories.isNotEmpty())
        }
    }

    @Test
    fun seed_everyCategoryAndCollectionHasRecipes() = runTest {
        val all = repository.getAllRecipes().getOrThrow()
        RecipeCategory.entries.forEach { category -> assertTrue(category.id, all.any { category in it.categories }) }
        RecipeCollection.entries.forEach { collection ->
            assertTrue(collection.id, RecipeCollectionRules.filter(collection, all).isNotEmpty())
        }
    }

    @Test
    fun categories_areAllSix_inSpecOrder_withPhotos() = runTest {
        val categories = repository.getCategories().getOrThrow()
        assertEquals(RecipeCategory.entries, categories.map { it.category })
        categories.forEach { assertTrue(it.category.id, it.imageUrl!!.startsWith("https://")) }
    }

    @Test
    fun mapper_mapsCategoriesAndTags_andDropsUnknownOnes() {
        val recipe = seed(categories = setOf("dinner", "brunch"), tags = setOf("healthy", "spicy")).toDomain()!!
        assertEquals(setOf(RecipeCategory.DINNER), recipe.categories)
        assertEquals(setOf(RecipeTag.HEALTHY), recipe.tags)
    }

    @Test
    fun categoryMapper_dropsUnknownAndRepeatedIds_andMissingCoversHaveNoPhoto() {
        val recipes = listOf(Recipe("r1", "One", imageUrl = "https://example.com/1.jpg"))
        val categories = listOf(
            SeedCategory("lunch", coverRecipeId = "r1"),
            SeedCategory("brunch", coverRecipeId = "r1"),
            SeedCategory("drink", coverRecipeId = "missing"),
            SeedCategory("lunch", coverRecipeId = null),
        ).toDomain(recipes)
        assertEquals(
            listOf(
                RecipeCategoryPreview(RecipeCategory.LUNCH, "https://example.com/1.jpg"),
                RecipeCategoryPreview(RecipeCategory.DRINK, null),
            ),
            categories,
        )
    }

    private fun seed(
        id: String = "1",
        name: String = "Soup",
        imageUrl: String? = "https://example.com/a.jpg",
        minutes: Int? = 10,
        difficulty: String? = "easy",
        diets: Set<String> = emptySet(),
        categories: Set<String> = emptySet(),
        tags: Set<String> = emptySet(),
    ) = SeedRecipe(id, name, imageUrl, minutes, difficulty, diets, categories, tags)
}
