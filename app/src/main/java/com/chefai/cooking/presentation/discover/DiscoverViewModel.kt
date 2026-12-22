package com.chefai.cooking.presentation.discover

import androidx.lifecycle.viewModelScope
import com.chefai.cooking.domain.usecase.discover.DiscoverUseCase
import com.chefai.cooking.presentation.base.BaseViewModel
import com.chefai.cooking.presentation.base.IBaseEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Loads categories and collections once, in parallel and independently, so one section failing
 * leaves the other usable (F03 §6). The instance lives as long as Discover's back-stack entry
 * (saved when switching tabs), so returning to Discover does not reload.
 */
@HiltViewModel
class DiscoverViewModel @Inject constructor(
    private val discoverUseCase: DiscoverUseCase,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(DiscoverState())
    val uiState: StateFlow<DiscoverState> = _uiState.asStateFlow()

    init {
        loadCategories()
        loadCollections()
    }

    override fun onEvent(baseEvent: IBaseEvent) {
        when (baseEvent as DiscoverEvent) {
            DiscoverEvent.Retry -> {
                val state = _uiState.value
                if (state.isLoading) return
                if (state.categories == DiscoverSectionState.Error) loadCategories()
                if (state.collections == DiscoverSectionState.Error) loadCollections()
            }
        }
    }

    private fun loadCategories() {
        _uiState.update { it.copy(categories = DiscoverSectionState.Loading) }
        viewModelScope.launch {
            val section = loadSection { discoverUseCase.getDiscoverCategories() }
            _uiState.update { it.copy(categories = section) }
        }
    }

    private fun loadCollections() {
        _uiState.update { it.copy(collections = DiscoverSectionState.Loading) }
        viewModelScope.launch {
            val section = loadSection { discoverUseCase.getDiscoverCollections() }
            _uiState.update { it.copy(collections = section) }
        }
    }

    private suspend fun <T> loadSection(load: suspend () -> Result<List<T>>): DiscoverSectionState<List<T>> =
        try {
            load().fold(
                onSuccess = { if (it.isEmpty()) DiscoverSectionState.Empty else DiscoverSectionState.Success(it) },
                onFailure = { DiscoverSectionState.Error },
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Unexpected failure: show the retryable error, never the raw message.
            DiscoverSectionState.Error
        }
}
