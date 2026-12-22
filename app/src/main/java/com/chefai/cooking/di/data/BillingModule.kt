package com.chefai.cooking.di.data

import com.chefai.cooking.BuildConfig
import com.chefai.cooking.data.source.billing.BillingStore
import com.chefai.cooking.data.source.billing.PlayBillingStore
import com.chefai.cooking.data.source.billing.TestBillingStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Provider

@Module
@InstallIn(SingletonComponent::class)
object BillingModule {

    @Provides
    fun provideBillingStore(play: Provider<PlayBillingStore>, test: Provider<TestBillingStore>): BillingStore =
        if (BuildConfig.USE_TEST_STORE) test.get() else play.get()
}
