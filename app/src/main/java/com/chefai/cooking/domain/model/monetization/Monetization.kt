package com.chefai.cooking.domain.model.monetization

import java.time.Instant

enum class SubscriptionTier { FREE, PREMIUM }

data class ActiveSubscription(
    val productId: String,
    val expiresAt: Instant,
    val autoRenewing: Boolean,
)

/**
 * The backend's view of the user's plan and AI credits. Display only: the app never uses it to
 * decide whether an AI request is allowed (F15 §7.2).
 */
data class UsageStatus(
    val tier: SubscriptionTier,
    val limit: Int,
    val remaining: Int,
    val resetAt: Instant,
    val subscription: ActiveSubscription?,
    /** Credits earned by one rewarded ad, and how many ads can still be rewarded today. */
    val rewardCredits: Int,
    val rewardsRemainingToday: Int,
) {
    val isPremium: Boolean get() = tier == SubscriptionTier.PREMIUM
}

enum class BillingPeriod { MONTHLY, YEARLY }

/** [formattedPrice] is the localized price from the store; it is never built by the app. */
data class SubscriptionPlan(
    val productId: String,
    val period: BillingPeriod,
    val formattedPrice: String,
    val priceMicros: Long,
)

object SubscriptionRules {

    /** Whole-percent saving of a year against twelve months, or null when there is none to claim. */
    fun yearlySavingPercent(plans: List<SubscriptionPlan>): Int? {
        val monthly = plans.firstOrNull { it.period == BillingPeriod.MONTHLY } ?: return null
        val yearly = plans.firstOrNull { it.period == BillingPeriod.YEARLY } ?: return null
        val yearOfMonths = monthly.priceMicros * 12
        if (yearOfMonths <= 0) return null
        return ((yearOfMonths - yearly.priceMicros) * 100 / yearOfMonths).toInt().takeIf { it > 0 }
    }
}

enum class SubscribeOutcome {
    /** Verified by the backend: Premium is on. */
    ACTIVE,

    /** Paid with a slow method; Premium starts once Google Play completes it. */
    PENDING,
    CANCELLED,
}

enum class RewardOutcome {
    GRANTED,

    /** The ad was completed, but the ad network has not confirmed it to the backend yet. */
    PENDING,

    /** Closed before the end: nothing is earned. */
    DISMISSED,
    AD_UNAVAILABLE,
}
