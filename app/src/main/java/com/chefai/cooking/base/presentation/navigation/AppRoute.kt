package com.chefai.cooking.base.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoute

/** Nested graph holding the onboarding destinations; scopes the shared OnboardingViewModel. */
@Serializable
data object OnboardingGraph : AppRoute

/** F01-01 Welcome. */
@Serializable
data object Welcome : AppRoute

/** F01-02..05 Feature Introduction and preference steps (one pager). */
@Serializable
data object OnboardingSteps : AppRoute

/** F01-06 Completion. */
@Serializable
data object OnboardingCompletion : AppRoute

/** Home (placeholder until F02). */
@Serializable
data object Home : AppRoute
