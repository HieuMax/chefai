package com.chefai.cooking.data.source.remote.mealdb

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import retrofit2.http.GET
import retrofit2.http.Query

/** TheMealDB public API: source of ingredients and instructions for catalog recipes. */
interface MealDbApi {
    @GET("lookup.php")
    suspend fun getMeal(@Query("i") id: String): MealsDto
}

/** Meals stay raw JSON because ingredients come as twenty numbered fields (strIngredient1…20). */
@Serializable
data class MealsDto(val meals: List<JsonObject>? = null)
