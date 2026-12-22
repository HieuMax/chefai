package com.chefai.cooking.data.repository.config

import com.chefai.cooking.data.source.remote.firebase.FirebaseServices
import com.chefai.cooking.domain.model.monetization.BillingPeriod
import com.chefai.cooking.domain.repository.config.RemoteSettings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/** Keys are defined in firebase/remoteconfig.template.json. */
@Singleton
class FirebaseRemoteSettings @Inject constructor(
    private val firebase: FirebaseServices,
) : RemoteSettings {

    override val rewardedAdsEnabled: Boolean
        get() = value(REWARDED_ADS_ENABLED) != "false"

    override val paywallDefaultPlan: BillingPeriod
        get() = if (value(PAYWALL_DEFAULT_PLAN) == "monthly") BillingPeriod.MONTHLY else BillingPeriod.YEARLY

    /** Last activated values keep applying when the fetch fails. */
    suspend fun fetch() {
        try {
            firebase.remoteConfig?.fetchAndActivate()?.await()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Offline or throttled: expected, and covered by the previous or default values.
        }
    }

    /** Empty when the key was never fetched. */
    private fun value(key: String): String = firebase.remoteConfig?.getString(key).orEmpty()

    private companion object {
        const val REWARDED_ADS_ENABLED = "rewarded_ads_enabled"
        const val PAYWALL_DEFAULT_PLAN = "paywall_default_plan"
    }
}
