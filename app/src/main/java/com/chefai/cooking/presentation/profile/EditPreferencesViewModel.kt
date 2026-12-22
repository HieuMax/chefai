package com.chefai.cooking.presentation.profile

import androidx.lifecycle.viewModelScope
import com.chefai.cooking.domain.model.onboarding.OnboardingPreferences
import com.chefai.cooking.domain.usecase.account.AccountUseCase
import com.chefai.cooking.domain.usecase.onboarding.OnboardingUseCase
import com.chefai.cooking.presentation.base.BaseViewModel
import com.chefai.cooking.presentation.base.IBaseEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EditPreferencesState(
    /** Null until the stored preferences are read. Changes stay here until they are saved. */
    val preferences: OnboardingPreferences? = null,
    val isSaving: Boolean = false,
    val saveFailed: Boolean = false,
)

sealed class EditPreferencesEvent : IBaseEvent {
    data class Changed(val preferences: OnboardingPreferences) : EditPreferencesEvent()
    data class Save(val onSaved: () -> Unit) : EditPreferencesEvent()
}

@HiltViewModel
class EditPreferencesViewModel @Inject constructor(
    private val accountUseCase: AccountUseCase,
    private val onboardingUseCase: OnboardingUseCase,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(EditPreferencesState())
    val uiState: StateFlow<EditPreferencesState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val stored = onboardingUseCase.observeOnboardingState().first().preferences
            _uiState.update { it.copy(preferences = stored) }
        }
    }

    override fun onEvent(baseEvent: IBaseEvent) {
        when (val event = baseEvent as EditPreferencesEvent) {
            is EditPreferencesEvent.Changed -> _uiState.update { it.copy(preferences = event.preferences) }
            is EditPreferencesEvent.Save -> save(event.onSaved)
        }
    }

    private fun save(onSaved: () -> Unit) {
        val preferences = _uiState.value.preferences ?: return
        if (_uiState.value.isSaving) return
        _uiState.update { it.copy(isSaving = true, saveFailed = false) }
        viewModelScope.launch {
            val result = accountUseCase.updatePreferences(preferences)
            _uiState.update { it.copy(isSaving = false, saveFailed = result.isFailure) }
            result.onSuccess { onSaved() }
        }
    }
}
