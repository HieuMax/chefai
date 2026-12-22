package com.chefai.cooking.presentation.scanner

import androidx.lifecycle.viewModelScope
import com.chefai.cooking.domain.model.ai.IngredientRules
import com.chefai.cooking.domain.model.common.AppErrorKind
import com.chefai.cooking.domain.model.common.errorKind
import com.chefai.cooking.domain.usecase.ai.AiUseCase
import com.chefai.cooking.presentation.base.BaseViewModel
import com.chefai.cooking.presentation.base.IBaseEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class IngredientScannerState(
    val imageUri: String? = null,
    val isRecognizing: Boolean = false,
    /** Null until the photo has been analysed; the user may edit the list afterwards. */
    val ingredients: List<String>? = null,
    /** Names the AI was unsure about, pointed out so the user checks them. */
    val uncertain: List<String> = emptyList(),
    val manualInput: String = "",
    val error: AppErrorKind? = null,
)

sealed class IngredientScannerEvent : IBaseEvent {
    data class PhotoSelected(val uri: String) : IngredientScannerEvent()
    data object Recognize : IngredientScannerEvent()
    data class RemoveIngredient(val name: String) : IngredientScannerEvent()
    data class ManualInputChanged(val text: String) : IngredientScannerEvent()
    data object AddManualInput : IngredientScannerEvent()
    data object ErrorShown : IngredientScannerEvent()
}

/** Photo → suggestions → list confirmed by the user (F10). A photo is only uploaded when they ask for it. */
@HiltViewModel
class IngredientScannerViewModel @Inject constructor(
    private val aiUseCase: AiUseCase,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(IngredientScannerState())
    val uiState: StateFlow<IngredientScannerState> = _uiState.asStateFlow()

    override fun onEvent(baseEvent: IBaseEvent) {
        when (val event = baseEvent as IngredientScannerEvent) {
            is IngredientScannerEvent.PhotoSelected ->
                if (!_uiState.value.isRecognizing) _uiState.value = IngredientScannerState(imageUri = event.uri)
            IngredientScannerEvent.Recognize -> recognize()
            is IngredientScannerEvent.RemoveIngredient -> _uiState.update {
                it.copy(ingredients = it.ingredients.orEmpty() - event.name, uncertain = it.uncertain - event.name)
            }
            is IngredientScannerEvent.ManualInputChanged -> _uiState.update { it.copy(manualInput = event.text) }
            IngredientScannerEvent.AddManualInput -> _uiState.update {
                it.copy(ingredients = IngredientRules.add(it.ingredients.orEmpty(), it.manualInput), manualInput = "")
            }
            IngredientScannerEvent.ErrorShown -> _uiState.update { it.copy(error = null) }
        }
    }

    private fun recognize() {
        val state = _uiState.value
        val uri = state.imageUri ?: return
        if (state.isRecognizing) return
        _uiState.update { it.copy(isRecognizing = true, error = null) }
        viewModelScope.launch {
            aiUseCase.recognizeIngredients(uri).fold(
                onSuccess = { found ->
                    _uiState.update {
                        it.copy(
                            isRecognizing = false,
                            ingredients = found.map { item -> item.name },
                            uncertain = found.filterNot { item -> item.isConfident }.map { item -> item.name },
                        )
                    }
                },
                onFailure = { error -> _uiState.update { it.copy(isRecognizing = false, error = error.errorKind) } },
            )
        }
    }
}
