package com.chefai.cooking.presentation.discover

import com.chefai.cooking.domain.model.discover.CollectionPreview
import com.chefai.cooking.domain.model.recipe.RecipeCategoryPreview

/**
 * State of one independently loaded Discover section (F03 §7). A failed section shows its own
 * error and Retry while the other section keeps its content.
 */
sealed interface DiscoverSectionState<out T> {
    data object Loading : DiscoverSectionState<Nothing>
    data class Success<T>(val items: T) : DiscoverSectionState<T>
    data object Empty : DiscoverSectionState<Nothing>
    data object Error : DiscoverSectionState<Nothing>
}

/** Discover's content. Header, search and the AI Generator entry point are shown in every state. */
data class DiscoverState(
    val categories: DiscoverSectionState<List<RecipeCategoryPreview>> = DiscoverSectionState.Loading,
    val collections: DiscoverSectionState<List<CollectionPreview>> = DiscoverSectionState.Loading,
) {
    val isLoading: Boolean
        get() = categories == DiscoverSectionState.Loading || collections == DiscoverSectionState.Loading

    /** Both sections loaded with nothing to show: one friendly message replaces them. */
    val isEmpty: Boolean
        get() = categories == DiscoverSectionState.Empty && collections == DiscoverSectionState.Empty

    /** Both sections failed: one error with Retry replaces them. */
    val isError: Boolean
        get() = categories == DiscoverSectionState.Error && collections == DiscoverSectionState.Error
}
