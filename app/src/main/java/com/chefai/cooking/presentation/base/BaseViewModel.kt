package com.chefai.cooking.presentation.base

import androidx.lifecycle.ViewModel

abstract class BaseViewModel : ViewModel() {
    abstract fun onEvent(baseEvent: IBaseEvent)
}
