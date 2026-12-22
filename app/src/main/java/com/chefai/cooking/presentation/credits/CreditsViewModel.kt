package com.chefai.cooking.presentation.credits

import androidx.lifecycle.viewModelScope
import com.chefai.cooking.domain.model.common.AppErrorKind
import com.chefai.cooking.domain.model.common.errorKind
import com.chefai.cooking.domain.model.monetization.RewardOutcome
import com.chefai.cooking.domain.usecase.monetization.CreditStatus
import com.chefai.cooking.domain.usecase.monetization.MonetizationUseCase
import com.chefai.cooking.presentation.base.BaseViewModel
import com.chefai.cooking.presentation.base.IBaseEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CreditsState(
    val status: CreditStatus? = null,
    val isWatchingAd: Boolean = false,
    val outcome: RewardOutcome? = null,
    val error: AppErrorKind? = null,
)

sealed class CreditsEvent : IBaseEvent {
    /** The offer is on screen: load usage and an ad so both are ready. */
    data object OfferShown : CreditsEvent()
    data object WatchAd : CreditsEvent()
}

/** AI credits and the rewarded-ad offer, shared by every AI screen. */
@HiltViewModel
class CreditsViewModel @Inject constructor(
    private val monetizationUseCase: MonetizationUseCase,
) : BaseViewModel() {

    private val adState = MutableStateFlow(CreditsState())

    val uiState: StateFlow<CreditsState> =
        combine(adState, monetizationUseCase.observeUsage()) { state, status -> state.copy(status = status) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CreditsState())

    init {
        viewModelScope.launch { monetizationUseCase.refreshUsage() }
    }

    override fun onEvent(baseEvent: IBaseEvent) {
        when (baseEvent as CreditsEvent) {
            CreditsEvent.OfferShown -> {
                adState.value = CreditsState(isWatchingAd = adState.value.isWatchingAd)
                if (uiState.value.status?.canWatchAd == true) monetizationUseCase.watchAdForCredits.preload()
            }
            CreditsEvent.WatchAd -> watchAd()
        }
    }

    private fun watchAd() {
        if (adState.value.isWatchingAd) return
        adState.value = CreditsState(isWatchingAd = true)
        viewModelScope.launch {
            val result = monetizationUseCase.watchAdForCredits()
            adState.update {
                CreditsState(outcome = result.getOrNull(), error = result.exceptionOrNull()?.errorKind)
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
