package com.chefai.cooking.di.data

import android.content.Context
import androidx.room.Room
import com.chefai.cooking.data.source.local.db.ChefAiDatabase
import com.chefai.cooking.data.source.local.db.FavoriteDao
import com.chefai.cooking.data.source.local.db.RecipeDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ChefAiDatabase =
        Room.databaseBuilder(context, ChefAiDatabase::class.java, "chefai.db").build()

    @Provides
    fun provideRecipeDao(database: ChefAiDatabase): RecipeDao = database.recipeDao()

    @Provides
    fun provideFavoriteDao(database: ChefAiDatabase): FavoriteDao = database.favoriteDao()
}
