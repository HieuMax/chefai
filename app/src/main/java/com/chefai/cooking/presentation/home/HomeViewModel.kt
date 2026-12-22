package com.chefai.cooking.presentation.home

import androidx.lifecycle.viewModelScope
import com.chefai.cooking.domain.usecase.home.HomeUseCase
import com.chefai.cooking.presentation.base.BaseViewModel
import com.chefai.cooking.presentation.base.IBaseEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalTime
import javax.inject.Inject

/**
 * Loads Home's recipes once, when Home is first shown. The instance lives as long as Home's
 * back-stack entry (kept when switching tabs), so returning to Home does not reload (F02 §12).
 *
 * The greeting is independent of loading: it is refreshed each time Home comes on screen and at
 * every day-period boundary while it stays visible ([HomeEvent.ScreenStarted] / [HomeEvent.ScreenStopped]).
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeUseCase: HomeUseCase,
    private val clock: Clock,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(HomeState(dayPeriod = currentDayPeriod()))
    val uiState: StateFlow<HomeState> = _uiState.asStateFlow()

    init {
        load()
    }

    override fun onEvent(baseEvent: IBaseEvent) {
        when (baseEvent as HomeEvent) {
            HomeEvent.Retry -> if (_uiState.value.content != HomeContentState.Loading) load()
            HomeEvent.ScreenStarted -> startGreetingUpdates()
            HomeEvent.ScreenStopped -> stopGreetingUpdates()
        }
    }

    private var greetingJob: Job? = null

    private fun startGreetingUpdates() {
        greetingJob?.cancel()
        greetingJob = viewModelScope.launch {
            while (true) {
                val now = LocalTime.now(clock)
                _uiState.update { it.copy(dayPeriod = DayPeriod.from(now)) }
                // +1 ms so rounding never wakes the loop just before the boundary.
                delay(DayPeriod.timeUntilNextChange(now).toMillis() + 1)
            }
        }
    }

    private fun stopGreetingUpdates() {
        greetingJob?.cancel()
        greetingJob = null
    }

    private fun load() {
        _uiState.update { it.copy(content = HomeContentState.Loading) }
        viewModelScope.launch {
            val content = try {
                homeUseCase.getHomeContent().fold(
                    onSuccess = { recipes ->
                        if (recipes.isEmpty) {
                            HomeContentState.Empty
                        } else {
                            HomeContentState.Success(featured = recipes.featured, recommended = recipes.recommended)
                        }
                    },
                    onFailure = { HomeContentState.Error },
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Unexpected (e.g. preferences unreadable): show the retryable error, never the raw message.
                HomeContentState.Error
            }
            _uiState.update { it.copy(content = content) }
        }
    }

    private fun currentDayPeriod(): DayPeriod = DayPeriod.from(LocalTime.now(clock))
}
