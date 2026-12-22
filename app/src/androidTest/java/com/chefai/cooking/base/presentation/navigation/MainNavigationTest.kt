package com.chefai.cooking.base.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.chefai.cooking.ui.theme.ChefAiTheme
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

/**
 * Main navigation with the real [Navigator], [AppNavigationScaffold] and routes. Screen bodies are
 * simple stand-ins so the test covers navigation only (Home's own UI is in HomeScreenTest).
 */
class MainNavigationTest {

    @get:Rule
    val compose = createComposeRule()

    private val navigator = Navigator()
    private lateinit var navController: NavHostController

    private var width by mutableStateOf(400.dp)

    private fun setApp(width: Dp = 400.dp) = compose.setContent {
        this.width = width
        ChefAiTheme {
            Box(Modifier.requiredSize(this.width, 800.dp)) {
                navController = rememberNavController()
                DisposableEffect(navController) {
                    navigator.setNav(navController)
                    onDispose { navigator.clearNav(navController) }
                }
                AppNavigationScaffold(navController, onDestinationSelected = navigator::navigateToTopLevel) {
                    NavHost(navController, startDestination = Home) {
                        composable<Home> {
                            Column {
                                TextButton(onClick = { navigator.navigate(RecipeDetail("52772")) }) { Text("Home screen") }
                                // Saveable scroll state, like Home's recipe grid.
                                LazyColumn(Modifier.testTag(HOME_LIST_TAG)) {
                                    items(100) { Text("Row $it") }
                                }
                            }
                        }
                        composable<Discover> {
                            TextButton(onClick = { navigator.navigate(CategoryRecipes("dinner")) }) { Text("Discover screen") }
                        }
                        composable<CategoryRecipes> { entry ->
                            Text("Category ${entry.toRoute<CategoryRecipes>().categoryId}")
                        }
                        composable<Saved> { Text("Saved screen") }
                        composable<Profile> { Text("Profile screen") }
                        composable<RecipeDetail> { entry ->
                            Text("Detail ${entry.toRoute<RecipeDetail>().recipeId}")
                        }
                    }
                }
            }
        }
    }

    private fun bottomBarItem(label: String) =
        compose.onNode(hasText(label) and hasAnyAncestor(hasTestTag(BOTTOM_NAV_TAG)), useUnmergedTree = true)

    @Test
    fun compact_showsBottomBar_andSwitchesTabs() {
        setApp()
        compose.onNodeWithTag(BOTTOM_NAV_TAG).assertIsDisplayed()
        compose.onNodeWithTag(NAV_RAIL_TAG).assertDoesNotExist()

        bottomBarItem("Discover").performClick()
        compose.onNodeWithText("Discover screen").assertIsDisplayed()
        bottomBarItem("Saved").performClick()
        compose.onNodeWithText("Saved screen").assertIsDisplayed()
        bottomBarItem("Profile").performClick()
        compose.onNodeWithText("Profile screen").assertIsDisplayed()
        bottomBarItem("Home").performClick()
        compose.onNodeWithText("Home screen").assertIsDisplayed()
    }

    @Test
    fun selectedTab_followsCurrentDestination() {
        setApp()
        compose.onNode(hasText("Home") and hasAnyAncestor(hasTestTag(BOTTOM_NAV_TAG))).assertIsSelected()
        bottomBarItem("Saved").performClick()
        compose.onNode(hasText("Saved") and hasAnyAncestor(hasTestTag(BOTTOM_NAV_TAG))).assertIsSelected()
    }

    @Test
    fun backFromATab_returnsHome_andHomeStaysRoot() {
        setApp()
        bottomBarItem("Discover").performClick()
        bottomBarItem("Saved").performClick()
        compose.runOnIdle { navigator.back() }
        compose.onNodeWithText("Home screen").assertIsDisplayed()
        // Tabs replace each other above Home instead of stacking up.
        compose.runOnIdle { assertNull(navController.previousBackStackEntry) }
    }

    @Test
    fun recipeDetail_receivesId_andHidesMainNavigation() {
        setApp()
        compose.onNodeWithText("Home screen").performClick()
        compose.onNodeWithText("Detail 52772").assertIsDisplayed()
        compose.onNodeWithTag(BOTTOM_NAV_TAG).assertDoesNotExist()

        compose.runOnIdle { navigator.back() }
        compose.onNodeWithText("Home screen").assertIsDisplayed()
        compose.onNodeWithTag(BOTTOM_NAV_TAG).assertIsDisplayed()
    }

    @Test
    fun mediumAndExpanded_useNavigationRail() {
        setApp(width = 700.dp)
        compose.onNodeWithTag(NAV_RAIL_TAG).assertExists()
        compose.onNodeWithTag(BOTTOM_NAV_TAG).assertDoesNotExist()
        compose.onNode(hasText("Discover") and hasAnyAncestor(hasTestTag(NAV_RAIL_TAG)), useUnmergedTree = true)
            .performClick()
        compose.onNodeWithText("Discover screen").assertExists()
    }

    @Test
    fun categoryListing_fromDiscover_receivesId_andBackReturnsToDiscover() {
        setApp()
        bottomBarItem("Discover").performClick()
        compose.onNodeWithText("Discover screen").performClick()
        compose.onNodeWithText("Category dinner").assertIsDisplayed()
        compose.onNodeWithTag(BOTTOM_NAV_TAG).assertDoesNotExist()

        compose.runOnIdle { navigator.back() }
        compose.onNodeWithText("Discover screen").assertIsDisplayed()
        compose.onNode(hasText("Discover") and hasAnyAncestor(hasTestTag(BOTTOM_NAV_TAG))).assertIsSelected()
    }

    @Test
    fun homeScrollPosition_survivesPushedScreenAndBack() {
        setApp()
        compose.onNodeWithTag(HOME_LIST_TAG).performScrollToIndex(40)
        compose.onNodeWithText("Row 40").assertIsDisplayed()

        compose.runOnIdle { navigator.navigate(RecipeDetail("1")) }
        compose.onNodeWithText("Detail 1").assertIsDisplayed()
        compose.runOnIdle { navigator.back() }

        compose.onNodeWithText("Row 40").assertIsDisplayed()
        compose.onNodeWithText("Row 0").assertDoesNotExist()
    }

    @Test
    fun homeScrollPosition_survivesSwitchFromBottomBarToRail() {
        setApp()
        compose.onNodeWithTag(HOME_LIST_TAG).performScrollToIndex(40)
        compose.runOnIdle { width = 700.dp }

        compose.onNodeWithTag(NAV_RAIL_TAG).assertExists()
        // The 700dp test window is wider than the phone screen, so its left edge is off-screen: check
        // composition, not visibility. Row 0 being absent proves the list kept its scroll position.
        compose.onNodeWithText("Row 40").assertExists()
        compose.onNodeWithText("Row 0").assertDoesNotExist()
    }

    private companion object {
        const val HOME_LIST_TAG = "home_list"
    }
}
