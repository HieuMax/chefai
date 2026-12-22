package com.chefai.cooking.domain.repository.monetization

import com.chefai.cooking.domain.model.monetization.RewardOutcome
import com.chefai.cooking.domain.model.monetization.SubscribeOutcome
import com.chefai.cooking.domain.model.monetization.SubscriptionPlan
import com.chefai.cooking.domain.model.monetization.UsageStatus
import kotlinx.coroutines.flow.StateFlow

interface UsageRepository {
    /** Last status received from the backend; null until the first response. */
    val usage: StateFlow<UsageStatus?>

    suspend fun refresh(): Result<UsageStatus>
}

interface SubscriptionRepository {
    /** True when purchases are simulated (debug builds without Play Console products). */
    val isTestStore: Boolean

    suspend fun getPlans(): Result<List<SubscriptionPlan>>

    /** Runs the store's purchase flow, then has the backend verify it before reporting ACTIVE. */
    suspend fun subscribe(productId: String): Result<SubscribeOutcome>

    /** Re-verifies purchases the store account owns. True when one of them is active. */
    suspend fun restore(): Result<Boolean>
}

interface RewardRepository {
    /** Loads an ad ahead of time so it opens without a wait. */
    fun preload()

    /** Shows one rewarded ad. Credits are added by the backend, never by the app. */
    suspend fun watchAdForCredits(): Result<RewardOutcome>
}
