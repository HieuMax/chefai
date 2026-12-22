package com.chefai.cooking.data.source.remote.backend

import kotlinx.serialization.Serializable

@Serializable
data class UsageDto(
    val tier: String,
    val limit: Int,
    val remaining: Int,
    val resetAt: Long,
    val subscription: SubscriptionDto? = null,
    val reward: RewardDto,
)

@Serializable
data class SubscriptionDto(val productId: String, val expiresAt: Long, val autoRenewing: Boolean)

@Serializable
data class RewardDto(val credits: Int, val remainingToday: Int)

@Serializable
data class GenerateRequestDto(
    val ingredients: List<String>,
    val diets: List<String>,
    val cuisine: String?,
    val maxMinutes: Int?,
    val difficulty: String?,
    val servings: Int,
    val instructions: String?,
)

@Serializable
data class GenerateResponseDto(val recipe: GeneratedRecipeDto, val usage: UsageDto)

@Serializable
data class GeneratedRecipeDto(
    val title: String,
    val description: String? = null,
    val minutes: Int? = null,
    val servings: Int? = null,
    val difficulty: String? = null,
    val ingredients: List<GeneratedIngredientDto>,
    val steps: List<String>,
)

@Serializable
data class GeneratedIngredientDto(val name: String, val quantity: String? = null)

@Serializable
data class RecognizeResponseDto(val ingredients: List<RecognizedIngredientDto>, val usage: UsageDto)

@Serializable
data class RecognizedIngredientDto(val name: String, val confident: Boolean)

@Serializable
data class ChatRequestDto(val messages: List<ChatMessageDto>, val recipe: ChatRecipeDto?)

@Serializable
data class ChatMessageDto(val role: String, val text: String)

@Serializable
data class ChatRecipeDto(
    val title: String,
    val ingredients: List<String>,
    val steps: List<String>,
    val currentStep: Int?,
)

@Serializable
data class ChatResponseDto(val reply: String, val suggestions: List<String> = emptyList(), val usage: UsageDto)

@Serializable
data class VerifyPurchaseDto(val purchaseToken: String)

/** [userId] is echoed to AdMob so its server-side callback can name the user to reward. */
@Serializable
data class RewardClaimDto(val claimId: String, val userId: String)

@Serializable
data class RewardClaimStatusDto(val status: String, val usage: UsageDto)

@Serializable
data class ErrorResponseDto(val error: ErrorDto)

@Serializable
data class ErrorDto(val code: String)
