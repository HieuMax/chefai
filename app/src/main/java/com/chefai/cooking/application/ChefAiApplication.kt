package com.chefai.cooking.application

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import com.chefai.cooking.data.source.platform.CurrentActivityHolder
import dagger.Lazy
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class ChefAiApplication : Application(), SingletonImageLoader.Factory, Configuration.Provider {

    /** Lazy: the loader (and its caches) is built on the first image request, not at app start. */
    @Inject
    lateinit var imageLoader: Lazy<ImageLoader>

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var activityHolder: CurrentActivityHolder

    @Inject
    lateinit var sessionStarter: SessionStarter

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        registerActivityLifecycleCallbacks(activityHolder)
        sessionStarter.start()
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader = imageLoader.get()
}
