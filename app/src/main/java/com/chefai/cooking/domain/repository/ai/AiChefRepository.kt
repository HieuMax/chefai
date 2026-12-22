package com.chefai.cooking.domain.repository.ai

import com.chefai.cooking.domain.model.ai.AssistantContext
import com.chefai.cooking.domain.model.ai.AssistantReply
import com.chefai.cooking.domain.model.ai.ChatMessage
import com.chefai.cooking.domain.model.ai.RecipeGenerationRequest
import com.chefai.cooking.domain.model.ai.RecognizedIngredient
import com.chefai.cooking.domain.model.recipe.RecipeDetails

/** AI features, all served by the backend. Each successful call uses one AI credit. */
interface AiChefRepository {
    /** The generated recipe is stored on the device, so it can be opened again by its id. */
    suspend fun generateRecipe(request: RecipeGenerationRequest): Result<RecipeDetails>

    /** [imageUri] is a content URI from the camera or the photo picker. */
    suspend fun recognizeIngredients(imageUri: String): Result<List<RecognizedIngredient>>

    suspend fun askAssistant(messages: List<ChatMessage>, context: AssistantContext?): Result<AssistantReply>
}
