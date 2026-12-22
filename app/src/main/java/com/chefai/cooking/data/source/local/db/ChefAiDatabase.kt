package com.chefai.cooking.data.source.local.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [RecipeEntity::class, FavoriteEntity::class], version = 1, exportSchema = false)
abstract class ChefAiDatabase : RoomDatabase() {
    abstract fun recipeDao(): RecipeDao
    abstract fun favoriteDao(): FavoriteDao
}
