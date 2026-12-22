package com.chefai.cooking.presentation.home

import com.chefai.cooking.domain.model.onboarding.DietaryPreference.VEGAN
import com.chefai.cooking.domain.model.onboarding.OnboardingPreferences
import com.chefai.cooking.domain.model.onboarding.OnboardingState
import com.chefai.cooking.domain.usecase.home.GetHomeContent
import com.chefai.cooking.domain.usecase.home.HomeUseCase
import com.chefai.cooking.testutil.FakeOnboardingRepository
import com.chefai.cooking.testutil.FakeRecipeRepository
import com.chefai.cooking.testutil.MainDispatcherRule
import com.chefai.cooking.testutil.recipe
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    // Standard dispatcher so the Loading state is observable before the load completes.
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    private val featured = listOf(recipe("f1"), recipe("f2"))
    private val recommended = listOf(recipe("r1"), recipe("r2", VEGAN))

    private fun createViewModel(
        recipes: FakeRecipeRepository = FakeRecipeRepository(featured, recommended),
        onboarding: FakeOnboardingRepository = FakeOnboardingRepository(OnboardingState(isCompleted = true)),
        hour: Int = 9,
        clock: Clock = Clock.fixed(Instant.parse("2026-12-22T%02d:00:00Z".format(hour)), ZoneOffset.UTC),
    ) = HomeViewModel(HomeUseCase(GetHomeContent(recipes, onboarding)), clock)

    /** A clock the test moves by hand, alongside the dispatcher's virtual time. */
    private class SettableClock(var time: String) : Clock() {
        override fun getZone(): ZoneId = ZoneOffset.UTC
        override fun withZone(zone: ZoneId?): Clock = this
        override fun instant(): Instant = Instant.parse("2026-12-22T${time}:00Z")
    }

    @Test
    fun startsInLoading_thenShowsContent() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel()
        assertEquals(HomeContentState.Loading, vm.uiState.value.content)
        advanceUntilIdle()
        assertEquals(HomeContentState.Success(featured, recommended), vm.uiState.value.content)
    }

    @Test
    fun recommendedIsFilteredBySavedDiets() = runTest(mainDispatcherRule.dispatcher) {
        val onboarding = FakeOnboardingRepository(
            OnboardingState(isCompleted = true, preferences = OnboardingPreferences(dietaryPreferences = setOf(VEGAN))),
        )
        val vm = createViewModel(onboarding = onboarding)
        advanceUntilIdle()
        assertEquals(HomeContentState.Success(featured, listOf(recommended[1])), vm.uiState.value.content)
    }

    @Test
    fun noRecipes_showsEmpty() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel(recipes = FakeRecipeRepository())
        advanceUntilIdle()
        assertEquals(HomeContentState.Empty, vm.uiState.value.content)
    }

    @Test
    fun featuredOnly_isSuccessWithEmptyRecommended() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel(recipes = FakeRecipeRepository(featured = featured))
        advanceUntilIdle()
        assertEquals(HomeContentState.Success(featured, emptyList()), vm.uiState.value.content)
    }

    @Test
    fun loadFailure_showsError_andRetryRecovers() = runTest(mainDispatcherRule.dispatcher) {
        val recipes = FakeRecipeRepository(featured, recommended).apply { failNext = true }
        val vm = createViewModel(recipes = recipes)
        advanceUntilIdle()
        assertEquals(HomeContentState.Error, vm.uiState.value.content)

        vm.onEvent(HomeEvent.Retry)
        assertEquals(HomeContentState.Loading, vm.uiState.value.content)
        advanceUntilIdle()
        assertEquals(HomeContentState.Success(featured, recommended), vm.uiState.value.content)
    }

    @Test
    fun unexpectedException_showsError() = runTest(mainDispatcherRule.dispatcher) {
        val onboarding = FakeOnboardingRepository().apply { observeError = IllegalStateException("boom") }
        val vm = createViewModel(onboarding = onboarding)
        advanceUntilIdle()
        assertEquals(HomeContentState.Error, vm.uiState.value.content)
    }

    @Test
    fun retryWhileLoading_doesNotStartAnotherLoad() = runTest(mainDispatcherRule.dispatcher) {
        val recipes = FakeRecipeRepository(featured, recommended).apply { gate = CompletableDeferred() }
        val vm = createViewModel(recipes = recipes)
        advanceUntilIdle()
        vm.onEvent(HomeEvent.Retry)
        vm.onEvent(HomeEvent.Retry)
        recipes.gate!!.complete(Unit)
        advanceUntilIdle()
        assertEquals(1, recipes.loadCount)
        assertEquals(HomeContentState.Success(featured, recommended), vm.uiState.value.content)
    }

    @Test
    fun contentIsLoadedOnce_perViewModel() = runTest(mainDispatcherRule.dispatcher) {
        val recipes = FakeRecipeRepository(featured, recommended)
        createViewModel(recipes = recipes)
        advanceUntilIdle()
        assertEquals(1, recipes.loadCount)
    }

    @Test
    fun greetingFollowsTimeOfDay() {
        assertEquals(DayPeriod.MORNING, createViewModel(hour = 9).uiState.value.dayPeriod)
        assertEquals(DayPeriod.AFTERNOON, createViewModel(hour = 14).uiState.value.dayPeriod)
        assertEquals(DayPeriod.EVENING, createViewModel(hour = 21).uiState.value.dayPeriod)
    }

    @Test
    fun greetingRefreshesWhenHomeComesBackOnScreen_withoutReloadingRecipes() = runTest(mainDispatcherRule.dispatcher) {
        val clock = SettableClock("11:00")
        val recipes = FakeRecipeRepository(featured, recommended)
        val vm = createViewModel(recipes = recipes, clock = clock)
        advanceUntilIdle()
        assertEquals(DayPeriod.MORNING, vm.uiState.value.dayPeriod)

        clock.time = "13:00"
        vm.onEvent(HomeEvent.ScreenStarted)
        runCurrent()
        assertEquals(DayPeriod.AFTERNOON, vm.uiState.value.dayPeriod)
        assertEquals(1, recipes.loadCount)
        vm.onEvent(HomeEvent.ScreenStopped)
    }

    @Test
    fun greetingChangesAtTheBoundary_whileHomeStaysVisible() = runTest(mainDispatcherRule.dispatcher) {
        val clock = SettableClock("11:59")
        val vm = createViewModel(clock = clock)
        vm.onEvent(HomeEvent.ScreenStarted)
        runCurrent()
        assertEquals(DayPeriod.MORNING, vm.uiState.value.dayPeriod)

        clock.time = "12:00"
        advanceTimeBy(60_000)
        assertEquals(DayPeriod.MORNING, vm.uiState.value.dayPeriod)
        advanceTimeBy(2)
        assertEquals(DayPeriod.AFTERNOON, vm.uiState.value.dayPeriod)
        vm.onEvent(HomeEvent.ScreenStopped)
    }

    @Test
    fun greetingIsNotUpdated_whileHomeIsOffScreen() = runTest(mainDispatcherRule.dispatcher) {
        val clock = SettableClock("11:59")
        val vm = createViewModel(clock = clock)
        vm.onEvent(HomeEvent.ScreenStarted)
        runCurrent()
        vm.onEvent(HomeEvent.ScreenStopped)

        clock.time = "12:00"
        advanceTimeBy(120_000)
        assertEquals(DayPeriod.MORNING, vm.uiState.value.dayPeriod)
    }

    @Test
    fun timeUntilNextChange_pointsAtTheNextBoundary() {
        assertEquals(Duration.ofMinutes(1), DayPeriod.timeUntilNextChange(LocalTime.of(11, 59)))
        assertEquals(Duration.ofHours(1), DayPeriod.timeUntilNextChange(LocalTime.of(4, 0)))
        assertEquals(Duration.ofHours(6), DayPeriod.timeUntilNextChange(LocalTime.of(12, 0)))
        // After 18:00 the next change is tomorrow at 05:00.
        assertEquals(Duration.ofHours(11), DayPeriod.timeUntilNextChange(LocalTime.of(18, 0)))
        assertEquals(Duration.ofHours(6), DayPeriod.timeUntilNextChange(LocalTime.of(23, 0)))
    }

    @Test
    fun dayPeriodBoundaries() {
        assertEquals(DayPeriod.EVENING, DayPeriod.from(LocalTime.of(4, 59)))
        assertEquals(DayPeriod.MORNING, DayPeriod.from(LocalTime.of(5, 0)))
        assertEquals(DayPeriod.MORNING, DayPeriod.from(LocalTime.of(11, 59)))
        assertEquals(DayPeriod.AFTERNOON, DayPeriod.from(LocalTime.of(12, 0)))
        assertEquals(DayPeriod.AFTERNOON, DayPeriod.from(LocalTime.of(17, 59)))
        assertEquals(DayPeriod.EVENING, DayPeriod.from(LocalTime.of(18, 0)))
    }
}
