package com.chefai.cooking.presentation.main

import com.chefai.cooking.presentation.base.IBaseEvent

sealed class MainEvent : IBaseEvent {
    /** Re-reads the onboarding state after a startup failure. */
    data object Retry : MainEvent()
}
