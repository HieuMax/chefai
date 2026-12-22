package com.chefai.cooking.presentation.paywall

import androidx.lifecycle.viewModelScope
import com.chefai.cooking.domain.model.common.AppErrorKind
import com.chefai.cooking.domain.model.common.errorKind
import com.chefai.cooking.domain.model.monetization.SubscribeOutcome
import com.chefai.cooking.domain.model.monetization.SubscriptionPlan
import com.chefai.cooking.domain.model.monetization.UsageStatus
import com.chefai.cooking.domain.usecase.monetization.MonetizationUseCase
import com.chefai.cooking.presentation.base.BaseViewModel
import com.chefai.cooking.presentation.base.IBaseEvent
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PaywallNotice { PURCHASE_PENDING, NOTHING_TO_RESTORE }

data class PaywallState(
    /** Null while plans are loading, or after they failed to load ([error] is then set). */
    val plans: List<SubscriptionPlan>? = null,
    val selectedProductId: String? = null,
    val isTestStore: Boolean = false,
    /** A purchase or restore is running, including its verification by the backend. */
    val isProcessing: Boolean = false,
    val usage: UsageStatus? = null,
    val notice: PaywallNotice? = null,
    val error: AppErrorKind? = null,
)

sealed class PaywallEvent : IBaseEvent {
    data class SelectPlan(val productId: String) : PaywallEvent()
    data object Subscribe : PaywallEvent()
    data object Restore : PaywallEvent()
    data object RetryPlans : PaywallEvent()
}

/** Premium is shown as active only from the backend's usage status, never from the purchase itself. */
@HiltViewModel(assistedFactory = PaywallViewModel.Factory::class)
class PaywallViewModel @AssistedInject constructor(
    @Assisted private val source: String,
    private val monetizationUseCase: MonetizationUseCase,
) : BaseViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(source: String): PaywallViewModel
    }

    private val _uiState = MutableStateFlow(PaywallState())
    val uiState: StateFlow<PaywallState> = _uiState.asStateFlow()

    init {
        loadPlans()
        viewModelScope.launch {
            monetizationUseCase.observeUsage().collect { status -> _uiState.update { it.copy(usage = status?.usage) } }
        }
    }

    override fun onEvent(baseEvent: IBaseEvent) {
        when (val event = baseEvent as PaywallEvent) {
            is PaywallEvent.SelectPlan -> _uiState.update { it.copy(selectedProductId = event.productId) }
            PaywallEvent.Subscribe -> _uiState.value.selectedProductId?.let { productId ->
                process {
                    monetizationUseCase.subscribe(productId).map { outcome ->
                        PaywallNotice.PURCHASE_PENDING.takeIf { outcome == SubscribeOutcome.PENDING }
                    }
                }
            }
            PaywallEvent.Restore -> process {
                monetizationUseCase.restorePurchases().map { restored ->
                    PaywallNotice.NOTHING_TO_RESTORE.takeIf { !restored }
                }
            }
            PaywallEvent.RetryPlans -> loadPlans()
        }
    }

    private fun process(action: suspend () -> Result<PaywallNotice?>) {
        if (_uiState.value.isProcessing) return
        _uiState.update { it.copy(isProcessing = true, notice = null, error = null) }
        viewModelScope.launch {
            val result = action()
            _uiState.update {
                it.copy(
                    isProcessing = false,
                    notice = result.getOrNull(),
                    error = result.exceptionOrNull()?.errorKind,
                )
            }
        }
    }

    private fun loadPlans() {
        _uiState.update { it.copy(error = null) }
        viewModelScope.launch {
            monetizationUseCase.getPaywallOffer(source).fold(
                onSuccess = { offer ->
                    val selected = offer.plans.firstOrNull { it.period == offer.defaultPeriod } ?: offer.plans.first()
                    _uiState.update {
                        it.copy(
                            plans = offer.plans,
                            selectedProductId = selected.productId,
                            isTestStore = offer.isTestStore,
                        )
                    }
                },
                onFailure = { error -> _uiState.update { it.copy(error = error.errorKind) } },
            )
        }
    }
}
