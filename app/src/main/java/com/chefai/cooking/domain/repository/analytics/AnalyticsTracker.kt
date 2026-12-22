package com.chefai.cooking.domain.repository.analytics

import com.chefai.cooking.domain.model.analytics.AnalyticsEvent

interface AnalyticsTracker {
    fun log(event: AnalyticsEvent)

    /** Reports a handled but unexpected failure. */
    fun recordError(error: Throwable)
}
