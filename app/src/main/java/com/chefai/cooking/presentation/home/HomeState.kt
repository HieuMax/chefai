package com.chefai.cooking.presentation.home

import com.chefai.cooking.domain.model.recipe.Recipe
import java.time.Duration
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

        /** Time left until [from] would return a different period (the next 05:00, 12:00 or 18:00). */
        fun timeUntilNextChange(time: LocalTime): Duration {
            val next = BOUNDARIES.firstOrNull { it.isAfter(time) }
            return if (next != null) {
                Duration.between(time, next)
            } else {
                // After 18:00: wrap past midnight to tomorrow's 05:00.
                val untilMidnight = Duration.between(time, LocalTime.MAX).plusNanos(1)
                untilMidnight + Duration.between(LocalTime.MIDNIGHT, BOUNDARIES.first())
            }
        }

        private val BOUNDARIES = listOf(LocalTime.of(5, 0), LocalTime.of(12, 0), LocalTime.of(18, 0))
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
