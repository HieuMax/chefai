package com.chefai.cooking.domain.model.onboarding

/**
 * Preference options. Each [id] is the stable identifier that is persisted; it must never change
 * once released, and is independent of the display text.
 */
enum class DietaryPreference(val id: String) {
    NO_RESTRICTIONS("no_restrictions"),
    VEGETARIAN("vegetarian"),
    VEGAN("vegan"),
    GLUTEN_FREE("gluten_free"),
    DAIRY_FREE("dairy_free"),
}

enum class CookingGoal(val id: String) {
    HEALTHY_EATING("healthy_eating"),
    HIGH_PROTEIN("high_protein"),
    BUDGET_FRIENDLY("budget_friendly"),
    QUICK_AND_EASY("quick_and_easy"),
    MEAL_VARIETY("meal_variety"),
}

enum class CookingExperience(val id: String) {
    BEGINNER("beginner"),
    INTERMEDIATE("intermediate"),
    ADVANCED("advanced"),
}

/** All fields are optional: empty sets and a null experience are valid (the user skipped). */
data class OnboardingPreferences(
    val dietaryPreferences: Set<DietaryPreference> = emptySet(),
    val cookingGoals: Set<CookingGoal> = emptySet(),
    val cookingExperience: CookingExperience? = null,
)

data class OnboardingState(
    val isCompleted: Boolean = false,
    val preferences: OnboardingPreferences = OnboardingPreferences(),
)
