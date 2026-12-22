package com.chefai.cooking.base.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import com.chefai.cooking.R
import com.chefai.cooking.domain.model.discover.RecipeBrowseSource
import com.chefai.cooking.domain.model.discover.RecipeCollection
import com.chefai.cooking.domain.model.recipe.RecipeCategory
import com.chefai.cooking.presentation.discover.DiscoverScreen
import com.chefai.cooking.presentation.discover.browse.RecipeBrowseScreen
import com.chefai.cooking.presentation.discover.browse.RecipeBrowseViewModel
import com.chefai.cooking.presentation.home.HomeScreen
import com.chefai.cooking.presentation.onboarding.OnboardingViewModel
import com.chefai.cooking.presentation.onboarding.screens.CompletionScreen
import com.chefai.cooking.presentation.onboarding.screens.OnboardingStepsScreen
import com.chefai.cooking.presentation.onboarding.screens.WelcomeScreen
import com.chefai.cooking.presentation.placeholder.FeaturePlaceholderScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    navigator: Navigator,
    startDestination: AppRoute,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        navigation<OnboardingGraph>(startDestination = Welcome) {
            composable<Welcome> {
                WelcomeScreen(onGetStarted = { navigator.navigate(OnboardingSteps) })
            }
            composable<OnboardingSteps> { entry ->
                OnboardingStepsScreen(
                    viewModel = onboardingViewModel(navController, entry),
                    onStepsFinished = { navigator.navigate(OnboardingCompletion) },
                    onLeaveSteps = { navigator.back() },
                )
            }
            composable<OnboardingCompletion> { entry ->
                CompletionScreen(
                    viewModel = onboardingViewModel(navController, entry),
                    onCompleted = { navigator.navigate(Home) },
                )
            }
        }

        composable<Home> {
            HomeScreen(
                viewModel = hiltViewModel(),
                onSearchClick = { navigator.navigate(Search) },
                onGenerateClick = { navigator.navigate(RecipeGenerator) },
                onRecipeClick = { recipeId -> navigator.navigate(RecipeDetail(recipeId)) },
                onProfileClick = { navigator.navigateToTopLevel(TopLevelDestination.PROFILE) },
            )
        }

        composable<Discover> {
            DiscoverScreen(
                viewModel = hiltViewModel(),
                onSearchClick = { navigator.navigate(Search) },
                onGenerateClick = { navigator.navigate(RecipeGenerator) },
                onCategoryClick = { category -> navigator.navigate(CategoryRecipes(category.id)) },
                onCollectionClick = { collection -> navigator.navigate(CollectionRecipes(collection.id)) },
                onRecipeClick = { recipeId -> navigator.navigate(RecipeDetail(recipeId)) },
            )
        }
        composable<CategoryRecipes> { entry ->
            val source = RecipeCategory.fromId(entry.toRoute<CategoryRecipes>().categoryId)
                ?.let(RecipeBrowseSource::Category)
            RecipeBrowseDestination(source, navigator)
        }
        composable<CollectionRecipes> { entry ->
            val source = RecipeCollection.fromId(entry.toRoute<CollectionRecipes>().collectionId)
                ?.let(RecipeBrowseSource::Collection)
            RecipeBrowseDestination(source, navigator)
        }

        // Top-level tabs and pushed screens owned by later features (placeholders for now).
        composable<Saved> { FeaturePlaceholderScreen(title = stringResource(R.string.nav_saved)) }
        composable<Profile> { FeaturePlaceholderScreen(title = stringResource(R.string.nav_profile)) }
        composable<Search> {
            FeaturePlaceholderScreen(title = stringResource(R.string.placeholder_search_title), onBack = navigator::back)
        }
        composable<RecipeGenerator> {
            FeaturePlaceholderScreen(title = stringResource(R.string.placeholder_generator_title), onBack = navigator::back)
        }
        composable<RecipeDetail> {
            // The RecipeDetail(recipeId) route is the navigation contract F05 receives.
            FeaturePlaceholderScreen(
                title = stringResource(R.string.placeholder_recipe_detail_title),
                onBack = navigator::back,
            )
        }
    }
}

/** Category or collection listing; an unknown id (e.g. from an outdated link) just goes back. */
@Composable
private fun RecipeBrowseDestination(source: RecipeBrowseSource?, navigator: Navigator) {
    if (source == null) {
        LaunchedEffect(Unit) { navigator.back() }
        return
    }
    RecipeBrowseScreen(
        viewModel = hiltViewModel<RecipeBrowseViewModel, RecipeBrowseViewModel.Factory>(
            creationCallback = { factory -> factory.create(source) },
        ),
        onBack = navigator::back,
        onRecipeClick = { recipeId -> navigator.navigate(RecipeDetail(recipeId)) },
    )
}

/** One OnboardingViewModel shared by every destination in [OnboardingGraph]. */
@Composable
private fun onboardingViewModel(navController: NavHostController, entry: NavBackStackEntry): OnboardingViewModel {
    val graphEntry = remember(entry) { navController.getBackStackEntry<OnboardingGraph>() }
    return hiltViewModel(viewModelStoreOwner = graphEntry)
}
