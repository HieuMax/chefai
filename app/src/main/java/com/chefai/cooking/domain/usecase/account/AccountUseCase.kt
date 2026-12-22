package com.chefai.cooking.domain.usecase.account

import com.chefai.cooking.domain.model.account.Account
import com.chefai.cooking.domain.model.analytics.AnalyticsEvent
import com.chefai.cooking.domain.model.onboarding.OnboardingPreferences
import com.chefai.cooking.domain.repository.account.AuthRepository
import com.chefai.cooking.domain.repository.analytics.AnalyticsTracker
import com.chefai.cooking.domain.repository.favorite.FavoriteRepository
import com.chefai.cooking.domain.repository.monetization.UsageRepository
import com.chefai.cooking.domain.repository.onboarding.OnboardingRepository
import com.chefai.cooking.domain.repository.sync.SyncRepository
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

data class AccountUseCase @Inject constructor(
    val observeAccount: ObserveAccount,
    val signInWithGoogle: SignInWithGoogle,
    val signOut: SignOut,
    val updatePreferences: UpdatePreferences,
)

class ObserveAccount @Inject constructor(
    private val authRepository: AuthRepository,
) {
    val isSignInAvailable: Boolean get() = authRepository.isSignInAvailable

    operator fun invoke(): StateFlow<Account> = authRepository.account
}

/** Signs in, brings the guest's favorites along and starts the first cloud sync. */
class SignInWithGoogle @Inject constructor(
    private val authRepository: AuthRepository,
    private val favoriteRepository: FavoriteRepository,
    private val usageRepository: UsageRepository,
    private val syncRepository: SyncRepository,
    private val analytics: AnalyticsTracker,
) {
    suspend operator fun invoke(googleIdToken: String): Result<Account.SignedIn> =
        authRepository.signInWithGoogle(googleIdToken)
            .onSuccess { account ->
                analytics.log(AnalyticsEvent.SignedIn)
                favoriteRepository.moveGuestFavoritesTo(account.uid)
                syncRepository.requestSync()
                usageRepository.refresh()
            }
            .onFailure(analytics::recordError)
}

/** Local favorites stay on the device under the account and reappear at the next sign-in. */
class SignOut @Inject constructor(
    private val authRepository: AuthRepository,
    private val syncRepository: SyncRepository,
    private val usageRepository: UsageRepository,
) {
    suspend operator fun invoke() {
        syncRepository.stop()
        authRepository.signOut()
        usageRepository.refresh()
    }
}

/** Same storage as onboarding, so there is one source of truth for preferences (F13 §6). */
class UpdatePreferences @Inject constructor(
    private val onboardingRepository: OnboardingRepository,
    private val syncRepository: SyncRepository,
) {
    suspend operator fun invoke(preferences: OnboardingPreferences): Result<Unit> =
        onboardingRepository.completeOnboarding(preferences).onSuccess { syncRepository.onPreferencesChanged() }
}
