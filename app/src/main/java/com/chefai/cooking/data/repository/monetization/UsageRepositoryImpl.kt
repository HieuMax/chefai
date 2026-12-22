package com.chefai.cooking.data.repository.monetization

import com.chefai.cooking.data.source.remote.apiCall
import com.chefai.cooking.data.source.remote.backend.BackendIdentity
import com.chefai.cooking.data.source.remote.backend.ChefAiApi
import com.chefai.cooking.data.source.remote.backend.UsageDto
import com.chefai.cooking.domain.model.monetization.ActiveSubscription
import com.chefai.cooking.domain.model.monetization.SubscriptionTier
import com.chefai.cooking.domain.model.monetization.UsageStatus
import com.chefai.cooking.domain.repository.monetization.UsageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UsageRepositoryImpl @Inject constructor(
    private val api: ChefAiApi,
    private val identity: BackendIdentity,
) : UsageRepository {

    private val _usage = MutableStateFlow<UsageStatus?>(null)
    override val usage: StateFlow<UsageStatus?> = _usage.asStateFlow()

    override suspend fun refresh(): Result<UsageStatus> = apiCall { update(api.getUsage(identity.authorization())) }

    /** Every backend response that changes usage includes the new status, so no extra request is needed. */
    fun update(dto: UsageDto): UsageStatus = dto.toDomain().also { _usage.value = it }

    /** The next account must never see the previous one's plan. */
    fun clear() {
        _usage.value = null
    }

    private fun UsageDto.toDomain() = UsageStatus(
        tier = if (tier == "PREMIUM") SubscriptionTier.PREMIUM else SubscriptionTier.FREE,
        limit = limit,
        remaining = remaining,
        resetAt = Instant.ofEpochMilli(resetAt),
        subscription = subscription?.let {
            ActiveSubscription(it.productId, Instant.ofEpochMilli(it.expiresAt), it.autoRenewing)
        },
        rewardCredits = reward.credits,
        rewardsRemainingToday = reward.remainingToday,
    )
}
