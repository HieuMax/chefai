package com.chefai.cooking.presentation.onboarding

import com.chefai.cooking.domain.model.onboarding.OnboardingPreferences

/** Pages of the onboarding pager. Welcome and Completion are separate destinations. */
enum class OnboardingPage(
    /** 1-based preference step for the progress bar, or null when the page is not a preference step. */
    val preferenceStep: Int?,
) {
    FEATURE_INTRO(preferenceStep = null),
    DIETARY(preferenceStep = 1),
    GOALS(preferenceStep = 2),
    EXPERIENCE(preferenceStep = 3);

    companion object {
        val PREFERENCE_STEP_COUNT = entries.count { it.preferenceStep != null }
    }
}

data class OnboardingState(
    val currentPage: OnboardingPage = OnboardingPage.FEATURE_INTRO,
    val preferences: OnboardingPreferences = OnboardingPreferences(),
    val isCompleting: Boolean = false,
    val completionFailed: Boolean = false,
)
