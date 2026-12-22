package com.chefai.cooking.presentation.onboarding.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chefai.cooking.base.presentation.component.AdaptiveLayout
import com.chefai.cooking.presentation.onboarding.OnboardingEvent
import com.chefai.cooking.presentation.onboarding.OnboardingPage
import com.chefai.cooking.presentation.onboarding.OnboardingState
import com.chefai.cooking.presentation.onboarding.OnboardingViewModel
import com.chefai.cooking.presentation.onboarding.components.OnboardingBarContainer
import com.chefai.cooking.presentation.onboarding.components.OnboardingHeader
import com.chefai.cooking.presentation.onboarding.components.OnboardingNavigationBar
import com.chefai.cooking.ui.theme.ChefAiTheme
import kotlinx.coroutines.launch

const val ONBOARDING_PAGER_TAG = "onboarding_pager"

/** Feature Introduction + the three preference steps in one HorizontalPager (F01 spec §4). */
@Composable
fun OnboardingStepsScreen(
    viewModel: OnboardingViewModel,
    onStepsFinished: () -> Unit,
    onLeaveSteps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    OnboardingStepsContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onStepsFinished = onStepsFinished,
        onLeaveSteps = onLeaveSteps,
        modifier = modifier,
    )
}

@Composable
fun OnboardingStepsContent(
    uiState: OnboardingState,
    onEvent: (OnboardingEvent) -> Unit,
    onStepsFinished: () -> Unit,
    onLeaveSteps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnEvent by rememberUpdatedState(onEvent)
    val pagerState = rememberPagerState(initialPage = uiState.currentPage.ordinal) { OnboardingPage.entries.size }

    // The ViewModel's page is the source of truth: button navigation moves the pager to it.
    LaunchedEffect(uiState.currentPage) {
        val target = uiState.currentPage.ordinal
        if (pagerState.currentPage != target || pagerState.currentPageOffsetFraction != 0f) {
            pagerState.animateScrollToPage(target)
        }
    }

    // User swipes are reported back once the pager settles. Only drags count, so a settle caused
    // by the programmatic animation above can never overwrite a newer page the ViewModel asked for.
    LaunchedEffect(pagerState) {
        var userDragged = false
        launch {
            pagerState.interactionSource.interactions.collect { if (it is DragInteraction.Start) userDragged = true }
        }
        snapshotFlow { pagerState.settledPage }.collect { page ->
            if (userDragged) {
                userDragged = false
                currentOnEvent(OnboardingEvent.PageSwiped(page))
            }
        }
    }

    val back = { onEvent(OnboardingEvent.Back(onLeaveSteps)) }
    // System Back follows the same order as the Back button; on the first page it pops to Welcome.
    BackHandler(enabled = uiState.currentPage != OnboardingPage.FEATURE_INTRO) { back() }

    AdaptiveLayout(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) { adaptive ->
        Column(Modifier.fillMaxSize()) {
            OnboardingBarContainer {
                OnboardingHeader(
                    step = uiState.currentPage.preferenceStep,
                    stepCount = OnboardingPage.PREFERENCE_STEP_COUNT,
                    onBack = back,
                    onSkip = { onEvent(OnboardingEvent.Skip(onStepsFinished)) },
                )
            }
            HorizontalPager(
                state = pagerState,
                key = { OnboardingPage.entries[it].name },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag(ONBOARDING_PAGER_TAG),
            ) { index ->
                val prefs = uiState.preferences
                when (OnboardingPage.entries[index]) {
                    OnboardingPage.FEATURE_INTRO -> FeatureIntroductionPage(adaptive)
                    OnboardingPage.DIETARY -> DietaryPreferencesPage(
                        adaptive = adaptive,
                        selected = prefs.dietaryPreferences,
                        onToggle = { onEvent(OnboardingEvent.ToggleDietaryPreference(it)) },
                    )
                    OnboardingPage.GOALS -> CookingGoalsPage(
                        adaptive = adaptive,
                        selected = prefs.cookingGoals,
                        onToggle = { onEvent(OnboardingEvent.ToggleCookingGoal(it)) },
                    )
                    OnboardingPage.EXPERIENCE -> CookingExperiencePage(
                        selected = prefs.cookingExperience,
                        onSelect = { onEvent(OnboardingEvent.SelectCookingExperience(it)) },
                    )
                }
            }
            OnboardingBarContainer {
                OnboardingNavigationBar(
                    onContinue = { onEvent(OnboardingEvent.Continue(onStepsFinished)) },
                    onBack = if (uiState.currentPage == OnboardingPage.FEATURE_INTRO) null else back,
                )
            }
        }
    }
}

@Preview(name = "Dietary – Compact", widthDp = 360, heightDp = 760)
@Preview(name = "Dietary – Expanded", widthDp = 1024, heightDp = 768)
@Composable
private fun OnboardingStepsPreview() {
    ChefAiTheme {
        OnboardingStepsContent(
            uiState = OnboardingState(currentPage = OnboardingPage.DIETARY),
            onEvent = {},
            onStepsFinished = {},
            onLeaveSteps = {},
        )
    }
}
