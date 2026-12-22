package com.chefai.cooking.di.app

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.Clock

@Module
@InstallIn(SingletonComponent::class)
object ClockModule {

    /** Device time zone; injected so time-dependent UI (the Home greeting) is testable. */
    @Provides
    fun provideClock(): Clock = Clock.systemDefaultZone()
}
