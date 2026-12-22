package com.chefai.cooking.domain.model.discover

import com.chefai.cooking.domain.model.recipe.RecipeTag
import com.chefai.cooking.testutil.discoverRecipe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeCollectionRulesTest {

    @Test
    fun quickAndEasy_includesThirtyMinutesAndUnder() {
        assertTrue(RecipeCollectionRules.matches(RecipeCollection.QUICK_AND_EASY, discoverRecipe("a", minutes = 30)))
        assertTrue(RecipeCollectionRules.matches(RecipeCollection.QUICK_AND_EASY, discoverRecipe("b", minutes = 5)))
        assertFalse(RecipeCollectionRules.matches(RecipeCollection.QUICK_AND_EASY, discoverRecipe("c", minutes = 31)))
    }

    @Test
    fun quickAndEasy_excludesUnknownTime() {
        assertFalse(RecipeCollectionRules.matches(RecipeCollection.QUICK_AND_EASY, discoverRecipe("a", minutes = null)))
    }

    @Test
    fun healthyAndHighProtein_followTags() {
        val healthy = discoverRecipe("h", tags = setOf(RecipeTag.HEALTHY))
        val protein = discoverRecipe("p", tags = setOf(RecipeTag.HIGH_PROTEIN))
        assertTrue(RecipeCollectionRules.matches(RecipeCollection.HEALTHY, healthy))
        assertFalse(RecipeCollectionRules.matches(RecipeCollection.HEALTHY, protein))
        assertTrue(RecipeCollectionRules.matches(RecipeCollection.HIGH_PROTEIN, protein))
        assertFalse(RecipeCollectionRules.matches(RecipeCollection.HIGH_PROTEIN, healthy))
    }

    @Test
    fun filter_keepsCatalogOrder() {
        val recipes = listOf(discoverRecipe("1", 10), discoverRecipe("2", 60), discoverRecipe("3", 20))
        assertEquals(listOf("1", "3"), RecipeCollectionRules.filter(RecipeCollection.QUICK_AND_EASY, recipes).map { it.id })
    }

    @Test
    fun fromId_resolvesKnownIdsOnly() {
        RecipeCollection.entries.forEach { assertEquals(it, RecipeCollection.fromId(it.id)) }
        assertNull(RecipeCollection.fromId("unknown"))
    }
}
