package com.chefai.cooking.data.repository.onboarding

import com.chefai.cooking.data.source.local.onboarding.StoredOnboarding
import com.chefai.cooking.domain.model.onboarding.CookingExperience
import com.chefai.cooking.domain.model.onboarding.CookingGoal
import com.chefai.cooking.domain.model.onboarding.DietaryPreference
import com.chefai.cooking.domain.model.onboarding.OnboardingPreferences
import com.chefai.cooking.domain.model.onboarding.OnboardingState

private val dietaryById = DietaryPreference.entries.associateBy { it.id }
private val goalById = CookingGoal.entries.associateBy { it.id }
private val experienceById = CookingExperience.entries.associateBy { it.id }

/** Unknown identifiers (e.g. an option removed in a later version) are dropped instead of failing. */
fun StoredOnboarding.toDomain(): OnboardingState = OnboardingState(
    isCompleted = completed,
    preferences = OnboardingPreferences(
        dietaryPreferences = dietaryPreferenceIds.mapNotNullTo(mutableSetOf()) { dietaryById[it] },
        cookingGoals = cookingGoalIds.mapNotNullTo(mutableSetOf()) { goalById[it] },
        cookingExperience = cookingExperienceId?.let { experienceById[it] },
    ),
)

fun OnboardingPreferences.toStored(completed: Boolean): StoredOnboarding = StoredOnboarding(
    completed = completed,
    dietaryPreferenceIds = dietaryPreferences.mapTo(mutableSetOf()) { it.id },
    cookingGoalIds = cookingGoals.mapTo(mutableSetOf()) { it.id },
    cookingExperienceId = cookingExperience?.id,
)
