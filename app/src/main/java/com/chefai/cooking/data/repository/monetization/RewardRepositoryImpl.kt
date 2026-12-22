package com.chefai.cooking.data.repository.monetization

import com.chefai.cooking.data.source.ads.AdResult
import com.chefai.cooking.data.source.ads.RewardedAdClient
import com.chefai.cooking.data.source.remote.apiCall
import com.chefai.cooking.data.source.remote.backend.BackendIdentity
import com.chefai.cooking.data.source.remote.backend.ChefAiApi
import com.chefai.cooking.domain.model.monetization.RewardOutcome
import com.chefai.cooking.domain.repository.monetization.RewardRepository
import kotlinx.coroutines.delay
import javax.inject.Inject

/**
 * Rewarded-ad flow: open a claim, show the ad with the claim id, then wait for the backend to
 * confirm it. AdMob notifies the backend directly, so a modified app cannot award itself credits.
 */
class RewardRepositoryImpl @Inject constructor(
    private val adClient: RewardedAdClient,
    private val api: ChefAiApi,
    private val identity: BackendIdentity,
    private val usageRepository: UsageRepositoryImpl,
) : RewardRepository {

    override fun preload() = adClient.preload()

    override suspend fun watchAdForCredits(): Result<RewardOutcome> = apiCall {
        val claim = api.createRewardClaim(identity.authorization())
        when (adClient.show(claim.userId, claim.claimId)) {
            AdResult.EARNED -> awaitConfirmation(claim.claimId)
            AdResult.DISMISSED -> RewardOutcome.DISMISSED
            AdResult.UNAVAILABLE -> RewardOutcome.AD_UNAVAILABLE
        }
    }

    private suspend fun awaitConfirmation(claimId: String): RewardOutcome {
        repeat(CONFIRMATION_ATTEMPTS) {
            // A failed poll says nothing about the reward, so keep asking.
            val status = apiCall { api.getRewardClaim(identity.authorization(), claimId) }.getOrNull()
            if (status?.status == "GRANTED") {
                usageRepository.update(status.usage)
                return RewardOutcome.GRANTED
            }
            delay(CONFIRMATION_INTERVAL_MS)
        }
        return RewardOutcome.PENDING
    }

    private companion object {
        const val CONFIRMATION_ATTEMPTS = 6
        const val CONFIRMATION_INTERVAL_MS = 1_000L
    }
}
