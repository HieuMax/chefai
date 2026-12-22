package com.chefai.cooking.presentation.onboarding

import com.chefai.cooking.domain.model.onboarding.CookingExperience
import com.chefai.cooking.domain.model.onboarding.CookingGoal
import com.chefai.cooking.domain.model.onboarding.DietaryPreference
import com.chefai.cooking.presentation.base.IBaseEvent

sealed class OnboardingEvent : IBaseEvent {

    /** Next page; on the last preference page [onStepsFinished] is invoked instead (go to Completion). */
    data class Continue(val onStepsFinished: () -> Unit) : OnboardingEvent()

    /** Same as [Continue] but explicitly without a selection; never completes onboarding. */
    data class Skip(val onStepsFinished: () -> Unit) : OnboardingEvent()

    /** Previous page; on the first page [onLeaveSteps] is invoked instead (back to Welcome). */
    data class Back(val onLeaveSteps: () -> Unit) : OnboardingEvent()

    /** The user finished a swipe and the pager settled on [pageIndex]. */
    data class PageSwiped(val pageIndex: Int) : OnboardingEvent()

    data class ToggleDietaryPreference(val option: DietaryPreference) : OnboardingEvent()
    data class ToggleCookingGoal(val option: CookingGoal) : OnboardingEvent()
    data class SelectCookingExperience(val option: CookingExperience) : OnboardingEvent()

    /** Persists preferences and completion; [onCompleted] runs only after a successful write. */
    data class StartCooking(val onCompleted: () -> Unit) : OnboardingEvent()
}
