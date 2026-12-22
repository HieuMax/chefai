package com.chefai.cooking.presentation.onboarding.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.chefai.cooking.R
import com.chefai.cooking.domain.model.onboarding.CookingExperience
import com.chefai.cooking.domain.model.onboarding.CookingGoal
import com.chefai.cooking.domain.model.onboarding.DietaryPreference

/** Display resources for domain options; kept in presentation so the domain stays UI-free. */
data class OptionResources(
    @param:StringRes val label: Int,
    @param:DrawableRes val icon: Int,
    @param:StringRes val description: Int? = null,
)

val DietaryPreference.resources: OptionResources
    get() = when (this) {
        DietaryPreference.NO_RESTRICTIONS -> OptionResources(R.string.dietary_no_restrictions, R.drawable.ic_no_restrictions)
        DietaryPreference.VEGETARIAN -> OptionResources(R.string.dietary_vegetarian, R.drawable.ic_vegetarian)
        DietaryPreference.VEGAN -> OptionResources(R.string.dietary_vegan, R.drawable.ic_vegan)
        DietaryPreference.GLUTEN_FREE -> OptionResources(R.string.dietary_gluten_free, R.drawable.ic_gluten_free)
        DietaryPreference.DAIRY_FREE -> OptionResources(R.string.dietary_dairy_free, R.drawable.ic_dairy_free)
    }

val CookingGoal.resources: OptionResources
    get() = when (this) {
        CookingGoal.HEALTHY_EATING -> OptionResources(R.string.goal_healthy_eating, R.drawable.ic_healthy_eating)
        CookingGoal.HIGH_PROTEIN -> OptionResources(R.string.goal_high_protein, R.drawable.ic_high_protein)
        CookingGoal.BUDGET_FRIENDLY -> OptionResources(R.string.goal_budget_friendly, R.drawable.ic_budget_friendly)
        CookingGoal.QUICK_AND_EASY -> OptionResources(R.string.goal_quick_and_easy, R.drawable.ic_quick_meals)
        CookingGoal.MEAL_VARIETY -> OptionResources(R.string.goal_meal_variety, R.drawable.ic_meal_variety)
    }

val CookingExperience.resources: OptionResources
    get() = when (this) {
        CookingExperience.BEGINNER ->
            OptionResources(R.string.experience_beginner, R.drawable.ic_beginner, R.string.experience_beginner_description)
        CookingExperience.INTERMEDIATE ->
            OptionResources(R.string.experience_intermediate, R.drawable.ic_intermediate, R.string.experience_intermediate_description)
        CookingExperience.ADVANCED ->
            OptionResources(R.string.experience_advanced, R.drawable.ic_advanced, R.string.experience_advanced_description)
    }
