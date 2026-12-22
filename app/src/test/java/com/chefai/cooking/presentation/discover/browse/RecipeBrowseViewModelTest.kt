package com.chefai.cooking.presentation.discover.browse

import com.chefai.cooking.domain.model.discover.RecipeBrowseSource
import com.chefai.cooking.domain.model.discover.RecipeCollection
import com.chefai.cooking.domain.model.recipe.RecipeCategory
import com.chefai.cooking.domain.usecase.discover.DiscoverUseCase
import com.chefai.cooking.domain.usecase.discover.GetBrowseRecipes
import com.chefai.cooking.domain.usecase.discover.GetDiscoverCategories
import com.chefai.cooking.domain.usecase.discover.GetDiscoverCollections
import com.chefai.cooking.testutil.FakeRecipeRepository
import com.chefai.cooking.testutil.MainDispatcherRule
import com.chefai.cooking.testutil.discoverRecipe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecipeBrowseViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    private val breakfast = discoverRecipe("b", minutes = 15, categories = setOf(RecipeCategory.BREAKFAST))
    private val dinner = discoverRecipe("d", minutes = 60, categories = setOf(RecipeCategory.DINNER))

    private fun createViewModel(source: RecipeBrowseSource, repository: FakeRecipeRepository) =
        RecipeBrowseViewModel(
            source,
            DiscoverUseCase(GetDiscoverCategories(repository), GetDiscoverCollections(repository), GetBrowseRecipes(repository)),
        )

    @Test
    fun category_startsLoading_thenListsItsRecipes_andKeepsItsSource() = runTest(mainDispatcherRule.dispatcher) {
        val source = RecipeBrowseSource.Category(RecipeCategory.DINNER)
        val vm = createViewModel(source, FakeRecipeRepository(all = listOf(breakfast, dinner)))
        assertEquals(RecipeBrowseState(source, RecipeBrowseContentState.Loading), vm.uiState.value)
        advanceUntilIdle()
        assertEquals(RecipeBrowseState(source, RecipeBrowseContentState.Success(listOf(dinner))), vm.uiState.value)
    }

    @Test
    fun collection_listsTheWholeCollection() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel(
            RecipeBrowseSource.Collection(RecipeCollection.QUICK_AND_EASY),
            FakeRecipeRepository(all = listOf(breakfast, dinner)),
        )
        advanceUntilIdle()
        assertEquals(RecipeBrowseContentState.Success(listOf(breakfast)), vm.uiState.value.content)
    }

    @Test
    fun emptyCategory_isEmpty() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel(RecipeBrowseSource.Category(RecipeCategory.DRINK), FakeRecipeRepository(all = listOf(dinner)))
        advanceUntilIdle()
        assertEquals(RecipeBrowseContentState.Empty, vm.uiState.value.content)
    }

    @Test
    fun failure_showsError_andRetryRecovers() = runTest(mainDispatcherRule.dispatcher) {
        val repository = FakeRecipeRepository(all = listOf(dinner)).apply { failNextAll = true }
        val vm = createViewModel(RecipeBrowseSource.Category(RecipeCategory.DINNER), repository)
        advanceUntilIdle()
        assertEquals(RecipeBrowseContentState.Error, vm.uiState.value.content)

        vm.onEvent(RecipeBrowseEvent.Retry)
        assertEquals(RecipeBrowseContentState.Loading, vm.uiState.value.content)
        advanceUntilIdle()
        assertEquals(RecipeBrowseContentState.Success(listOf(dinner)), vm.uiState.value.content)
    }

    @Test
    fun retryWhileLoading_isIgnored() = runTest(mainDispatcherRule.dispatcher) {
        val repository = FakeRecipeRepository(all = listOf(dinner))
        val vm = createViewModel(RecipeBrowseSource.Category(RecipeCategory.DINNER), repository)
        vm.onEvent(RecipeBrowseEvent.Retry)
        advanceUntilIdle()
        assertEquals(1, repository.allLoadCount)
    }
}
