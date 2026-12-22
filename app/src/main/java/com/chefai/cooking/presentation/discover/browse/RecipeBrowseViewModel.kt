package com.chefai.cooking.presentation.discover.browse

import androidx.lifecycle.viewModelScope
import com.chefai.cooking.domain.model.discover.RecipeBrowseSource
import com.chefai.cooking.domain.usecase.discover.DiscoverUseCase
import com.chefai.cooking.presentation.base.BaseViewModel
import com.chefai.cooking.presentation.base.IBaseEvent
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Lists every recipe of one category or collection. The [source] comes from the navigation route,
 * passed in through Hilt assisted injection; one instance per back-stack entry.
 */
@HiltViewModel(assistedFactory = RecipeBrowseViewModel.Factory::class)
class RecipeBrowseViewModel @AssistedInject constructor(
    @Assisted source: RecipeBrowseSource,
    private val discoverUseCase: DiscoverUseCase,
) : BaseViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(source: RecipeBrowseSource): RecipeBrowseViewModel
    }

    private val _uiState = MutableStateFlow(RecipeBrowseState(source))
    val uiState: StateFlow<RecipeBrowseState> = _uiState.asStateFlow()

    init {
        load()
    }

    override fun onEvent(baseEvent: IBaseEvent) {
        when (baseEvent as RecipeBrowseEvent) {
            RecipeBrowseEvent.Retry -> if (_uiState.value.content != RecipeBrowseContentState.Loading) load()
        }
    }

    private fun load() {
        _uiState.update { it.copy(content = RecipeBrowseContentState.Loading) }
        viewModelScope.launch {
            val content = try {
                discoverUseCase.getBrowseRecipes(_uiState.value.source).fold(
                    onSuccess = {
                        if (it.isEmpty()) RecipeBrowseContentState.Empty else RecipeBrowseContentState.Success(it)
                    },
                    onFailure = { RecipeBrowseContentState.Error },
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                RecipeBrowseContentState.Error
            }
            _uiState.update { it.copy(content = content) }
        }
    }
}
