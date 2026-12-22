package com.chefai.cooking.presentation.assistant

import androidx.lifecycle.viewModelScope
import com.chefai.cooking.domain.model.ai.AssistantContext
import com.chefai.cooking.domain.model.ai.ChatMessage
import com.chefai.cooking.domain.model.common.AppErrorKind
import com.chefai.cooking.domain.model.common.errorKind
import com.chefai.cooking.domain.usecase.ai.AiUseCase
import com.chefai.cooking.domain.usecase.recipe.RecipeUseCase
import com.chefai.cooking.presentation.base.BaseViewModel
import com.chefai.cooking.presentation.base.IBaseEvent
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CookingAssistantState(
    val recipeName: String? = null,
    val messages: List<ChatMessage> = emptyList(),
    val suggestions: List<String> = emptyList(),
    val input: String = "",
    val isAnswering: Boolean = false,
    /** The last question has no answer yet and can be sent again. */
    val error: AppErrorKind? = null,
)

sealed class CookingAssistantEvent : IBaseEvent {
    data class InputChanged(val text: String) : CookingAssistantEvent()
    data object Send : CookingAssistantEvent()
    data class SendSuggestion(val text: String) : CookingAssistantEvent()
    data object Retry : CookingAssistantEvent()
}

/** Chat about one recipe (F11). The conversation lives as long as the screen; nothing is stored. */
@HiltViewModel(assistedFactory = CookingAssistantViewModel.Factory::class)
class CookingAssistantViewModel @AssistedInject constructor(
    @Assisted private val recipeId: String,
    /** 1-based step when opened from Cooking Mode, otherwise null. */
    @Assisted private val currentStep: Int?,
    private val aiUseCase: AiUseCase,
    private val recipeUseCase: RecipeUseCase,
) : BaseViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(recipeId: String, currentStep: Int?): CookingAssistantViewModel
    }

    private val _uiState = MutableStateFlow(CookingAssistantState())
    val uiState: StateFlow<CookingAssistantState> = _uiState.asStateFlow()

    /** The recipe was just on screen, so it comes from the device; without it the chat still works. */
    private val context = viewModelScope.async {
        recipeUseCase.getRecipeDetails(recipeId).getOrNull()?.let { details ->
            _uiState.update { it.copy(recipeName = details.recipe.name) }
            AssistantContext(details, currentStep)
        }
    }

    override fun onEvent(baseEvent: IBaseEvent) {
        when (val event = baseEvent as CookingAssistantEvent) {
            is CookingAssistantEvent.InputChanged ->
                _uiState.update { it.copy(input = event.text.take(MAX_INPUT_LENGTH)) }
            CookingAssistantEvent.Send -> send(_uiState.value.input)
            is CookingAssistantEvent.SendSuggestion -> send(event.text)
            CookingAssistantEvent.Retry -> if (_uiState.value.error != null) answer()
        }
    }

    private fun send(text: String) {
        val state = _uiState.value
        if (text.isBlank() || state.isAnswering) return
        _uiState.update {
            // An unanswered question is replaced, so the history always alternates.
            val history = if (it.error != null) it.messages.dropLast(1) else it.messages
            it.copy(messages = history + ChatMessage(text.trim(), isFromUser = true), input = "")
        }
        answer()
    }

    private fun answer() {
        if (_uiState.value.isAnswering) return
        _uiState.update { it.copy(isAnswering = true, error = null, suggestions = emptyList()) }
        viewModelScope.launch {
            aiUseCase.askAssistant(_uiState.value.messages, context.await()).fold(
                onSuccess = { reply ->
                    _uiState.update {
                        it.copy(
                            isAnswering = false,
                            messages = it.messages + ChatMessage(reply.text, isFromUser = false),
                            suggestions = reply.suggestions,
                        )
                    }
                },
                onFailure = { error -> _uiState.update { it.copy(isAnswering = false, error = error.errorKind) } },
            )
        }
    }

    private companion object {
        const val MAX_INPUT_LENGTH = 500
    }
}
