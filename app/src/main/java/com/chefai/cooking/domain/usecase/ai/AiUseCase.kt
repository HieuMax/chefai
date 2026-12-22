package com.chefai.cooking.domain.usecase.ai

import com.chefai.cooking.domain.model.ai.AssistantContext
import com.chefai.cooking.domain.model.ai.AssistantReply
import com.chefai.cooking.domain.model.ai.ChatMessage
import com.chefai.cooking.domain.model.ai.RecipeGenerationRequest
import com.chefai.cooking.domain.model.ai.RecognizedIngredient
import com.chefai.cooking.domain.model.analytics.AnalyticsEvent
import com.chefai.cooking.domain.model.common.AppErrorKind
import com.chefai.cooking.domain.model.common.errorKind
import com.chefai.cooking.domain.model.recipe.RecipeDetails
import com.chefai.cooking.domain.repository.ai.AiChefRepository
import com.chefai.cooking.domain.repository.analytics.AnalyticsTracker
import javax.inject.Inject

data class AiUseCase @Inject constructor(
    val generateRecipe: GenerateRecipe,
    val recognizeIngredients: RecognizeIngredients,
    val askAssistant: AskAssistant,
)

class GenerateRecipe @Inject constructor(
    private val repository: AiChefRepository,
    private val analytics: AnalyticsTracker,
) {
    suspend operator fun invoke(request: RecipeGenerationRequest): Result<RecipeDetails> =
        repository.generateRecipe(request)
            .onSuccess { analytics.log(AnalyticsEvent.RecipeGenerated(request.ingredients.size)) }
            .onFailure { analytics.logAiFailure("generator", it) }
}

class RecognizeIngredients @Inject constructor(
    private val repository: AiChefRepository,
    private val analytics: AnalyticsTracker,
) {
    suspend operator fun invoke(imageUri: String): Result<List<RecognizedIngredient>> =
        repository.recognizeIngredients(imageUri)
            .onSuccess { analytics.log(AnalyticsEvent.IngredientsScanned(it.size)) }
            .onFailure { analytics.logAiFailure("scanner", it) }
}

class AskAssistant @Inject constructor(
    private val repository: AiChefRepository,
    private val analytics: AnalyticsTracker,
) {
    suspend operator fun invoke(messages: List<ChatMessage>, context: AssistantContext?): Result<AssistantReply> =
        repository.askAssistant(messages, context)
            .onSuccess { analytics.log(AnalyticsEvent.AssistantAnswered) }
            .onFailure { analytics.logAiFailure("assistant", it) }
}

private fun AnalyticsTracker.logAiFailure(feature: String, error: Throwable) {
    log(AnalyticsEvent.AiFailed(feature, error.errorKind.name.lowercase()))
    if (error.errorKind == AppErrorKind.QUOTA_EXHAUSTED) log(AnalyticsEvent.QuotaExhausted)
    // Quota and offline failures are part of normal use; only service failures need investigating.
    if (error.errorKind == AppErrorKind.SERVICE_UNAVAILABLE) recordError(error)
}
