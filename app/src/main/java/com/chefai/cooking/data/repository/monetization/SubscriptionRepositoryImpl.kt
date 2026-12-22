package com.chefai.cooking.data.repository.monetization

import com.chefai.cooking.BuildConfig
import com.chefai.cooking.data.source.billing.BillingStore
import com.chefai.cooking.data.source.billing.PurchaseResult
import com.chefai.cooking.data.source.billing.StorePurchase
import com.chefai.cooking.data.source.remote.apiCall
import com.chefai.cooking.data.source.remote.backend.BackendIdentity
import com.chefai.cooking.data.source.remote.backend.ChefAiApi
import com.chefai.cooking.data.source.remote.backend.VerifyPurchaseDto
import com.chefai.cooking.domain.model.common.AppErrorKind
import com.chefai.cooking.domain.model.common.AppException
import com.chefai.cooking.domain.model.monetization.SubscribeOutcome
import com.chefai.cooking.domain.model.monetization.SubscriptionPlan
import com.chefai.cooking.domain.model.monetization.UsageStatus
import com.chefai.cooking.domain.repository.monetization.SubscriptionRepository
import javax.inject.Inject

class SubscriptionRepositoryImpl @Inject constructor(
    private val store: BillingStore,
    private val api: ChefAiApi,
    private val identity: BackendIdentity,
    private val usageRepository: UsageRepositoryImpl,
) : SubscriptionRepository {

    override val isTestStore: Boolean = BuildConfig.USE_TEST_STORE

    override suspend fun getPlans(): Result<List<SubscriptionPlan>> = apiCall {
        store.getPlans().ifEmpty { throw AppException(AppErrorKind.SERVICE_UNAVAILABLE) }
    }

    override suspend fun subscribe(productId: String): Result<SubscribeOutcome> = apiCall {
        when (val result = store.purchase(productId)) {
            is PurchaseResult.Purchased -> {
                verify(result.purchase)
                SubscribeOutcome.ACTIVE
            }
            PurchaseResult.Pending -> SubscribeOutcome.PENDING
            PurchaseResult.Cancelled -> SubscribeOutcome.CANCELLED
        }
    }

    override suspend fun restore(): Result<Boolean> = apiCall {
        val results = store.getOwnedPurchases().map { purchase -> apiCall { verify(purchase) } }
        // One verified purchase is enough; otherwise explain why the owned ones were refused.
        when {
            results.any { it.isSuccess } -> true
            results.isEmpty() -> false
            else -> throw results.first().exceptionOrNull()!!
        }
    }

    /** Entitlement comes from the backend; acknowledging only tells the store the purchase was delivered. */
    private suspend fun verify(purchase: StorePurchase): UsageStatus {
        val usage = api.verifyPurchase(identity.authorization(), VerifyPurchaseDto(purchase.token))
        store.acknowledge(purchase)
        return usageRepository.update(usage)
    }
}
