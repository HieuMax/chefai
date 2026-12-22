package com.chefai.cooking.presentation.discover

import com.chefai.cooking.domain.model.discover.CollectionPreview
import com.chefai.cooking.domain.model.discover.RecipeCollection
import com.chefai.cooking.domain.model.recipe.RecipeCategory
import com.chefai.cooking.domain.model.recipe.RecipeCategoryPreview
import com.chefai.cooking.domain.model.recipe.RecipeTag
import com.chefai.cooking.domain.usecase.discover.DiscoverUseCase
import com.chefai.cooking.domain.usecase.discover.GetBrowseRecipes
import com.chefai.cooking.domain.usecase.discover.GetDiscoverCategories
import com.chefai.cooking.domain.usecase.discover.GetDiscoverCollections
import com.chefai.cooking.testutil.FakeRecipeRepository
import com.chefai.cooking.testutil.MainDispatcherRule
import com.chefai.cooking.testutil.discoverRecipe
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DiscoverViewModelTest {

    // Standard dispatcher so the Loading state is observable before the load completes.
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    private val categories = listOf(
        RecipeCategoryPreview(RecipeCategory.BREAKFAST, "https://example.com/b.jpg"),
        RecipeCategoryPreview(RecipeCategory.DINNER),
    )
    private val quick = discoverRecipe("q", minutes = 15)
    private val protein = discoverRecipe("p", minutes = 60, tags = setOf(RecipeTag.HIGH_PROTEIN))
    private val expectedCollections = listOf(
        CollectionPreview(RecipeCollection.QUICK_AND_EASY, listOf(quick), 1),
        CollectionPreview(RecipeCollection.HIGH_PROTEIN, listOf(protein), 1),
    )

    private fun repository() = FakeRecipeRepository(all = listOf(quick, protein), categories = categories)

    private fun createViewModel(repository: FakeRecipeRepository = repository()) = DiscoverViewModel(
        DiscoverUseCase(
            GetDiscoverCategories(repository),
            GetDiscoverCollections(repository),
            GetBrowseRecipes(repository),
        ),
    )

    @Test
    fun startsInLoading_thenShowsBothSections() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel()
        assertEquals(DiscoverState(), vm.uiState.value)
        assertTrue(vm.uiState.value.isLoading)
        advanceUntilIdle()
        assertEquals(DiscoverSectionState.Success(categories), vm.uiState.value.categories)
        assertEquals(DiscoverSectionState.Success(expectedCollections), vm.uiState.value.collections)
    }

    @Test
    fun emptyCategories_keepCollections() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel(repository().apply { this.categories = emptyList() })
        advanceUntilIdle()
        assertEquals(DiscoverSectionState.Empty, vm.uiState.value.categories)
        assertEquals(DiscoverSectionState.Success(expectedCollections), vm.uiState.value.collections)
        assertFalse(vm.uiState.value.isEmpty)
    }

    @Test
    fun noMatchingCollections_isEmptySection() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel(repository().apply { all = listOf(discoverRecipe("slow", minutes = 90)) })
        advanceUntilIdle()
        assertEquals(DiscoverSectionState.Empty, vm.uiState.value.collections)
    }

    @Test
    fun nothingAtAll_isEmpty() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel(FakeRecipeRepository())
        advanceUntilIdle()
        assertTrue(vm.uiState.value.isEmpty)
    }

    @Test
    fun collectionsFailure_keepsCategories() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel(repository().apply { failNextAll = true })
        advanceUntilIdle()
        assertEquals(DiscoverSectionState.Success(categories), vm.uiState.value.categories)
        assertEquals(DiscoverSectionState.Error, vm.uiState.value.collections)
        assertFalse(vm.uiState.value.isError)
    }

    @Test
    fun bothFailures_isError() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel(repository().apply { failNextAll = true; failNextCategories = true })
        advanceUntilIdle()
        assertTrue(vm.uiState.value.isError)
    }

    @Test
    fun retry_reloadsOnlyFailedSections() = runTest(mainDispatcherRule.dispatcher) {
        val repository = repository().apply { failNextCategories = true }
        val vm = createViewModel(repository)
        advanceUntilIdle()
        assertEquals(DiscoverSectionState.Error, vm.uiState.value.categories)

        vm.onEvent(DiscoverEvent.Retry)
        assertEquals(DiscoverSectionState.Loading, vm.uiState.value.categories)
        assertEquals(DiscoverSectionState.Success(expectedCollections), vm.uiState.value.collections)
        advanceUntilIdle()
        assertEquals(DiscoverSectionState.Success(categories), vm.uiState.value.categories)
        assertEquals(2, repository.categoriesLoadCount)
        assertEquals(1, repository.allLoadCount)
    }

    @Test
    fun retryWhileLoading_doesNotStartAnotherLoad() = runTest(mainDispatcherRule.dispatcher) {
        val repository = repository().apply { gate = CompletableDeferred() }
        val vm = createViewModel(repository)
        advanceUntilIdle()
        vm.onEvent(DiscoverEvent.Retry)
        repository.gate!!.complete(Unit)
        advanceUntilIdle()
        assertEquals(1, repository.categoriesLoadCount)
        assertEquals(1, repository.allLoadCount)
    }

    @Test
    fun retryWithoutErrors_doesNothing() = runTest(mainDispatcherRule.dispatcher) {
        val repository = repository()
        val vm = createViewModel(repository)
        advanceUntilIdle()
        vm.onEvent(DiscoverEvent.Retry)
        advanceUntilIdle()
        assertEquals(1, repository.categoriesLoadCount)
        assertEquals(1, repository.allLoadCount)
    }
}
