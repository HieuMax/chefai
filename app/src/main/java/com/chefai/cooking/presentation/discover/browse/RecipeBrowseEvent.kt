package com.chefai.cooking.presentation.discover.browse

import com.chefai.cooking.presentation.base.IBaseEvent

sealed class RecipeBrowseEvent : IBaseEvent {
    /** Reloads recipes after an error. Ignored while a load is already running. */
    data object Retry : RecipeBrowseEvent()
}
