package com.chefai.cooking.presentation.search

import androidx.lifecycle.viewModelScope
import com.chefai.cooking.domain.model.recipe.Recipe
import com.chefai.cooking.domain.model.recipe.RecipeFilters
import com.chefai.cooking.domain.usecase.recipe.RecipeUseCase
import com.chefai.cooking.presentation.base.BaseViewModel
import com.chefai.cooking.presentation.base.IBaseEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchState(
    val query: String = "",
    val filters: RecipeFilters = RecipeFilters(),
    /** Null until the first search finishes. */
    val results: List<Recipe>? = null,
    val hasError: Boolean = false,
)

sealed class SearchEvent : IBaseEvent {
    data class QueryChanged(val query: String) : SearchEvent()
    data class FiltersChanged(val filters: RecipeFilters) : SearchEvent()
    data object Retry : SearchEvent()
}

/**
 * Search as you type: typing is debounced, and [mapLatest] cancels a search as soon as the query or
 * filters change, so an old result can never replace a newer one (F04).
 */
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val recipeUseCase: RecipeUseCase,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(SearchState())
    val uiState: StateFlow<SearchState> = _uiState.asStateFlow()

    private val attempts = MutableStateFlow(0)

    init {
        viewModelScope.launch {
            combine(
                // The first (empty) query and clearing the field do not wait.
                _uiState.map { it.query.trim() }.distinctUntilChanged()
                    .debounce { if (it.isEmpty()) 0L else DEBOUNCE_MS },
                _uiState.map { it.filters }.distinctUntilChanged(),
                attempts,
            ) { query, filters, _ -> query to filters }
                .mapLatest { (query, filters) -> recipeUseCase.searchRecipes(query, filters) }
                .collectLatest { result ->
                    // On failure the previous results stay visible.
                    _uiState.update { it.copy(results = result.getOrDefault(it.results), hasError = result.isFailure) }
                }
        }
    }

    override fun onEvent(baseEvent: IBaseEvent) {
        when (val event = baseEvent as SearchEvent) {
            is SearchEvent.QueryChanged -> _uiState.update { it.copy(query = event.query) }
            is SearchEvent.FiltersChanged -> _uiState.update { it.copy(filters = event.filters) }
            SearchEvent.Retry -> attempts.update { it + 1 }
        }
    }

    private companion object {
        const val DEBOUNCE_MS = 300L
    }
}
