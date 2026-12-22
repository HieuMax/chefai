package com.chefai.cooking.presentation.home

import androidx.lifecycle.viewModelScope
import com.chefai.cooking.domain.usecase.home.HomeUseCase
import com.chefai.cooking.presentation.base.BaseViewModel
import com.chefai.cooking.presentation.base.IBaseEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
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
        }
    }

    private fun load() {
        _uiState.update { it.copy(dayPeriod = currentDayPeriod(), content = HomeContentState.Loading) }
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
