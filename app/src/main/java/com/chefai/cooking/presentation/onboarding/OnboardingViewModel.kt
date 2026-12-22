package com.chefai.cooking.presentation.onboarding

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.chefai.cooking.domain.model.onboarding.CookingExperience
import com.chefai.cooking.domain.model.onboarding.CookingGoal
import com.chefai.cooking.domain.model.onboarding.DietaryPreference
import com.chefai.cooking.domain.model.onboarding.OnboardingPreferences
import com.chefai.cooking.domain.model.onboarding.PreferenceSelectionRules
import com.chefai.cooking.domain.usecase.onboarding.OnboardingUseCase
import com.chefai.cooking.presentation.base.BaseViewModel
import com.chefai.cooking.presentation.base.IBaseEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Owns the onboarding flow: current pager page, preference selections and completion.
 *
 * Scoped to the onboarding navigation graph so Steps and Completion share one instance.
 * The in-progress selections and page are mirrored into [SavedStateHandle] so they survive
 * process death; nothing is written to disk until Start Cooking.
 */
@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val onboardingUseCase: OnboardingUseCase,
    private val savedStateHandle: SavedStateHandle,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(restoreState())
    val uiState: StateFlow<OnboardingState> = _uiState.asStateFlow()

    override fun onEvent(baseEvent: IBaseEvent) {
        when (val event = baseEvent as OnboardingEvent) {
            is OnboardingEvent.Continue -> goForward(event.onStepsFinished)
            is OnboardingEvent.Skip -> goForward(event.onStepsFinished)
            is OnboardingEvent.Back -> goBack(event.onLeaveSteps)
            is OnboardingEvent.PageSwiped -> onPageSwiped(event.pageIndex)
            is OnboardingEvent.ToggleDietaryPreference -> updatePreferences {
                copy(dietaryPreferences = PreferenceSelectionRules.toggleDietary(dietaryPreferences, event.option))
            }
            is OnboardingEvent.ToggleCookingGoal -> updatePreferences {
                copy(cookingGoals = PreferenceSelectionRules.toggleGoal(cookingGoals, event.option))
            }
            is OnboardingEvent.SelectCookingExperience -> updatePreferences {
                copy(cookingExperience = PreferenceSelectionRules.selectExperience(cookingExperience, event.option))
            }
            is OnboardingEvent.StartCooking -> startCooking(event.onCompleted)
        }
    }

    private fun goForward(onStepsFinished: () -> Unit) {
        val next = OnboardingPage.entries.getOrNull(_uiState.value.currentPage.ordinal + 1)
        if (next == null) onStepsFinished() else updateState { copy(currentPage = next) }
    }

    private fun goBack(onLeaveSteps: () -> Unit) {
        val previous = OnboardingPage.entries.getOrNull(_uiState.value.currentPage.ordinal - 1)
        if (previous == null) onLeaveSteps() else updateState { copy(currentPage = previous) }
    }

    private fun onPageSwiped(pageIndex: Int) {
        // Ignore out-of-range indices rather than crash; the pager only reports valid pages.
        val page = OnboardingPage.entries.getOrNull(pageIndex) ?: return
        updateState { copy(currentPage = page) }
    }

    private fun startCooking(onCompleted: () -> Unit) {
        // Rapid repeated taps: only the first one starts a write.
        if (_uiState.value.isCompleting) return
        updateState { copy(isCompleting = true, completionFailed = false) }

        viewModelScope.launch {
            onboardingUseCase.completeOnboarding(_uiState.value.preferences)
                .onSuccess {
                    // Stay in the completing state: the screen is leaving and must not accept more taps.
                    onCompleted()
                }
                .onFailure {
                    updateState { copy(isCompleting = false, completionFailed = true) }
                }
        }
    }

    private fun updatePreferences(transform: OnboardingPreferences.() -> OnboardingPreferences) =
        updateState { copy(preferences = preferences.transform()) }

    private fun updateState(transform: OnboardingState.() -> OnboardingState) {
        _uiState.update(transform)
        saveState(_uiState.value)
    }

    private fun saveState(state: OnboardingState) {
        savedStateHandle[KEY_PAGE] = state.currentPage.name
        savedStateHandle[KEY_DIETARY] = ArrayList(state.preferences.dietaryPreferences.map { it.name })
        savedStateHandle[KEY_GOALS] = ArrayList(state.preferences.cookingGoals.map { it.name })
        savedStateHandle[KEY_EXPERIENCE] = state.preferences.cookingExperience?.name
    }

    private fun restoreState(): OnboardingState {
        val page = savedStateHandle.get<String>(KEY_PAGE)
            ?.let { name -> OnboardingPage.entries.firstOrNull { it.name == name } }
            ?: OnboardingPage.FEATURE_INTRO
        return OnboardingState(
            currentPage = page,
            preferences = OnboardingPreferences(
                dietaryPreferences = savedStateHandle.restoreEnumSet<DietaryPreference>(KEY_DIETARY),
                cookingGoals = savedStateHandle.restoreEnumSet<CookingGoal>(KEY_GOALS),
                cookingExperience = savedStateHandle.get<String>(KEY_EXPERIENCE)
                    ?.let { name -> CookingExperience.entries.firstOrNull { it.name == name } },
            ),
        )
    }

    private inline fun <reified E : Enum<E>> SavedStateHandle.restoreEnumSet(key: String): Set<E> =
        get<ArrayList<String>>(key).orEmpty()
            .mapNotNullTo(mutableSetOf()) { name -> enumValues<E>().firstOrNull { it.name == name } }

    private companion object {
        const val KEY_PAGE = "onboarding_page"
        const val KEY_DIETARY = "onboarding_dietary"
        const val KEY_GOALS = "onboarding_goals"
        const val KEY_EXPERIENCE = "onboarding_experience"
    }
}
