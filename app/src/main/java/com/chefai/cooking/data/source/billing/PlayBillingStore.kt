package com.chefai.cooking.data.source.billing

import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClient.BillingResponseCode
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import com.chefai.cooking.data.source.platform.CurrentActivityHolder
import com.chefai.cooking.domain.model.common.AppErrorKind
import com.chefai.cooking.domain.model.common.AppException
import com.chefai.cooking.domain.model.monetization.BillingPeriod
import com.chefai.cooking.domain.model.monetization.SubscriptionPlan
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/** Google Play Billing for the two Premium subscriptions. */
@Singleton
class PlayBillingStore @Inject constructor(
    @ApplicationContext context: Context,
    private val activityHolder: CurrentActivityHolder,
) : BillingStore {

    /** Completed by the purchase listener; one purchase flow runs at a time. */
    @Volatile
    private var purchaseUpdate: CompletableDeferred<Pair<BillingResult, List<Purchase>>>? = null

    private val connectionLock = Mutex()
    private val purchaseLock = Mutex()

    private val client = BillingClient.newBuilder(context)
        // A purchase that finishes outside a running flow is picked up by getOwnedPurchases at the next start.
        .setListener { result, purchases -> purchaseUpdate?.complete(result to purchases.orEmpty()) }
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .enableAutoServiceReconnection()
        .build()

    override suspend fun getPlans(): List<SubscriptionPlan> = queryProducts().mapNotNull { it.toPlan() }

    override suspend fun purchase(productId: String): PurchaseResult = purchaseLock.withLock {
        val product = queryProducts().firstOrNull { it.productId == productId }
        val offer = product?.basePlanOffer() ?: throw unavailable()
        val activity = activityHolder.activity ?: throw unavailable()
        val params = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(product)
                        .setOfferToken(offer.offerToken)
                        .build(),
                ),
            )
            .build()

        val update = CompletableDeferred<Pair<BillingResult, List<Purchase>>>()
        purchaseUpdate = update
        val (result, purchases) = try {
            val launch = withContext(Dispatchers.Main) { client.launchBillingFlow(activity, params) }
            if (launch.responseCode == BillingResponseCode.OK) update.await() else launch to emptyList()
        } finally {
            purchaseUpdate = null
        }

        when (result.responseCode) {
            BillingResponseCode.OK -> {
                val purchase = purchases.firstOrNull { productId in it.products } ?: throw unavailable()
                if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                    PurchaseResult.Purchased(purchase.toStorePurchase())
                } else {
                    PurchaseResult.Pending
                }
            }
            BillingResponseCode.USER_CANCELED -> PurchaseResult.Cancelled
            // Bought earlier (e.g. on another device): continue with the purchase the account owns.
            BillingResponseCode.ITEM_ALREADY_OWNED ->
                getOwnedPurchases().firstOrNull()?.let(PurchaseResult::Purchased) ?: throw unavailable()
            else -> throw result.toException()
        }
    }

    override suspend fun getOwnedPurchases(): List<StorePurchase> {
        connect()
        val params = QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build()
        val result = client.queryPurchasesAsync(params)
        result.billingResult.requireOk()
        return result.purchasesList
            .filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }
            .map { it.toStorePurchase() }
    }

    override suspend fun acknowledge(purchase: StorePurchase) {
        if (!purchase.needsAcknowledgement) return
        connect()
        client.acknowledgePurchase(
            AcknowledgePurchaseParams.newBuilder().setPurchaseToken(purchase.token).build(),
        ).requireOk()
    }

    private suspend fun queryProducts(): List<ProductDetails> {
        connect()
        val products = listOf(PremiumProducts.MONTHLY, PremiumProducts.YEARLY).map {
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(it)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        val result = client.queryProductDetails(QueryProductDetailsParams.newBuilder().setProductList(products).build())
        result.billingResult.requireOk()
        return result.productDetailsList.orEmpty()
    }

    private suspend fun connect() = connectionLock.withLock {
        if (client.isReady) return@withLock
        val setup = CompletableDeferred<BillingResult>()
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                setup.complete(result)
            }

            override fun onBillingServiceDisconnected() {
                setup.complete(
                    BillingResult.newBuilder().setResponseCode(BillingResponseCode.SERVICE_DISCONNECTED).build(),
                )
            }
        })
        setup.await().requireOk()
    }

    /** The plain base plan, without a trial or introductory offer (none are planned yet). */
    private fun ProductDetails.basePlanOffer() = subscriptionOfferDetails?.firstOrNull { it.offerId == null }

    private fun ProductDetails.toPlan(): SubscriptionPlan? {
        val price = basePlanOffer()?.pricingPhases?.pricingPhaseList?.lastOrNull() ?: return null
        return SubscriptionPlan(
            productId = productId,
            period = if (productId == PremiumProducts.YEARLY) BillingPeriod.YEARLY else BillingPeriod.MONTHLY,
            formattedPrice = price.formattedPrice,
            priceMicros = price.priceAmountMicros,
        )
    }

    private fun Purchase.toStorePurchase() = StorePurchase(purchaseToken, needsAcknowledgement = !isAcknowledged)

    private fun BillingResult.requireOk() {
        if (responseCode != BillingResponseCode.OK) throw toException()
    }

    private fun BillingResult.toException(): AppException {
        val kind = when (responseCode) {
            BillingResponseCode.NETWORK_ERROR -> AppErrorKind.OFFLINE
            else -> AppErrorKind.SERVICE_UNAVAILABLE
        }
        return AppException(kind, IllegalStateException("Billing response $responseCode: $debugMessage"))
    }

    private fun unavailable() = AppException(AppErrorKind.SERVICE_UNAVAILABLE)
}
