package com.chefai.cooking.domain.model.onboarding

import com.chefai.cooking.domain.model.onboarding.DietaryPreference.DAIRY_FREE
import com.chefai.cooking.domain.model.onboarding.DietaryPreference.NO_RESTRICTIONS
import com.chefai.cooking.domain.model.onboarding.DietaryPreference.VEGAN
import com.chefai.cooking.domain.model.onboarding.DietaryPreference.VEGETARIAN
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PreferenceSelectionRulesTest {

    @Test
    fun toggleDietary_addsAndRemovesOption() {
        val added = PreferenceSelectionRules.toggleDietary(emptySet(), VEGAN)
        assertEquals(setOf(VEGAN), added)
        assertEquals(emptySet<DietaryPreference>(), PreferenceSelectionRules.toggleDietary(added, VEGAN))
    }

    @Test
    fun toggleDietary_allowsMultipleRestrictions() {
        val result = PreferenceSelectionRules.toggleDietary(setOf(VEGAN), DAIRY_FREE)
        assertEquals(setOf(VEGAN, DAIRY_FREE), result)
    }

    @Test
    fun toggleDietary_noRestrictionsClearsOtherOptions() {
        val result = PreferenceSelectionRules.toggleDietary(setOf(VEGAN, DAIRY_FREE), NO_RESTRICTIONS)
        assertEquals(setOf(NO_RESTRICTIONS), result)
    }

    @Test
    fun toggleDietary_otherOptionClearsNoRestrictions() {
        val result = PreferenceSelectionRules.toggleDietary(setOf(NO_RESTRICTIONS), VEGETARIAN)
        assertEquals(setOf(VEGETARIAN), result)
    }

    @Test
    fun toggleDietary_deselectingNoRestrictionsLeavesEmpty() {
        val result = PreferenceSelectionRules.toggleDietary(setOf(NO_RESTRICTIONS), NO_RESTRICTIONS)
        assertEquals(emptySet<DietaryPreference>(), result)
    }

    @Test
    fun toggleGoal_isIndependentMultiSelect() {
        val goals = PreferenceSelectionRules.toggleGoal(setOf(CookingGoal.HIGH_PROTEIN), CookingGoal.MEAL_VARIETY)
        assertEquals(setOf(CookingGoal.HIGH_PROTEIN, CookingGoal.MEAL_VARIETY), goals)
        assertEquals(setOf(CookingGoal.MEAL_VARIETY), PreferenceSelectionRules.toggleGoal(goals, CookingGoal.HIGH_PROTEIN))
    }

    @Test
    fun selectExperience_isSingleSelectAndReselectClears() {
        val selected = PreferenceSelectionRules.selectExperience(CookingExperience.BEGINNER, CookingExperience.ADVANCED)
        assertEquals(CookingExperience.ADVANCED, selected)
        assertNull(PreferenceSelectionRules.selectExperience(selected, CookingExperience.ADVANCED))
    }
}
