package com.chefai.cooking.presentation.main

import com.chefai.cooking.domain.model.onboarding.OnboardingState
import com.chefai.cooking.domain.usecase.onboarding.CompleteOnboarding
import com.chefai.cooking.domain.usecase.onboarding.ObserveOnboardingState
import com.chefai.cooking.domain.usecase.onboarding.OnboardingUseCase
import com.chefai.cooking.testutil.FakeOnboardingRepository
import com.chefai.cooking.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    // Standard dispatcher so the Loading state is observable before the read completes.
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    private fun createViewModel(repository: FakeOnboardingRepository) = MainViewModel(
        OnboardingUseCase(ObserveOnboardingState(repository), CompleteOnboarding(repository)),
    )

    @Test
    fun startsInLoading_thenRoutesToOnboarding_whenNotCompleted() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel(FakeOnboardingRepository())
        assertEquals(MainState.Loading, vm.uiState.value)
        advanceUntilIdle()
        assertEquals(MainState.Onboarding, vm.uiState.value)
    }

    @Test
    fun routesToHome_whenOnboardingCompleted() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel(FakeOnboardingRepository(OnboardingState(isCompleted = true)))
        advanceUntilIdle()
        assertEquals(MainState.Home, vm.uiState.value)
    }

    @Test
    fun startDestinationDoesNotFlip_whenOnboardingCompletesLater() = runTest(mainDispatcherRule.dispatcher) {
        val repository = FakeOnboardingRepository()
        val vm = createViewModel(repository)
        advanceUntilIdle()

        repository.state.value = OnboardingState(isCompleted = true)
        advanceUntilIdle()

        assertEquals(MainState.Onboarding, vm.uiState.value)
    }

    @Test
    fun unexpectedError_showsError_andRetryRecovers() = runTest(mainDispatcherRule.dispatcher) {
        val repository = FakeOnboardingRepository().apply { observeError = IllegalStateException("boom") }
        val vm = createViewModel(repository)
        advanceUntilIdle()
        assertEquals(MainState.Error, vm.uiState.value)

        repository.observeError = null
        vm.onEvent(MainEvent.Retry)
        advanceUntilIdle()
        assertEquals(MainState.Onboarding, vm.uiState.value)
    }
}
