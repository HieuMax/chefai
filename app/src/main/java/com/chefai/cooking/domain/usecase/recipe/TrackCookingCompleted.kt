package com.chefai.cooking.domain.usecase.recipe

import com.chefai.cooking.domain.model.analytics.AnalyticsEvent
import com.chefai.cooking.domain.repository.analytics.AnalyticsTracker
import javax.inject.Inject

/** Analytics only: a cooking history is not kept (F06 §6). */
class TrackCookingCompleted @Inject constructor(
    private val analytics: AnalyticsTracker,
) {
    operator fun invoke() = analytics.log(AnalyticsEvent.CookingCompleted)
}
