package com.chefai.cooking.presentation.home

import com.chefai.cooking.domain.model.recipe.Recipe
import java.time.LocalTime

/** Drives the generic time-of-day greeting (approved F02 decision: no user name until auth exists). */
enum class DayPeriod {
    MORNING,
    AFTERNOON,
    EVENING;

    companion object {
        fun from(time: LocalTime): DayPeriod = when (time.hour) {
            in 5..11 -> MORNING
            in 12..17 -> AFTERNOON
            else -> EVENING
        }
    }
}

/** Recipe area of Home. Header, search and the AI Generator CTA are shown in every state. */
sealed interface HomeContentState {
    data object Loading : HomeContentState

    /** At least one list is non-empty. An empty [recommended] means nothing matched the user's diets. */
    data class Success(
        val featured: List<Recipe>,
        val recommended: List<Recipe>,
    ) : HomeContentState

    data object Empty : HomeContentState
    data object Error : HomeContentState
}

data class HomeState(
    val dayPeriod: DayPeriod,
    val content: HomeContentState = HomeContentState.Loading,
)
