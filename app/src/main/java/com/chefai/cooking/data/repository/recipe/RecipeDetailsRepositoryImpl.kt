package com.chefai.cooking.data.repository.recipe

import com.chefai.cooking.data.source.local.db.RecipeDao
import com.chefai.cooking.data.source.local.db.RecipeEntity
import com.chefai.cooking.data.source.local.recipe.StoredRecipe
import com.chefai.cooking.data.source.local.recipe.toStored
import com.chefai.cooking.data.source.remote.apiCall
import com.chefai.cooking.data.source.remote.mealdb.MealDbApi
import com.chefai.cooking.domain.model.common.AppErrorKind
import com.chefai.cooking.domain.model.common.AppException
import com.chefai.cooking.domain.model.recipe.RecipeDetails
import com.chefai.cooking.domain.repository.recipe.RecipeDetailsRepository
import com.chefai.cooking.domain.repository.recipe.RecipeRepository
import javax.inject.Inject

/** Device first, then TheMealDB. Published recipes do not change, so a stored copy is not refreshed. */
class RecipeDetailsRepositoryImpl @Inject constructor(
    private val recipeDao: RecipeDao,
    private val mealDbApi: MealDbApi,
    private val recipeRepository: RecipeRepository,
) : RecipeDetailsRepository {

    override suspend fun getRecipeDetails(recipeId: String): Result<RecipeDetails> = apiCall {
        recipeDao.getPayload(recipeId)?.let(StoredRecipe::fromJson)?.toDomain() ?: fetch(recipeId)
    }

    private suspend fun fetch(recipeId: String): RecipeDetails {
        val recipe = recipeRepository.getAllRecipes().getOrThrow().firstOrNull { it.id == recipeId }
        val details = recipe?.let { mealDbApi.getMeal(recipeId).meals?.firstOrNull()?.toRecipeDetails(it) }
            ?: throw AppException(AppErrorKind.SERVICE_UNAVAILABLE)
        recipeDao.upsert(RecipeEntity(recipeId, details.toStored().toJson()))
        return details
    }
}
