package com.chefai.cooking.data.repository.analytics

import android.os.Bundle
import android.util.Log
import com.chefai.cooking.BuildConfig
import com.chefai.cooking.data.source.remote.firebase.FirebaseServices
import com.chefai.cooking.domain.model.analytics.AnalyticsEvent
import com.chefai.cooking.domain.repository.analytics.AnalyticsTracker
import javax.inject.Inject

/** Google Analytics and Crashlytics; debug builds also print to Logcat (tag ChefAiAnalytics). */
class FirebaseAnalyticsTracker @Inject constructor(
    private val firebase: FirebaseServices,
) : AnalyticsTracker {

    override fun log(event: AnalyticsEvent) {
        if (BuildConfig.DEBUG) Log.d(TAG, "${event.name} ${event.params}")
        val params = Bundle().apply { event.params.forEach { (key, value) -> putString(key, value) } }
        firebase.analytics?.logEvent(event.name, params)
    }

    override fun recordError(error: Throwable) {
        if (BuildConfig.DEBUG) Log.w(TAG, "Handled error", error)
        firebase.crashlytics?.recordException(error)
    }

    private companion object {
        const val TAG = "ChefAiAnalytics"
    }
}
