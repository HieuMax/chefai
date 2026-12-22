package com.chefai.cooking.presentation.home

import com.chefai.cooking.presentation.base.IBaseEvent

sealed class HomeEvent : IBaseEvent {
    /** Reloads recipes after an error. Ignored while a load is already running. */
    data object Retry : HomeEvent()

    /** Home is on screen: refresh the greeting now and at each day-period boundary while it stays visible. */
    data object ScreenStarted : HomeEvent()

    /** Home left the screen: stop greeting updates until it is started again. */
    data object ScreenStopped : HomeEvent()
}
