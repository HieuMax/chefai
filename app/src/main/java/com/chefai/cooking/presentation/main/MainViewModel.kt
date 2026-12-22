package com.chefai.cooking.presentation.main

import androidx.lifecycle.viewModelScope
import com.chefai.cooking.domain.usecase.onboarding.OnboardingUseCase
import com.chefai.cooking.presentation.base.BaseViewModel
import com.chefai.cooking.presentation.base.IBaseEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val onboardingUseCase: OnboardingUseCase,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow<MainState>(MainState.Loading)
    val uiState: StateFlow<MainState> = _uiState.asStateFlow()

    init {
        resolveStartDestination()
    }

    override fun onEvent(baseEvent: IBaseEvent) {
        when (baseEvent as MainEvent) {
            MainEvent.Retry -> resolveStartDestination()
        }
    }

    /**
     * Reads the stored state once. Later changes (completing onboarding) are handled by navigation,
     * so the start destination never flips under an active NavHost.
     */
    private fun resolveStartDestination() {
        _uiState.value = MainState.Loading
        viewModelScope.launch {
            _uiState.value = try {
                val state = onboardingUseCase.observeOnboardingState().first()
                if (state.isCompleted) MainState.Home else MainState.Onboarding
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Unreadable storage is already mapped to defaults in the data layer;
                // anything reaching here is unexpected, so offer a retry instead of crashing.
                MainState.Error
            }
        }
    }
}
