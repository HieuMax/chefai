package com.chefai.cooking.domain.usecase.discover

import com.chefai.cooking.domain.model.discover.RecipeBrowseSource
import com.chefai.cooking.domain.model.discover.RecipeCollection
import com.chefai.cooking.domain.model.discover.RecipeCollectionRules
import com.chefai.cooking.domain.model.recipe.RecipeCategory
import com.chefai.cooking.domain.model.recipe.RecipeCategoryPreview
import com.chefai.cooking.domain.model.recipe.RecipeTag
import com.chefai.cooking.domain.repository.recipe.RecipeLoadException
import com.chefai.cooking.testutil.FakeRecipeRepository
import com.chefai.cooking.testutil.discoverRecipe
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DiscoverUseCasesTest {

    private val quick = (1..8).map { discoverRecipe("q$it", minutes = 10, categories = setOf(RecipeCategory.LUNCH)) }
    private val protein = discoverRecipe("p", minutes = 60, categories = setOf(RecipeCategory.DINNER),
        tags = setOf(RecipeTag.HIGH_PROTEIN))

    @Test
    fun collections_arePreviewedUpToTheLimit_withTotalCount() = runTest {
        val repository = FakeRecipeRepository(all = quick + protein)
        val previews = GetDiscoverCollections(repository)().getOrThrow()

        val quickPreview = previews.first { it.collection == RecipeCollection.QUICK_AND_EASY }
        assertEquals(RecipeCollectionRules.PREVIEW_LIMIT, quickPreview.recipes.size)
        assertEquals(8, quickPreview.totalCount)
        assertEquals(quick.take(RecipeCollectionRules.PREVIEW_LIMIT), quickPreview.recipes)
    }

    @Test
    fun collections_withoutRecipes_areLeftOut_inDisplayOrder() = runTest {
        val previews = GetDiscoverCollections(FakeRecipeRepository(all = quick + protein))().getOrThrow()
        assertEquals(listOf(RecipeCollection.QUICK_AND_EASY, RecipeCollection.HIGH_PROTEIN), previews.map { it.collection })
    }

    @Test
    fun collections_failWhenTheCatalogFails() = runTest {
        val repository = FakeRecipeRepository(all = quick).apply { failNextAll = true }
        assertTrue(GetDiscoverCollections(repository)().exceptionOrNull() is RecipeLoadException)
    }

    @Test
    fun browse_byCategory_returnsEveryRecipeInIt() = runTest {
        val browse = GetBrowseRecipes(FakeRecipeRepository(all = quick + protein))
        assertEquals(listOf(protein), browse(RecipeBrowseSource.Category(RecipeCategory.DINNER)).getOrThrow())
        assertEquals(quick, browse(RecipeBrowseSource.Category(RecipeCategory.LUNCH)).getOrThrow())
        assertEquals(emptyList<Any>(), browse(RecipeBrowseSource.Category(RecipeCategory.DRINK)).getOrThrow())
    }

    @Test
    fun browse_byCollection_returnsTheWholeCollection() = runTest {
        val browse = GetBrowseRecipes(FakeRecipeRepository(all = quick + protein))
        assertEquals(quick, browse(RecipeBrowseSource.Collection(RecipeCollection.QUICK_AND_EASY)).getOrThrow())
    }

    @Test
    fun categories_comeFromTheRepository() = runTest {
        val categories = listOf(RecipeCategoryPreview(RecipeCategory.BREAKFAST, "https://example.com/b.jpg"))
        assertEquals(categories, GetDiscoverCategories(FakeRecipeRepository(categories = categories))().getOrThrow())
    }
}
