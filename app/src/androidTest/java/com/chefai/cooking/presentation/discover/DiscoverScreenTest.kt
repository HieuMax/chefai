package com.chefai.cooking.presentation.discover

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
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chefai.cooking.domain.model.discover.CollectionPreview
import com.chefai.cooking.domain.model.discover.RecipeCollection
import com.chefai.cooking.domain.model.recipe.Recipe
import com.chefai.cooking.domain.model.recipe.RecipeCategory
import com.chefai.cooking.domain.model.recipe.RecipeCategoryPreview
import com.chefai.cooking.domain.model.recipe.RecipeDifficulty
import com.chefai.cooking.presentation.base.IBaseEvent
import com.chefai.cooking.presentation.discover.components.DISCOVER_CATEGORIES_LOADING_TAG
import com.chefai.cooking.presentation.discover.components.DISCOVER_COLLECTIONS_LOADING_TAG
import com.chefai.cooking.presentation.discover.components.collectionRowTag
import com.chefai.cooking.ui.theme.ChefAiTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DiscoverScreenTest {

    @get:Rule
    val compose = createComposeRule()

    // No image URLs: tests must not depend on the network.
    private val categories = RecipeCategory.entries.map { RecipeCategoryPreview(it) }
    private val quick = (1..6).map {
        Recipe("q$it", "Quick $it", preparationTimeMinutes = 10, difficulty = RecipeDifficulty.EASY)
    }
    private val protein = listOf(Recipe("p1", "Protein One"))
    private val collections = listOf(
        CollectionPreview(RecipeCollection.QUICK_AND_EASY, quick, totalCount = 9),
        CollectionPreview(RecipeCollection.HIGH_PROTEIN, protein, totalCount = 1),
    )
    private val loaded = DiscoverState(
        categories = DiscoverSectionState.Success(categories),
        collections = DiscoverSectionState.Success(collections),
    )

    private val events = mutableListOf<IBaseEvent>()
    private val clicks = mutableListOf<String>()

    private fun setDiscover(state: DiscoverState, width: Dp? = null, height: Dp = 900.dp, fontScale: Float? = null) =
        compose.setContent {
            ChefAiTheme {
                WithFontScale(fontScale) {
                    val discover: @Composable () -> Unit = {
                        DiscoverContent(
                            uiState = state,
                            onEvent = { events += it },
                            onSearchClick = { clicks += "search" },
                            onGenerateClick = { clicks += "generate" },
                            onCategoryClick = { clicks += "category:${it.id}" },
                            onCollectionClick = { clicks += "collection:${it.id}" },
                            onRecipeClick = { clicks += "recipe:$it" },
                        )
                    }
                    if (width == null) discover() else Box(Modifier.requiredSize(width, height)) { discover() }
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
        compose.onNodeWithTag(DISCOVER_LIST_TAG).performScrollToNode(hasText(text))
    }

    @Test
    fun success_rendersHeaderSearchCategoriesCtaAndCollections() {
        setDiscover(loaded)
        compose.onNodeWithText("Discover").assertIsDisplayed()
        compose.onNodeWithText("Explore delicious ideas for your next meal.").assertIsDisplayed()
        compose.onNodeWithText("Search recipes, ingredients…").assertIsDisplayed()
        listOf("Breakfast", "Lunch", "Dinner", "Desserts", "Snacks", "Drinks").forEach {
            scrollTo(it)
            compose.onNodeWithText(it).assertIsDisplayed()
        }
        scrollTo("Not sure what to cook?")
        compose.onNodeWithText("Let AI create a recipe based on your ingredients and preferences.").assertIsDisplayed()
        scrollTo("Quick & Easy Meals")
        compose.onNodeWithText("Ready in 30 minutes or less.").assertIsDisplayed()
        compose.onNodeWithText("Quick 1").assertIsDisplayed()
        scrollTo("High Protein")
        compose.onNodeWithText("Protein-packed meals to keep you going.").assertIsDisplayed()
        // Empty collections never reach the UI.
        compose.onNodeWithText("Healthy Choices").assertDoesNotExist()
    }

    @Test
    fun entryPoints_invokeTheirNavigationCallbacks() {
        setDiscover(loaded)
        compose.onNodeWithText("Search recipes, ingredients…").performClick()
        scrollTo("Dinner")
        compose.onNodeWithText("Dinner").performClick()
        scrollTo("Generate Recipe")
        compose.onNodeWithText("Generate Recipe").performClick()
        scrollTo("Quick & Easy Meals")
        compose.onNodeWithContentDescription("See all Quick & Easy Meals").performClick()
        compose.onNodeWithText("Quick 1").performClick()
        compose.onNodeWithTag(collectionRowTag(RecipeCollection.QUICK_AND_EASY)).performScrollToNode(hasText("Quick 6"))
        compose.onNodeWithText("Quick 6").performClick()

        assertEquals(
            listOf("search", "category:dinner", "generate", "collection:quick_and_easy", "recipe:q1", "recipe:q6"),
            clicks,
        )
    }

    @Test
    fun loading_showsSkeletons_andKeepsHeaderSearchAndCta() {
        setDiscover(DiscoverState())
        compose.onNodeWithText("Discover").assertIsDisplayed()
        compose.onNodeWithText("Search recipes, ingredients…").assertIsDisplayed()
        compose.onNodeWithTag(DISCOVER_CATEGORIES_LOADING_TAG).assertIsDisplayed()
        compose.onNodeWithTag(DISCOVER_LIST_TAG).performScrollToNode(hasTestTag(DISCOVER_COLLECTIONS_LOADING_TAG))
        compose.onNodeWithTag(DISCOVER_COLLECTIONS_LOADING_TAG).assertIsDisplayed()
        scrollTo("Generate Recipe")
        compose.onNodeWithText("Generate Recipe").assertIsDisplayed()
    }

    @Test
    fun empty_showsFriendlyMessage_withoutSections() {
        setDiscover(DiscoverState(DiscoverSectionState.Empty, DiscoverSectionState.Empty))
        scrollTo("Nothing to discover yet")
        compose.onNodeWithText("Nothing to discover yet").assertIsDisplayed()
        compose.onNodeWithText("Categories").assertDoesNotExist()
        scrollTo("Generate Recipe")
        compose.onNodeWithText("Generate Recipe").assertIsDisplayed()
    }

    @Test
    fun error_showsOneMessage_andRetrySendsEvent() {
        setDiscover(DiscoverState(DiscoverSectionState.Error, DiscoverSectionState.Error))
        scrollTo("We couldn't load Discover")
        compose.onNodeWithText("We couldn't load categories").assertDoesNotExist()
        compose.onNodeWithText("Try again").performClick()
        assertEquals(listOf<IBaseEvent>(DiscoverEvent.Retry), events)
    }

    @Test
    fun partialFailure_keepsLoadedSection_andOffersRetryForTheFailedOne() {
        setDiscover(loaded.copy(collections = DiscoverSectionState.Error))
        scrollTo("Breakfast")
        compose.onNodeWithText("Breakfast").assertIsDisplayed()
        scrollTo("We couldn't load collections")
        compose.onNodeWithText("Try again").performClick()
        assertEquals(listOf<IBaseEvent>(DiscoverEvent.Retry), events)
    }

    @Test
    fun compactWidth_showsThreeCategoriesPerRow() {
        setDiscover(loaded, width = 360.dp, height = 2000.dp)
        assertCategoryRow(perRow = 3)
    }

    @Test
    fun mediumAndExpandedWidths_showAllCategoriesInOneRow() {
        setDiscover(loaded, width = 1400.dp, height = 2000.dp)
        val tops = listOf("Breakfast", "Drinks").map { compose.onNodeWithText(it).getUnclippedBoundsInRoot().top }
        assertEquals(tops[0], tops[1])
        // Capped content width: a category stays a small tile, not a stretched card.
        val width = compose.onNodeWithText("Breakfast").getUnclippedBoundsInRoot().let { it.right - it.left }
        assertTrue("category item too wide: $width", width < 200.dp)
    }

    @Test
    fun landscapePhoneSize_rendersAndScrolls() {
        setDiscover(loaded, width = 780.dp, height = 360.dp)
        scrollTo("High Protein")
        compose.onNodeWithText("Protein One").assertExists()
    }

    @Test
    fun largeFontScale_keepsEverythingReachable() {
        setDiscover(loaded, fontScale = 2f)
        compose.onNodeWithText("Discover").assertIsDisplayed()
        scrollTo("Drinks")
        compose.onNodeWithText("Drinks").performClick()
        scrollTo("Generate Recipe")
        compose.onNodeWithText("Generate Recipe").performClick()
        scrollTo("Protein One")
        // At 2x font the section is taller than the viewport: scrolling to it can leave the card below.
        compose.onNodeWithTag(DISCOVER_LIST_TAG).performTouchInput { swipeUp() }
        compose.onNodeWithText("Protein One").assertIsDisplayed()
        assertEquals(listOf("category:drink", "generate"), clicks)
    }

    /** Categories 1..perRow share a top edge; the next one starts a new row. */
    private fun assertCategoryRow(perRow: Int) {
        val names = listOf("Breakfast", "Lunch", "Dinner", "Desserts", "Snacks", "Drinks")
        val tops = names.take(perRow + 1).map { compose.onNodeWithText(it).getUnclippedBoundsInRoot().top }
        tops.take(perRow).forEach { assertEquals(tops.first(), it) }
        assertNotEquals(tops.first(), tops[perRow])
    }
}
