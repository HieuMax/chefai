package com.chefai.cooking.data.source.billing

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.chefai.cooking.domain.model.monetization.BillingPeriod
import com.chefai.cooking.domain.model.monetization.SubscriptionPlan
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import java.util.UUID
import javax.inject.Inject

/**
 * Debug-only stand-in for Google Play, used until the products exist in Play Console. No money is
 * involved, and the backend accepts its tokens only in demo mode. Verification, entitlement and
 * restore run through the same code as real purchases.
 */
class TestBillingStore @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : BillingStore {

    override suspend fun getPlans(): List<SubscriptionPlan> = listOf(
        SubscriptionPlan(PremiumProducts.MONTHLY, BillingPeriod.MONTHLY, "$4.99", 4_990_000),
        SubscriptionPlan(PremiumProducts.YEARLY, BillingPeriod.YEARLY, "$29.99", 29_990_000),
    )

    override suspend fun purchase(productId: String): PurchaseResult {
        delay(STORE_DELAY_MS)
        val token = "test-store:$productId:${System.currentTimeMillis()}:${UUID.randomUUID()}"
        dataStore.edit { it[TOKEN] = token }
        return PurchaseResult.Purchased(StorePurchase(token, needsAcknowledgement = false))
    }

    override suspend fun getOwnedPurchases(): List<StorePurchase> =
        listOfNotNull(dataStore.data.first()[TOKEN]).map { StorePurchase(it, needsAcknowledgement = false) }

    override suspend fun acknowledge(purchase: StorePurchase) = Unit

    private companion object {
        val TOKEN = stringPreferencesKey("test_store_purchase_token")
        const val STORE_DELAY_MS = 800L
    }
}
