package com.chefai.cooking.data.repository.ai

import com.chefai.cooking.data.repository.monetization.UsageRepositoryImpl
import com.chefai.cooking.data.source.local.db.RecipeDao
import com.chefai.cooking.data.source.local.db.RecipeEntity
import com.chefai.cooking.data.source.local.image.ScanImageReader
import com.chefai.cooking.data.source.local.recipe.toStored
import com.chefai.cooking.data.source.remote.apiCall
import com.chefai.cooking.data.source.remote.backend.BackendIdentity
import com.chefai.cooking.data.source.remote.backend.ChatMessageDto
import com.chefai.cooking.data.source.remote.backend.ChatRecipeDto
import com.chefai.cooking.data.source.remote.backend.ChatRequestDto
import com.chefai.cooking.data.source.remote.backend.ChefAiApi
import com.chefai.cooking.data.source.remote.backend.GenerateRequestDto
import com.chefai.cooking.data.source.remote.backend.GeneratedRecipeDto
import com.chefai.cooking.domain.model.ai.AssistantContext
import com.chefai.cooking.domain.model.ai.AssistantReply
import com.chefai.cooking.domain.model.ai.ChatMessage
import com.chefai.cooking.domain.model.ai.RecipeGenerationRequest
import com.chefai.cooking.domain.model.ai.RecognizedIngredient
import com.chefai.cooking.domain.model.common.AppErrorKind
import com.chefai.cooking.domain.model.common.AppException
import com.chefai.cooking.domain.model.onboarding.DietaryPreference
import com.chefai.cooking.domain.model.recipe.Recipe
import com.chefai.cooking.domain.model.recipe.RecipeDetails
import com.chefai.cooking.domain.model.recipe.RecipeDifficulty
import com.chefai.cooking.domain.model.recipe.RecipeIngredient
import com.chefai.cooking.domain.repository.ai.AiChefRepository
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.UUID
import javax.inject.Inject

class AiChefRepositoryImpl @Inject constructor(
    private val api: ChefAiApi,
    private val identity: BackendIdentity,
    private val usageRepository: UsageRepositoryImpl,
    private val recipeDao: RecipeDao,
    private val imageReader: ScanImageReader,
) : AiChefRepository {

    override suspend fun generateRecipe(request: RecipeGenerationRequest): Result<RecipeDetails> = apiCall {
        val diets = request.diets - DietaryPreference.NO_RESTRICTIONS
        val response = api.generateRecipe(
            identity.authorization(),
            GenerateRequestDto(
                ingredients = request.ingredients,
                diets = diets.map { it.id },
                cuisine = request.cuisine,
                maxMinutes = request.maxMinutes,
                difficulty = request.difficulty?.id,
                servings = request.servings,
                instructions = request.instructions?.takeIf { it.isNotBlank() },
            ),
        )
        usageRepository.update(response.usage)
        response.recipe.toDomain(diets).also {
            recipeDao.upsert(RecipeEntity(it.recipe.id, it.toStored().toJson()))
        }
    }

    override suspend fun recognizeIngredients(imageUri: String): Result<List<RecognizedIngredient>> = apiCall {
        val image = imageReader.readJpeg(imageUri).toRequestBody("image/jpeg".toMediaType())
        val response = api.recognizeIngredients(identity.authorization(), image)
        usageRepository.update(response.usage)
        response.ingredients
            .filter { it.name.isNotBlank() }
            .map { RecognizedIngredient(it.name.trim(), it.confident) }
            .distinctBy { it.name.lowercase() }
    }

    override suspend fun askAssistant(
        messages: List<ChatMessage>,
        context: AssistantContext?,
    ): Result<AssistantReply> = apiCall {
        val response = api.askAssistant(
            identity.authorization(),
            ChatRequestDto(
                // The backend accepts a bounded history; the oldest messages matter least.
                messages = messages.takeLast(MAX_HISTORY).map {
                    ChatMessageDto(if (it.isFromUser) "user" else "assistant", it.text.take(MAX_MESSAGE_LENGTH))
                },
                recipe = context?.toDto(),
            ),
        )
        usageRepository.update(response.usage)
        AssistantReply(response.reply.trim().ifEmpty { throw invalidResponse() }, response.suggestions)
    }

    private fun AssistantContext.toDto() = ChatRecipeDto(
        title = recipe.recipe.name,
        ingredients = recipe.ingredients.map { listOfNotNull(it.quantity, it.name).joinToString(" ") },
        steps = recipe.steps.map { it.take(MAX_MESSAGE_LENGTH) },
        currentStep = currentStep,
    )

    /** Generated content is untrusted: essentials are checked and implausible metadata is dropped (F09 §6.1). */
    private fun GeneratedRecipeDto.toDomain(diets: Set<DietaryPreference>): RecipeDetails {
        val validIngredients = ingredients.filter { it.name.isNotBlank() }
        val validSteps = steps.map { it.trim() }.filter { it.isNotEmpty() }
        if (title.isBlank() || validIngredients.isEmpty() || validSteps.isEmpty()) throw invalidResponse()
        return RecipeDetails(
            recipe = Recipe(
                id = "ai-${UUID.randomUUID()}",
                name = title.trim(),
                preparationTimeMinutes = minutes?.takeIf { it > 0 },
                difficulty = RecipeDifficulty.entries.firstOrNull { it.id == difficulty },
                suitableDiets = diets,
            ),
            description = description?.takeIf { it.isNotBlank() },
            servings = servings?.takeIf { it > 0 },
            ingredients = validIngredients.map { RecipeIngredient(it.name, it.quantity?.takeIf(String::isNotBlank)) },
            steps = validSteps,
            isAiGenerated = true,
        )
    }

    private fun invalidResponse() = AppException(AppErrorKind.SERVICE_UNAVAILABLE)

    private companion object {
        const val MAX_HISTORY = 11
        const val MAX_MESSAGE_LENGTH = 2000
    }
}
