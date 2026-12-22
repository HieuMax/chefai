package com.chefai.cooking.data.source.local.db

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Upsert

/** A complete recipe kept for offline use. [payload] is a StoredRecipe as JSON; it is never queried by field. */
@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey val id: String,
    val payload: String,
)

@Dao
interface RecipeDao {
    @Query("SELECT payload FROM recipes WHERE id = :id")
    suspend fun getPayload(id: String): String?

    @Upsert
    suspend fun upsert(recipe: RecipeEntity)
}
