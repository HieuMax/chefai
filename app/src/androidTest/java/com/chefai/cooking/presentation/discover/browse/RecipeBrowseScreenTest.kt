package com.chefai.cooking.presentation.discover.browse

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chefai.cooking.domain.model.discover.RecipeBrowseSource
import com.chefai.cooking.domain.model.discover.RecipeCollection
import com.chefai.cooking.domain.model.recipe.Recipe
import com.chefai.cooking.domain.model.recipe.RecipeCategory
import com.chefai.cooking.presentation.base.IBaseEvent
import com.chefai.cooking.ui.theme.ChefAiTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test

class RecipeBrowseScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private val recipes = (1..9).map { Recipe("r$it", "Dish $it", preparationTimeMinutes = 5 * it) }
    private val dinner = RecipeBrowseSource.Category(RecipeCategory.DINNER)

    private val events = mutableListOf<IBaseEvent>()
    private val clicks = mutableListOf<String>()

    private fun setBrowse(state: RecipeBrowseState, width: Dp = 400.dp, height: Dp = 800.dp) = compose.setContent {
        ChefAiTheme {
            Box(Modifier.requiredSize(width, height)) {
                RecipeBrowseContent(
                    uiState = state,
                    onEvent = { events += it },
                    onBack = { clicks += "back" },
                    onRecipeClick = { clicks += "recipe:$it" },
                )
            }
        }
    }

    @Test
    fun category_showsItsNameAndRecipes_andNavigates() {
        setBrowse(RecipeBrowseState(dinner, RecipeBrowseContentState.Success(recipes)))
        compose.onNodeWithText("Dinner").assertIsDisplayed()
        compose.onNodeWithTag(BROWSE_GRID_TAG).performScrollToNode(hasText("Dish 9"))
        compose.onNodeWithText("Dish 9").performClick()
        compose.onNodeWithContentDescription("Back").performClick()
        assertEquals(listOf("recipe:r9", "back"), clicks)
    }

    @Test
    fun collection_showsTitleAndDescription() {
        val source = RecipeBrowseSource.Collection(RecipeCollection.HIGH_PROTEIN)
        setBrowse(RecipeBrowseState(source, RecipeBrowseContentState.Success(recipes)))
        compose.onNodeWithText("High Protein").assertIsDisplayed()
        compose.onNodeWithText("Protein-packed meals to keep you going.").assertIsDisplayed()
    }

    @Test
    fun loading_showsSkeleton() {
        setBrowse(RecipeBrowseState(dinner))
        compose.onNodeWithTag(BROWSE_LOADING_TAG).assertIsDisplayed()
    }

    @Test
    fun empty_showsFriendlyMessage() {
        setBrowse(RecipeBrowseState(dinner, RecipeBrowseContentState.Empty))
        compose.onNodeWithText("No recipes here yet").assertIsDisplayed()
    }

    @Test
    fun error_retrySendsEvent() {
        setBrowse(RecipeBrowseState(dinner, RecipeBrowseContentState.Error))
        compose.onNodeWithText("We couldn't load recipes").assertIsDisplayed()
        compose.onNodeWithText("Try again").performClick()
        assertEquals(listOf<IBaseEvent>(RecipeBrowseEvent.Retry), events)
    }

    @Test
    fun medium_usesTwoColumns() {
        setBrowse(RecipeBrowseState(dinner, RecipeBrowseContentState.Success(recipes)), width = 700.dp, height = 2400.dp)
        assertRowSize(2)
    }

    @Test
    fun expanded_usesFourColumns() {
        setBrowse(RecipeBrowseState(dinner, RecipeBrowseContentState.Success(recipes)), width = 1400.dp, height = 2400.dp)
        assertRowSize(4)
    }

    private fun assertRowSize(perRow: Int) {
        val tops = (1..perRow + 1).map { compose.onNodeWithText("Dish $it").getUnclippedBoundsInRoot().top }
        tops.take(perRow).forEach { assertEquals(tops.first(), it) }
        assertNotEquals(tops.first(), tops[perRow])
    }
}
