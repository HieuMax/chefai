package com.chefai.cooking.presentation.onboarding

import androidx.lifecycle.SavedStateHandle
import com.chefai.cooking.domain.model.onboarding.CookingExperience
import com.chefai.cooking.domain.model.onboarding.CookingGoal
import com.chefai.cooking.domain.model.onboarding.DietaryPreference
import com.chefai.cooking.domain.model.onboarding.OnboardingPreferences
import com.chefai.cooking.domain.usecase.onboarding.CompleteOnboarding
import com.chefai.cooking.domain.usecase.onboarding.ObserveOnboardingState
import com.chefai.cooking.domain.usecase.onboarding.OnboardingUseCase
import com.chefai.cooking.testutil.FakeOnboardingRepository
import com.chefai.cooking.testutil.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class OnboardingViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeOnboardingRepository()
    private var savedStateHandle = SavedStateHandle()

    private fun createViewModel() = OnboardingViewModel(
        onboardingUseCase = OnboardingUseCase(
            observeOnboardingState = ObserveOnboardingState(repository),
            completeOnboarding = CompleteOnboarding(repository),
        ),
        savedStateHandle = savedStateHandle,
    )

    private val vm by lazy { createViewModel() }
    private val state get() = vm.uiState.value

    private var stepsFinished = 0
    private var leftSteps = 0
    private val onStepsFinished = { stepsFinished++; Unit }
    private val onLeaveSteps = { leftSteps++; Unit }

    @Test
    fun initialState_isFeatureIntroWithEmptyPreferences() {
        assertEquals(OnboardingPage.FEATURE_INTRO, state.currentPage)
        assertEquals(OnboardingPreferences(), state.preferences)
        assertFalse(state.isCompleting)
        assertFalse(state.completionFailed)
    }

    @Test
    fun continue_movesThroughPagesInOrder() {
        val visited = mutableListOf(state.currentPage)
        repeat(3) {
            vm.onEvent(OnboardingEvent.Continue(onStepsFinished))
            visited += state.currentPage
        }
        assertEquals(OnboardingPage.entries, visited)
        assertEquals(0, stepsFinished)
    }

    @Test
    fun continue_onLastPage_finishesStepsWithoutChangingPage() {
        repeat(3) { vm.onEvent(OnboardingEvent.Continue(onStepsFinished)) }
        vm.onEvent(OnboardingEvent.Continue(onStepsFinished))
        assertEquals(OnboardingPage.EXPERIENCE, state.currentPage)
        assertEquals(1, stepsFinished)
    }

    @Test
    fun back_movesToPreviousPage_andLeavesStepsFromFirstPage() {
        vm.onEvent(OnboardingEvent.Continue(onStepsFinished))
        vm.onEvent(OnboardingEvent.Back(onLeaveSteps))
        assertEquals(OnboardingPage.FEATURE_INTRO, state.currentPage)
        assertEquals(0, leftSteps)

        vm.onEvent(OnboardingEvent.Back(onLeaveSteps))
        assertEquals(OnboardingPage.FEATURE_INTRO, state.currentPage)
        assertEquals(1, leftSteps)
    }

    @Test
    fun skip_advancesWithoutSelection_andNeverCompletesOnboarding() {
        repeat(4) { vm.onEvent(OnboardingEvent.Skip(onStepsFinished)) }
        assertEquals(OnboardingPage.EXPERIENCE, state.currentPage)
        assertEquals(1, stepsFinished)
        assertEquals(OnboardingPreferences(), state.preferences)
        assertTrue(repository.completeCalls.isEmpty())
        assertFalse(repository.state.value.isCompleted)
    }

    @Test
    fun skip_keepsExistingSelections() {
        vm.onEvent(OnboardingEvent.ToggleDietaryPreference(DietaryPreference.VEGAN))
        vm.onEvent(OnboardingEvent.Skip(onStepsFinished))
        assertEquals(setOf(DietaryPreference.VEGAN), state.preferences.dietaryPreferences)
    }

    @Test
    fun pageSwiped_updatesPage_andIgnoresInvalidIndex() {
        vm.onEvent(OnboardingEvent.PageSwiped(2))
        assertEquals(OnboardingPage.GOALS, state.currentPage)
        vm.onEvent(OnboardingEvent.PageSwiped(99))
        assertEquals(OnboardingPage.GOALS, state.currentPage)
    }

    @Test
    fun selections_areRetainedAcrossNavigation() {
        vm.onEvent(OnboardingEvent.Continue(onStepsFinished))
        vm.onEvent(OnboardingEvent.ToggleDietaryPreference(DietaryPreference.VEGETARIAN))
        vm.onEvent(OnboardingEvent.Continue(onStepsFinished))
        vm.onEvent(OnboardingEvent.ToggleCookingGoal(CookingGoal.HIGH_PROTEIN))
        vm.onEvent(OnboardingEvent.Back(onLeaveSteps))
        vm.onEvent(OnboardingEvent.Back(onLeaveSteps))
        vm.onEvent(OnboardingEvent.PageSwiped(3))

        assertEquals(setOf(DietaryPreference.VEGETARIAN), state.preferences.dietaryPreferences)
        assertEquals(setOf(CookingGoal.HIGH_PROTEIN), state.preferences.cookingGoals)
    }

    @Test
    fun dietaryToggle_appliesNoRestrictionsExclusivity() {
        vm.onEvent(OnboardingEvent.ToggleDietaryPreference(DietaryPreference.VEGAN))
        vm.onEvent(OnboardingEvent.ToggleDietaryPreference(DietaryPreference.NO_RESTRICTIONS))
        assertEquals(setOf(DietaryPreference.NO_RESTRICTIONS), state.preferences.dietaryPreferences)
    }

    @Test
    fun experience_isSingleSelect() {
        vm.onEvent(OnboardingEvent.SelectCookingExperience(CookingExperience.BEGINNER))
        vm.onEvent(OnboardingEvent.SelectCookingExperience(CookingExperience.ADVANCED))
        assertEquals(CookingExperience.ADVANCED, state.preferences.cookingExperience)
    }

    @Test
    fun startCooking_persistsSelectedPreferences_thenCallsOnCompleted() {
        vm.onEvent(OnboardingEvent.ToggleDietaryPreference(DietaryPreference.DAIRY_FREE))
        vm.onEvent(OnboardingEvent.SelectCookingExperience(CookingExperience.INTERMEDIATE))
        var completed = 0

        vm.onEvent(OnboardingEvent.StartCooking { completed++ })

        val expected = OnboardingPreferences(
            dietaryPreferences = setOf(DietaryPreference.DAIRY_FREE),
            cookingExperience = CookingExperience.INTERMEDIATE,
        )
        assertEquals(listOf(expected), repository.completeCalls)
        assertTrue(repository.state.value.isCompleted)
        assertEquals(1, completed)
    }

    @Test
    fun startCooking_withNoSelections_isValid() {
        var completed = 0
        vm.onEvent(OnboardingEvent.StartCooking { completed++ })
        assertEquals(listOf(OnboardingPreferences()), repository.completeCalls)
        assertEquals(1, completed)
    }

    @Test
    fun startCooking_repeatedTapsWhileSaving_writeOnlyOnce() {
        val gate = CompletableDeferred<Unit>()
        repository.completeGate = gate
        var completed = 0

        repeat(3) { vm.onEvent(OnboardingEvent.StartCooking { completed++ }) }
        assertTrue(state.isCompleting)
        gate.complete(Unit)

        assertEquals(1, repository.completeCalls.size)
        assertEquals(1, completed)
    }

    @Test
    fun startCooking_failure_showsRecoverableError_andRetrySucceeds() {
        repository.failNextComplete = true
        var completed = 0

        vm.onEvent(OnboardingEvent.StartCooking { completed++ })
        assertTrue(state.completionFailed)
        assertFalse(state.isCompleting)
        assertEquals(0, completed)
        assertFalse(repository.state.value.isCompleted)

        vm.onEvent(OnboardingEvent.StartCooking { completed++ })
        assertFalse(state.completionFailed)
        assertEquals(1, completed)
        assertTrue(repository.state.value.isCompleted)
    }

    @Test
    fun processRecreation_restoresPageAndSelections() {
        vm.onEvent(OnboardingEvent.Continue(onStepsFinished))
        vm.onEvent(OnboardingEvent.Continue(onStepsFinished))
        vm.onEvent(OnboardingEvent.ToggleCookingGoal(CookingGoal.BUDGET_FRIENDLY))
        vm.onEvent(OnboardingEvent.ToggleDietaryPreference(DietaryPreference.GLUTEN_FREE))
        vm.onEvent(OnboardingEvent.SelectCookingExperience(CookingExperience.BEGINNER))

        // A new ViewModel with the same SavedStateHandle simulates process death and restore.
        val restored = createViewModel().uiState.value

        assertEquals(OnboardingPage.GOALS, restored.currentPage)
        assertEquals(setOf(CookingGoal.BUDGET_FRIENDLY), restored.preferences.cookingGoals)
        assertEquals(setOf(DietaryPreference.GLUTEN_FREE), restored.preferences.dietaryPreferences)
        assertEquals(CookingExperience.BEGINNER, restored.preferences.cookingExperience)
    }
}
