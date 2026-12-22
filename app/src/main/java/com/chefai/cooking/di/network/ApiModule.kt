package com.chefai.cooking.di.network

import com.chefai.cooking.BuildConfig
import com.chefai.cooking.data.source.remote.backend.ChefAiApi
import com.chefai.cooking.data.source.remote.mealdb.MealDbApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ApiModule {

    private val json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun provideMealDbApi(okHttpClient: OkHttpClient): MealDbApi =
        retrofit("https://www.themealdb.com/api/json/v1/1/", okHttpClient).create()

    /** AI answers take longer than ordinary requests; the backend itself gives up after 50 s. */
    @Provides
    @Singleton
    fun provideChefAiApi(okHttpClient: OkHttpClient): ChefAiApi = retrofit(
        BuildConfig.BACKEND_URL,
        okHttpClient.newBuilder().readTimeout(AI_READ_TIMEOUT_SECONDS, TimeUnit.SECONDS).build(),
    ).create()

    private fun retrofit(baseUrl: String, client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    private const val AI_READ_TIMEOUT_SECONDS = 60L
}
