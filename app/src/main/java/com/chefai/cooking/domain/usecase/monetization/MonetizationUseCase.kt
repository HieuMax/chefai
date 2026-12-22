package com.chefai.cooking.domain.usecase.monetization

import com.chefai.cooking.domain.model.analytics.AnalyticsEvent
import com.chefai.cooking.domain.model.common.errorKind
import com.chefai.cooking.domain.model.monetization.BillingPeriod
import com.chefai.cooking.domain.model.monetization.RewardOutcome
import com.chefai.cooking.domain.model.monetization.SubscribeOutcome
import com.chefai.cooking.domain.model.monetization.SubscriptionPlan
import com.chefai.cooking.domain.model.monetization.UsageStatus
import com.chefai.cooking.domain.repository.analytics.AnalyticsTracker
import com.chefai.cooking.domain.repository.config.RemoteSettings
import com.chefai.cooking.domain.repository.monetization.RewardRepository
import com.chefai.cooking.domain.repository.monetization.SubscriptionRepository
import com.chefai.cooking.domain.repository.monetization.UsageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

data class MonetizationUseCase @Inject constructor(
    val observeUsage: ObserveUsage,
    val refreshUsage: RefreshUsage,
    val getPaywallOffer: GetPaywallOffer,
    val subscribe: Subscribe,
    val restorePurchases: RestorePurchases,
    val watchAdForCredits: WatchAdForCredits,
)

/** [canWatchAd] combines the backend's daily limit with the remote switch for ads. */
data class CreditStatus(val usage: UsageStatus, val canWatchAd: Boolean)

class ObserveUsage @Inject constructor(
    private val usageRepository: UsageRepository,
    private val remoteSettings: RemoteSettings,
) {
    /** Null until the backend has answered once. */
    operator fun invoke(): Flow<CreditStatus?> = usageRepository.usage.map { usage ->
        usage?.let { CreditStatus(it, it.rewardsRemainingToday > 0 && remoteSettings.rewardedAdsEnabled) }
    }
}

class RefreshUsage @Inject constructor(
    private val usageRepository: UsageRepository,
) {
    suspend operator fun invoke(): Result<UsageStatus> = usageRepository.refresh()
}

data class PaywallOffer(
    val plans: List<SubscriptionPlan>,
    val defaultPeriod: BillingPeriod,
    val isTestStore: Boolean,
)

class GetPaywallOffer @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository,
    private val remoteSettings: RemoteSettings,
    private val analytics: AnalyticsTracker,
) {
    /** [source] names the entry point, so conversion can be compared between them. */
    suspend operator fun invoke(source: String): Result<PaywallOffer> {
        analytics.log(AnalyticsEvent.PaywallViewed(source))
        return subscriptionRepository.getPlans().map {
            PaywallOffer(it, remoteSettings.paywallDefaultPlan, subscriptionRepository.isTestStore)
        }
    }
}

class Subscribe @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository,
    private val analytics: AnalyticsTracker,
) {
    suspend operator fun invoke(productId: String): Result<SubscribeOutcome> {
        analytics.log(AnalyticsEvent.PurchaseStarted(productId))
        return subscriptionRepository.subscribe(productId).also { result ->
            val outcome = result.fold({ it.name }, { "failed_${it.errorKind.name}" })
            analytics.log(AnalyticsEvent.PurchaseFinished(productId, outcome.lowercase()))
        }
    }
}

class RestorePurchases @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository,
) {
    suspend operator fun invoke(): Result<Boolean> = subscriptionRepository.restore()
}

class WatchAdForCredits @Inject constructor(
    private val rewardRepository: RewardRepository,
    private val analytics: AnalyticsTracker,
) {
    fun preload() = rewardRepository.preload()

    suspend operator fun invoke(): Result<RewardOutcome> {
        analytics.log(AnalyticsEvent.RewardAdRequested)
        return rewardRepository.watchAdForCredits().also { result ->
            val outcome = result.fold({ it.name }, { "failed_${it.errorKind.name}" })
            analytics.log(AnalyticsEvent.RewardAdFinished(outcome.lowercase()))
        }
    }
}
