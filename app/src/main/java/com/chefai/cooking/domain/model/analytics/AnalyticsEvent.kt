package com.chefai.cooking.domain.model.analytics

/**
 * Product analytics (F15 §14, F16 §14). Names are snake_case and stable. Parameters are categories
 * and counts only: no ingredients, prompts, purchase tokens or personal data.
 */
sealed class AnalyticsEvent(val name: String, val params: Map<String, String> = emptyMap()) {
    data class RecipeGenerated(val ingredientCount: Int) :
        AnalyticsEvent("ai_recipe_generated", mapOf("ingredient_count" to ingredientCount.toString()))

    data class IngredientsScanned(val count: Int) :
        AnalyticsEvent("ai_ingredients_scanned", mapOf("ingredient_count" to count.toString()))

    data object AssistantAnswered : AnalyticsEvent("ai_assistant_answered")
    data class AiFailed(val feature: String, val reason: String) :
        AnalyticsEvent("ai_request_failed", mapOf("feature" to feature, "reason" to reason))

    data object QuotaExhausted : AnalyticsEvent("quota_exhausted")
    data class PaywallViewed(val source: String) : AnalyticsEvent("paywall_viewed", mapOf("source" to source))
    data class PurchaseStarted(val productId: String) :
        AnalyticsEvent("purchase_started", mapOf("product_id" to productId))

    data class PurchaseFinished(val productId: String, val outcome: String) :
        AnalyticsEvent("purchase_finished", mapOf("product_id" to productId, "outcome" to outcome))

    data object RewardAdRequested : AnalyticsEvent("reward_ad_requested")
    data class RewardAdFinished(val outcome: String) :
        AnalyticsEvent("reward_ad_finished", mapOf("outcome" to outcome))

    data class FavoriteChanged(val saved: Boolean) :
        AnalyticsEvent("favorite_changed", mapOf("saved" to saved.toString()))

    data object CookingCompleted : AnalyticsEvent("cooking_completed")
    data object SignedIn : AnalyticsEvent("google_sign_in")
}
