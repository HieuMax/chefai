package com.chefai.cooking.domain.model.onboarding

/**
 * Selection rules for onboarding preferences (ONBOARDING_SPEC §4.3–4.5).
 */
object PreferenceSelectionRules {

    /**
     * Toggles [option] in [current].
     *
     * "No restrictions" is mutually exclusive with every other dietary option:
     * selecting it clears the others, and selecting any other option clears it.
     */
    fun toggleDietary(
        current: Set<DietaryPreference>,
        option: DietaryPreference,
    ): Set<DietaryPreference> = when {
        option in current -> current - option
        option == DietaryPreference.NO_RESTRICTIONS -> setOf(DietaryPreference.NO_RESTRICTIONS)
        else -> current - DietaryPreference.NO_RESTRICTIONS + option
    }

    fun toggleGoal(current: Set<CookingGoal>, option: CookingGoal): Set<CookingGoal> =
        if (option in current) current - option else current + option

    /** Single-select; choosing the current value again clears it, since the step is optional. */
    fun selectExperience(current: CookingExperience?, option: CookingExperience): CookingExperience? =
        if (current == option) null else option
}
