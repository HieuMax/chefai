package com.chefai.cooking.domain.repository.config

import com.chefai.cooking.domain.model.monetization.BillingPeriod

/** Values product owners can change without an app release. Safe defaults apply when offline. */
interface RemoteSettings {
    val rewardedAdsEnabled: Boolean
    val paywallDefaultPlan: BillingPeriod
}
