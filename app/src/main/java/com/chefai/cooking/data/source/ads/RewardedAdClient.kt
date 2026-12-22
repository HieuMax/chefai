package com.chefai.cooking.data.source.ads

import android.content.Context
import com.chefai.cooking.BuildConfig
import com.chefai.cooking.data.source.platform.CurrentActivityHolder
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewarded.ServerSideVerificationOptions
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

enum class AdResult { EARNED, DISMISSED, UNAVAILABLE }

/** AdMob rewarded ads. The SDK must be used on the main thread, which also guards [loading]. */
@Singleton
class RewardedAdClient @Inject constructor(
    @ApplicationContext private val context: Context,
    private val activityHolder: CurrentActivityHolder,
    private val appScope: CoroutineScope,
) {
    private class LoadedAd(val ad: RewardedAd, val loadedAt: TimeMark)

    private var loading: Deferred<LoadedAd?>? = null

    /** Initialized on first use, off the main thread, so ads never slow down app start. */
    private val initialized = appScope.async(Dispatchers.IO, start = kotlinx.coroutines.CoroutineStart.LAZY) {
        MobileAds.initialize(context)
    }

    fun preload() {
        appScope.launch(Dispatchers.Main) { currentAd() }
    }

    /** [userId] and [claimId] reach the backend through AdMob's signed server-side callback. */
    suspend fun show(userId: String, claimId: String): AdResult = withContext(Dispatchers.Main) {
        val ad = withTimeoutOrNull(LOAD_TIMEOUT) { currentAd().await() }?.ad
        val activity = activityHolder.activity
        if (ad == null || activity == null) return@withContext AdResult.UNAVAILABLE
        // An ad can be shown once, whatever happens next.
        loading = null

        ad.setServerSideVerificationOptions(
            ServerSideVerificationOptions.Builder().setUserId(userId).setCustomData(claimId).build(),
        )
        val result = CompletableDeferred<AdResult>()
        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                result.complete(if (earned) AdResult.EARNED else AdResult.DISMISSED)
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                result.complete(AdResult.UNAVAILABLE)
            }
        }
        ad.show(activity) { earned = true }
        result.await().also { preload() }
    }

    /** The running or finished load; a failed or expired one is replaced. */
    private fun currentAd(): Deferred<LoadedAd?> {
        loading?.let { current ->
            if (!current.isCompleted) return current
            val loaded = current.getCompletedOrNull()
            if (loaded != null && loaded.loadedAt.elapsedNow() < MAX_AGE) return current
        }
        return appScope.async(Dispatchers.Main) { load() }.also { loading = it }
    }

    private suspend fun load(): LoadedAd? {
        initialized.await()
        val result = CompletableDeferred<LoadedAd?>()
        RewardedAd.load(
            context,
            BuildConfig.REWARDED_AD_UNIT_ID,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    result.complete(LoadedAd(ad, TimeSource.Monotonic.markNow()))
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    result.complete(null)
                }
            },
        )
        return result.await()
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private fun <T> Deferred<T>.getCompletedOrNull(): T? = if (isCancelled) null else getCompleted()

    private companion object {
        /** AdMob ads expire after one hour. */
        val MAX_AGE = 1.hours
        val LOAD_TIMEOUT = 15.seconds
    }
}
