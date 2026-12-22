package com.chefai.cooking.presentation.main

/** Startup routing: the first destination is chosen only after the stored onboarding state is read. */
sealed interface MainState {
    data object Loading : MainState
    data object Onboarding : MainState
    data object Home : MainState
    data object Error : MainState
}
