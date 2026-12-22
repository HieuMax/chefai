package com.chefai.cooking.presentation.discover

import com.chefai.cooking.presentation.base.IBaseEvent

sealed class DiscoverEvent : IBaseEvent {
    /** Reloads every section that failed. Ignored while a section is still loading. */
    data object Retry : DiscoverEvent()
}
