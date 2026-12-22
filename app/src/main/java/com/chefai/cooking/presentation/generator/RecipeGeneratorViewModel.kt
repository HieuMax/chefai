package com.chefai.cooking.presentation.generator

import androidx.lifecycle.viewModelScope
import com.chefai.cooking.domain.model.ai.IngredientRules
import com.chefai.cooking.domain.model.ai.RecipeGenerationRequest
import com.chefai.cooking.domain.model.common.AppErrorKind
import com.chefai.cooking.domain.model.common.errorKind
import com.chefai.cooking.domain.usecase.ai.AiUseCase
import com.chefai.cooking.domain.usecase.onboarding.OnboardingUseCase
import com.chefai.cooking.presentation.base.BaseViewModel
import com.chefai.cooking.presentation.base.IBaseEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecipeGeneratorState(
    val request: RecipeGenerationRequest = RecipeGenerationRequest(ingredients = emptyList()),
    /** Text in the ingredient field that has not been added yet. */
    val ingredientInput: String = "",
    val isGenerating: Boolean = false,
    val error: AppErrorKind? = null,
) {
    val canGenerate: Boolean get() = request.ingredients.isNotEmpty() || ingredientInput.isNotBlank()
}

sealed class RecipeGeneratorEvent : IBaseEvent {
    data class IngredientInputChanged(val text: String) : RecipeGeneratorEvent()
    data object AddIngredient : RecipeGeneratorEvent()

    /** Ingredients the user confirmed in the scanner. */
    data class IngredientsScanned(val names: List<String>) : RecipeGeneratorEvent()
    data class RemoveIngredient(val name: String) : RecipeGeneratorEvent()

    /** Any other field of the form. */
    data class RequestChanged(val request: RecipeGenerationRequest) : RecipeGeneratorEvent()
    data class Generate(val onGenerated: (recipeId: String) -> Unit) : RecipeGeneratorEvent()
    data object ErrorShown : RecipeGeneratorEvent()
}

/** The form survives failures, the paywall and "generate another", so nothing is typed twice (F08 US-03). */
@HiltViewModel
class RecipeGeneratorViewModel @Inject constructor(
    private val aiUseCase: AiUseCase,
    private val onboardingUseCase: OnboardingUseCase,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(RecipeGeneratorState())
    val uiState: StateFlow<RecipeGeneratorState> = _uiState.asStateFlow()

    init {
        applySavedDiets()
    }

    override fun onEvent(baseEvent: IBaseEvent) {
        when (val event = baseEvent as RecipeGeneratorEvent) {
            is RecipeGeneratorEvent.IngredientInputChanged -> _uiState.update { it.copy(ingredientInput = event.text) }
            RecipeGeneratorEvent.AddIngredient -> _uiState.update { it.withInputAdded() }
            is RecipeGeneratorEvent.IngredientsScanned -> _uiState.update {
                it.withIngredients(event.names.fold(it.request.ingredients, IngredientRules::add))
            }
            is RecipeGeneratorEvent.RemoveIngredient -> _uiState.update {
                it.withIngredients(it.request.ingredients - event.name)
            }
            is RecipeGeneratorEvent.RequestChanged -> _uiState.update { it.copy(request = event.request) }
            is RecipeGeneratorEvent.Generate -> generate(event.onGenerated)
            RecipeGeneratorEvent.ErrorShown -> _uiState.update { it.copy(error = null) }
        }
    }

    private fun generate(onGenerated: (String) -> Unit) {
        val state = _uiState.value
        if (state.isGenerating || !state.canGenerate) return
        // A name still in the text field was clearly meant to be used.
        val request = _uiState.updateAndGetRequest()
        if (request.ingredients.isEmpty()) return
        viewModelScope.launch {
            val result = aiUseCase.generateRecipe(request)
            _uiState.update { it.copy(isGenerating = false, error = result.exceptionOrNull()?.errorKind) }
            result.onSuccess { onGenerated(it.recipe.id) }
        }
    }

    private fun MutableStateFlow<RecipeGeneratorState>.updateAndGetRequest(): RecipeGenerationRequest {
        update { state ->
            state.withInputAdded().let { it.copy(isGenerating = it.request.ingredients.isNotEmpty(), error = null) }
        }
        return value.request
    }

    private fun applySavedDiets() {
        viewModelScope.launch {
            try {
                val diets = onboardingUseCase.observeOnboardingState().first().preferences.dietaryPreferences
                _uiState.update { it.copy(request = it.request.copy(diets = diets)) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Defaults are a convenience; the form works without them.
            }
        }
    }

    private fun RecipeGeneratorState.withInputAdded() =
        withIngredients(IngredientRules.add(request.ingredients, ingredientInput)).copy(ingredientInput = "")

    private fun RecipeGeneratorState.withIngredients(ingredients: List<String>) =
        copy(request = request.copy(ingredients = ingredients))
}
