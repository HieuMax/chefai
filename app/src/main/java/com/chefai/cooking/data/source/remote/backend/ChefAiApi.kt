package com.chefai.cooking.data.source.remote.backend

import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

/** ChefAI backend (see backend/README.md). Every call carries the user's identity token. */
interface ChefAiApi {

    @GET("api/v1/usage")
    suspend fun getUsage(@Header("Authorization") auth: String): UsageDto

    @POST("api/v1/recipes/generate")
    suspend fun generateRecipe(@Header("Authorization") auth: String, @Body body: GenerateRequestDto): GenerateResponseDto

    /** [image] carries its own JPEG content type. */
    @POST("api/v1/ingredients/recognize")
    suspend fun recognizeIngredients(@Header("Authorization") auth: String, @Body image: RequestBody): RecognizeResponseDto

    @POST("api/v1/cooking-assistant/messages")
    suspend fun askAssistant(@Header("Authorization") auth: String, @Body body: ChatRequestDto): ChatResponseDto

    @POST("api/v1/subscriptions/verify")
    suspend fun verifyPurchase(@Header("Authorization") auth: String, @Body body: VerifyPurchaseDto): UsageDto

    @POST("api/v1/rewards/claims")
    suspend fun createRewardClaim(@Header("Authorization") auth: String): RewardClaimDto

    @GET("api/v1/rewards/claims/{id}")
    suspend fun getRewardClaim(@Header("Authorization") auth: String, @Path("id") claimId: String): RewardClaimStatusDto
}
