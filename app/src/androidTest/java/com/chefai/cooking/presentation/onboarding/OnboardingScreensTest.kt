package com.chefai.cooking.presentation.onboarding

import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chefai.cooking.domain.model.onboarding.OnboardingPreferences
import com.chefai.cooking.domain.model.onboarding.OnboardingState
import com.chefai.cooking.domain.repository.onboarding.OnboardingPersistenceException
import com.chefai.cooking.domain.repository.onboarding.OnboardingRepository
import com.chefai.cooking.domain.usecase.onboarding.CompleteOnboarding
import com.chefai.cooking.domain.usecase.onboarding.ObserveOnboardingState
import com.chefai.cooking.domain.usecase.onboarding.OnboardingUseCase
import com.chefai.cooking.presentation.onboarding.screens.CompletionContent
import com.chefai.cooking.presentation.onboarding.screens.ONBOARDING_PAGER_TAG
import com.chefai.cooking.presentation.onboarding.screens.OnboardingStepsContent
import com.chefai.cooking.ui.theme.ChefAiTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class OnboardingScreensTest {

    @get:Rule
    val compose = createComposeRule()

    private class FakeRepository : OnboardingRepository {
        val state = MutableStateFlow(OnboardingState())
        var failNext = false
        var saves = 0
        override fun observeOnboardingState() = state
        override suspend fun completeOnboarding(preferences: OnboardingPreferences): Result<Unit> {
            saves++
            if (failNext) {
                failNext = false
                return Result.failure(OnboardingPersistenceException(IOException("write failed")))
            }
            state.value = OnboardingState(isCompleted = true, preferences = preferences)
            return Result.success(Unit)
        }
    }

    private val repository = FakeRepository()
    private val viewModel = OnboardingViewModel(
        OnboardingUseCase(ObserveOnboardingState(repository), CompleteOnboarding(repository)),
        SavedStateHandle(),
    )
    private var stepsFinished = 0
    private var leftSteps = 0

    private fun setStepsContent() = compose.setContent {
        ChefAiTheme {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            OnboardingStepsContent(
                uiState = state,
                onEvent = viewModel::onEvent,
                onStepsFinished = { stepsFinished++ },
                onLeaveSteps = { leftSteps++ },
            )
        }
    }

    @Test
    fun buttons_navigateForwardAndBack_andProgressFollows() {
        setStepsContent()
        compose.onNodeWithText("Your AI Cooking Companion").assertIsDisplayed()

        compose.onNodeWithText("Continue").performClick()
        compose.onNodeWithText("1/3").assertIsDisplayed()
        compose.onNodeWithText("What are your dietary preferences?").assertIsDisplayed()

        compose.onNodeWithText("Continue").performClick()
        compose.onNodeWithText("2/3").assertIsDisplayed()

        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText("1/3").assertIsDisplayed()
    }

    @Test
    fun swipe_movesBetweenPages_andUpdatesProgress() {
        setStepsContent()

        compose.onNodeWithTag(ONBOARDING_PAGER_TAG).performTouchInput { swipeLeft() }
        compose.onNodeWithText("1/3").assertIsDisplayed()
        assertEquals(OnboardingPage.DIETARY, viewModel.uiState.value.currentPage)

        compose.onNodeWithTag(ONBOARDING_PAGER_TAG).performTouchInput { swipeLeft() }
        compose.onNodeWithText("2/3").assertIsDisplayed()

        compose.onNodeWithTag(ONBOARDING_PAGER_TAG).performTouchInput { swipeRight() }
        compose.onNodeWithText("1/3").assertIsDisplayed()
        assertEquals(OnboardingPage.DIETARY, viewModel.uiState.value.currentPage)
    }

    @Test
    fun skip_onEveryPage_reachesCompletionWithoutSaving() {
        setStepsContent()
        repeat(4) {
            compose.onNodeWithText("Skip").performClick()
            compose.waitForIdle()
        }
        assertEquals(1, stepsFinished)
        assertEquals(0, repository.saves)
    }

    @Test
    fun selection_isRetainedAfterNavigatingAwayAndBack() {
        setStepsContent()
        compose.onNodeWithText("Continue").performClick()

        compose.onNodeWithText("Vegan").performClick()
        compose.onNodeWithText("Vegan").assertIsOn()

        compose.onNodeWithText("Continue").performClick()
        compose.onNodeWithText("2/3").assertIsDisplayed()
        compose.onNodeWithContentDescription("Back").performClick()

        compose.onNodeWithText("Vegan").assertIsOn()
        compose.onNodeWithText("Vegetarian").assertIsOff()
    }

    @Test
    fun noRestrictions_clearsOtherDietarySelections() {
        setStepsContent()
        compose.onNodeWithText("Continue").performClick()

        compose.onNodeWithText("Vegan").performClick()
        compose.onNodeWithText("No restrictions").performClick()

        compose.onNodeWithText("No restrictions").assertIsOn()
        compose.onNodeWithText("Vegan").assertIsOff()
    }

    @Test
    fun completion_failure_showsError_andRetrySucceeds() {
        repository.failNext = true
        var completed = 0
        compose.setContent {
            ChefAiTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                CompletionContent(
                    uiState = state,
                    onStartCooking = { viewModel.onEvent(OnboardingEvent.StartCooking { completed++ }) },
                )
            }
        }

        compose.onNodeWithText("Start Cooking").performClick()
        compose.onNodeWithText("We couldn't save your preferences. Please try again.").assertIsDisplayed()
        assertEquals(0, completed)

        compose.onNodeWithText("Try again").performClick()
        compose.waitForIdle()
        assertEquals(1, completed)
        assertEquals(true, repository.state.value.isCompleted)
    }
}
