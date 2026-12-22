package com.chefai.cooking.domain.model.recipe

import com.chefai.cooking.domain.model.onboarding.DietaryPreference.DAIRY_FREE
import com.chefai.cooking.domain.model.onboarding.DietaryPreference.GLUTEN_FREE
import com.chefai.cooking.domain.model.onboarding.DietaryPreference.NO_RESTRICTIONS
import com.chefai.cooking.domain.model.onboarding.DietaryPreference.VEGAN
import com.chefai.cooking.domain.model.onboarding.DietaryPreference.VEGETARIAN
import com.chefai.cooking.testutil.recipe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeDietRulesTest {

    private val untagged = recipe("1")
    private val vegetarianGlutenFree = recipe("2", VEGETARIAN, GLUTEN_FREE)
    private val vegan = recipe("3", VEGAN, VEGETARIAN, DAIRY_FREE)

    @Test
    fun noSelection_keepsEverything() {
        assertEquals(listOf(untagged, vegetarianGlutenFree, vegan), RecipeDietRules.filter(listOf(untagged, vegetarianGlutenFree, vegan), emptySet()))
    }

    @Test
    fun noRestrictions_keepsEverything() {
        assertTrue(RecipeDietRules.matches(untagged, setOf(NO_RESTRICTIONS)))
    }

    @Test
    fun singleDiet_keepsOnlyRecipesThatSatisfyIt() {
        assertEquals(listOf(vegetarianGlutenFree, vegan), RecipeDietRules.filter(listOf(untagged, vegetarianGlutenFree, vegan), setOf(VEGETARIAN)))
    }

    @Test
    fun multipleDiets_requireAllOfThem() {
        assertTrue(RecipeDietRules.matches(vegetarianGlutenFree, setOf(VEGETARIAN, GLUTEN_FREE)))
        assertFalse(RecipeDietRules.matches(vegan, setOf(VEGETARIAN, GLUTEN_FREE)))
    }

    @Test
    fun untaggedRecipe_failsAnyRestriction() {
        assertFalse(RecipeDietRules.matches(untagged, setOf(DAIRY_FREE)))
    }

    @Test
    fun filter_keepsOrder() {
        assertEquals(listOf(vegan, vegetarianGlutenFree), RecipeDietRules.filter(listOf(vegan, untagged, vegetarianGlutenFree), setOf(VEGETARIAN)))
    }
}
