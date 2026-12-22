package com.chefai.cooking.presentation.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chefai.cooking.domain.model.recipe.Recipe
import com.chefai.cooking.domain.model.recipe.RecipeDifficulty
import com.chefai.cooking.presentation.base.IBaseEvent
import com.chefai.cooking.presentation.home.components.HOME_LOADING_TAG
import com.chefai.cooking.ui.theme.ChefAiTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {

    @get:Rule
    val compose = createComposeRule()

    // No image URLs: tests must not depend on the network.
    private val featured = listOf(
        Recipe("f1", "Featured One", preparationTimeMinutes = 30, difficulty = RecipeDifficulty.EASY),
        Recipe("f2", "Featured Two"),
    )
    private val recommended = (1..8).map { Recipe("r$it", "Recommended $it", preparationTimeMinutes = 10 * it) }

    private val events = mutableListOf<IBaseEvent>()
    private val clicks = mutableListOf<String>()

    private fun setHome(
        content: HomeContentState,
        width: Dp? = null,
        height: Dp = 900.dp,
        fontScale: Float? = null,
    ) = compose.setContent {
        ChefAiTheme {
            WithFontScale(fontScale) {
                val home: @Composable () -> Unit = {
                    HomeContent(
                        uiState = HomeState(dayPeriod = DayPeriod.MORNING, content = content),
                        onEvent = { events += it },
                        onSearchClick = { clicks += "search" },
                        onGenerateClick = { clicks += "generate" },
                        onRecipeClick = { clicks += "recipe:$it" },
                        onProfileClick = { clicks += "profile" },
                    )
                }
                if (width == null) home() else Box(Modifier.requiredSize(width, height)) { home() }
            }
        }
    }

    @Composable
    private fun WithFontScale(fontScale: Float?, content: @Composable () -> Unit) {
        if (fontScale == null) return content()
        val density = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale), content = content)
    }

    private fun scrollTo(text: String) {
        compose.onNodeWithTag(HOME_GRID_TAG).performScrollToNode(hasText(text))
    }

    @Test
    fun success_rendersHeaderSearchCtaAndBothSections() {
        setHome(HomeContentState.Success(featured, recommended))

        compose.onNodeWithText("Good morning!").assertIsDisplayed()
        compose.onNodeWithText("Search recipes, ingredients…").assertIsDisplayed()
        compose.onNodeWithText("Create with AI").assertIsDisplayed()
        scrollTo("Featured Recipes")
        compose.onNodeWithText("Featured One").assertIsDisplayed()
        compose.onNodeWithText("30 min · Easy", substring = true).assertIsDisplayed()
        scrollTo("Recommended 8")
        compose.onNodeWithText("Recommended 8").assertIsDisplayed()
    }

    @Test
    fun entryPoints_invokeTheirNavigationCallbacks() {
        setHome(HomeContentState.Success(featured, recommended))

        compose.onNodeWithText("Search recipes, ingredients…").performClick()
        compose.onNodeWithText("Generate Recipe").performClick()
        compose.onNodeWithContentDescription("Profile").performClick()
        scrollTo("Featured One")
        compose.onNodeWithText("Featured One").performClick()
        scrollTo("Recommended 3")
        compose.onNodeWithText("Recommended 3").performClick()

        assertEquals(listOf("search", "generate", "profile", "recipe:f1", "recipe:r3"), clicks)
    }

    @Test
    fun missingMetadata_stillRendersCard() {
        setHome(HomeContentState.Success(listOf(Recipe("x", "Plain Recipe")), emptyList()))
        scrollTo("Plain Recipe")
        compose.onNodeWithText("Plain Recipe").assertIsDisplayed()
    }

    @Test
    fun noMatchingRecommendations_explainsInsteadOfEmptyCards() {
        setHome(HomeContentState.Success(featured, emptyList()))
        scrollTo("No recommendations match your dietary preferences yet.")
        compose.onNodeWithText("No recommendations match your dietary preferences yet.").assertIsDisplayed()
    }

    @Test
    fun loading_showsSkeleton_andKeepsHeaderAndCta() {
        setHome(HomeContentState.Loading)
        compose.onNodeWithText("Good morning!").assertIsDisplayed()
        compose.onNodeWithText("Generate Recipe").assertIsDisplayed()
        compose.onNodeWithTag(HOME_GRID_TAG).performScrollToNode(hasTestTag(HOME_LOADING_TAG))
        compose.onNodeWithTag(HOME_LOADING_TAG).assertIsDisplayed()
    }

    @Test
    fun empty_showsFriendlyMessage_withoutRecipeSections() {
        setHome(HomeContentState.Empty)
        scrollTo("No recipes yet")
        compose.onNodeWithText("No recipes yet").assertIsDisplayed()
        compose.onNodeWithText("Featured Recipes").assertDoesNotExist()
        compose.onNodeWithText("Recommended for You").assertDoesNotExist()
    }

    @Test
    fun error_showsMessage_andRetrySendsEvent() {
        setHome(HomeContentState.Error)
        scrollTo("Try again")
        compose.onNodeWithText("We couldn't load recipes").assertIsDisplayed()
        compose.onNodeWithText("Try again").performClick()
        assertEquals(listOf<IBaseEvent>(HomeEvent.Retry), events)
    }

    @Test
    fun compactWidth_usesTwoRecipeColumns() {
        setHome(HomeContentState.Success(featured, recommended), width = 360.dp, height = 2400.dp)
        assertRowSizes(perRow = 2)
    }

    @Test
    fun mediumWidth_usesTwoRecipeColumns() {
        setHome(HomeContentState.Success(featured, recommended), width = 700.dp, height = 2400.dp)
        assertRowSizes(perRow = 2)
    }

    @Test
    fun expandedWidth_usesFourRecipeColumns_withinConstrainedWidth() {
        setHome(HomeContentState.Success(featured, recommended), width = 1400.dp, height = 2400.dp)
        assertRowSizes(perRow = 4)
        // Content is capped at 1040dp and centred: the first card does not touch the left edge.
        val gridLeft = compose.onNodeWithTag(HOME_GRID_TAG).getUnclippedBoundsInRoot().left
        val inset = compose.onNodeWithText("Recommended 1").getUnclippedBoundsInRoot().left - gridLeft
        assertTrue("expected centred content, first card inset $inset", inset > 150.dp)
    }

    @Test
    fun landscapePhoneSize_rendersAndScrolls() {
        setHome(HomeContentState.Success(featured, recommended), width = 780.dp, height = 360.dp)
        compose.onNodeWithText("Generate Recipe").assertExists()
        scrollTo("Recommended 8")
        compose.onNodeWithText("Recommended 8").assertExists()
    }

    @Test
    fun largeFontScale_keepsEverythingReachable() {
        setHome(HomeContentState.Success(featured, recommended), fontScale = 2f)
        compose.onNodeWithText("Good morning!").assertIsDisplayed()
        scrollTo("Generate Recipe")
        compose.onNodeWithText("Generate Recipe").performClick()
        scrollTo("Recommended 8")
        compose.onNodeWithText("Recommended 8").assertIsDisplayed()
        assertEquals(listOf("generate"), clicks)
    }

    /** Cards 1..perRow share a top edge; card perRow+1 starts the next row. */
    private fun assertRowSizes(perRow: Int) {
        val tops = (1..perRow + 1).map { compose.onNodeWithText("Recommended $it").getUnclippedBoundsInRoot().top }
        tops.take(perRow).forEach { assertEquals(tops.first(), it) }
        assertNotEquals(tops.first(), tops[perRow])
    }
}
