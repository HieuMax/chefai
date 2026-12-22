package com.chefai.cooking.di.image

import android.content.Context
import android.content.pm.ApplicationInfo
import coil3.ImageLoader
import coil3.disk.DiskCache
import coil3.disk.directory
import coil3.memory.MemoryCache
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade
import coil3.util.DebugLogger
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import javax.inject.Singleton

/**
 * App-wide Coil image loader. ChefAiApplication hands it to Coil as the singleton, so every
 * AsyncImage uses this configuration instead of Coil's defaults.
 */
@Module
@InstallIn(SingletonComponent::class)
object ImageLoaderModule {

    @Provides
    @Singleton
    fun provideImageLoader(
        @ApplicationContext context: Context,
        okHttpClient: OkHttpClient,
    ): ImageLoader = ImageLoader.Builder(context)
        .components {
            // Load over the shared client instead of a separate one created by Coil.
            add(OkHttpNetworkFetcherFactory(callFactory = { okHttpClient }))
        }
        .memoryCache {
            MemoryCache.Builder()
                .maxSizePercent(context, MEMORY_CACHE_PERCENT)
                .build()
        }
        .diskCache {
            // Recipe photos survive restarts and stay visible offline once loaded.
            DiskCache.Builder()
                .directory(context.cacheDir.resolve(DISK_CACHE_DIRECTORY))
                .maxSizeBytes(DISK_CACHE_MAX_BYTES)
                .build()
        }
        // Fade from the chef-hat placeholder to the photo (UI_SPEC §11: subtle, purposeful motion).
        .crossfade(true)
        // Failed loads in Logcat for debuggable builds only.
        .logger(if (context.isDebuggable()) DebugLogger() else null)
        .build()

    private fun Context.isDebuggable(): Boolean =
        applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0

    private const val MEMORY_CACHE_PERCENT = 0.20
    private const val DISK_CACHE_DIRECTORY = "image_cache"
    private const val DISK_CACHE_MAX_BYTES = 100L * 1024 * 1024
}
