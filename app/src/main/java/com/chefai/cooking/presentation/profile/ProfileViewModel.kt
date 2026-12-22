package com.chefai.cooking.presentation.profile

import androidx.lifecycle.viewModelScope
import com.chefai.cooking.domain.model.account.Account
import com.chefai.cooking.domain.model.common.AppErrorKind
import com.chefai.cooking.domain.model.common.errorKind
import com.chefai.cooking.domain.model.monetization.UsageStatus
import com.chefai.cooking.domain.model.onboarding.OnboardingPreferences
import com.chefai.cooking.domain.usecase.account.AccountUseCase
import com.chefai.cooking.domain.usecase.monetization.MonetizationUseCase
import com.chefai.cooking.domain.usecase.onboarding.OnboardingUseCase
import com.chefai.cooking.presentation.base.BaseViewModel
import com.chefai.cooking.presentation.base.IBaseEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileState(
    val account: Account = Account.Guest,
    val canSignIn: Boolean = false,
    val usage: UsageStatus? = null,
    val preferences: OnboardingPreferences = OnboardingPreferences(),
    val isBusy: Boolean = false,
    val error: AppErrorKind? = null,
)

sealed class ProfileEvent : IBaseEvent {
    data object Shown : ProfileEvent()
    data class GoogleSignInFinished(val result: GoogleSignInResult) : ProfileEvent()
    data object SignOut : ProfileEvent()
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val accountUseCase: AccountUseCase,
    private val monetizationUseCase: MonetizationUseCase,
    onboardingUseCase: OnboardingUseCase,
) : BaseViewModel() {

    private data class Operation(val isBusy: Boolean = false, val error: AppErrorKind? = null)

    private val operation = MutableStateFlow(Operation())

    val uiState: StateFlow<ProfileState> = combine(
        accountUseCase.observeAccount(),
        monetizationUseCase.observeUsage(),
        onboardingUseCase.observeOnboardingState(),
        operation,
    ) { account, credits, onboarding, operation ->
        ProfileState(
            account = account,
            canSignIn = accountUseCase.observeAccount.isSignInAvailable,
            usage = credits?.usage,
            preferences = onboarding.preferences,
            isBusy = operation.isBusy,
            error = operation.error,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), ProfileState())

    override fun onEvent(baseEvent: IBaseEvent) {
        when (val event = baseEvent as ProfileEvent) {
            ProfileEvent.Shown -> viewModelScope.launch { monetizationUseCase.refreshUsage() }
            is ProfileEvent.GoogleSignInFinished -> when (val result = event.result) {
                is GoogleSignInResult.Success ->
                    run { accountUseCase.signInWithGoogle(result.idToken).exceptionOrNull()?.errorKind }
                GoogleSignInResult.Cancelled -> Unit
                GoogleSignInResult.Failed -> operation.value = Operation(error = AppErrorKind.SERVICE_UNAVAILABLE)
            }
            ProfileEvent.SignOut -> run {
                accountUseCase.signOut()
                null
            }
        }
    }

    /** Runs one account operation at a time; [action] returns its error, if any. */
    private fun run(action: suspend () -> AppErrorKind?) {
        if (operation.value.isBusy) return
        operation.value = Operation(isBusy = true)
        viewModelScope.launch { operation.value = Operation(error = action()) }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
