package com.chefai.cooking.presentation.home

import com.chefai.cooking.presentation.base.IBaseEvent

sealed class HomeEvent : IBaseEvent {
    /** Reloads recipes after an error. Ignored while a load is already running. */
    data object Retry : HomeEvent()
}
