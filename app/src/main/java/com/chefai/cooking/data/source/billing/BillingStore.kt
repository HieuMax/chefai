package com.chefai.cooking.data.source.billing

import com.chefai.cooking.domain.model.monetization.SubscriptionPlan

object PremiumProducts {
    const val MONTHLY = "chefai_premium_monthly"
    const val YEARLY = "chefai_premium_yearly"
}

data class StorePurchase(val token: String, val needsAcknowledgement: Boolean)

sealed interface PurchaseResult {
    data class Purchased(val purchase: StorePurchase) : PurchaseResult
    data object Pending : PurchaseResult
    data object Cancelled : PurchaseResult
}

/** Where subscriptions are sold. Failures are thrown as AppException. */
interface BillingStore {
    suspend fun getPlans(): List<SubscriptionPlan>
    suspend fun purchase(productId: String): PurchaseResult

    /** Completed purchases owned by the store account. */
    suspend fun getOwnedPurchases(): List<StorePurchase>

    /** Must follow backend verification; Google Play refunds purchases left unacknowledged for three days. */
    suspend fun acknowledge(purchase: StorePurchase)
}
