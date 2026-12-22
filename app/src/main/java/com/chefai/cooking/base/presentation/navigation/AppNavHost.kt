package com.chefai.cooking.base.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import com.chefai.cooking.domain.model.discover.RecipeBrowseSource
import com.chefai.cooking.domain.model.discover.RecipeCollection
import com.chefai.cooking.domain.model.recipe.RecipeCategory
import com.chefai.cooking.presentation.assistant.CookingAssistantScreen
import com.chefai.cooking.presentation.assistant.CookingAssistantViewModel
import com.chefai.cooking.presentation.cooking.CookingModeScreen
import com.chefai.cooking.presentation.detail.RecipeDetailScreen
import com.chefai.cooking.presentation.detail.RecipeDetailViewModel
import com.chefai.cooking.presentation.discover.DiscoverScreen
import com.chefai.cooking.presentation.discover.browse.RecipeBrowseScreen
import com.chefai.cooking.presentation.discover.browse.RecipeBrowseViewModel
import com.chefai.cooking.presentation.generator.RecipeGeneratorScreen
import com.chefai.cooking.presentation.home.HomeScreen
import com.chefai.cooking.presentation.onboarding.OnboardingViewModel
import com.chefai.cooking.presentation.onboarding.screens.CompletionScreen
import com.chefai.cooking.presentation.onboarding.screens.OnboardingStepsScreen
import com.chefai.cooking.presentation.onboarding.screens.WelcomeScreen
import com.chefai.cooking.presentation.paywall.PaywallScreen
import com.chefai.cooking.presentation.paywall.PaywallViewModel
import com.chefai.cooking.presentation.profile.EditPreferencesScreen
import com.chefai.cooking.presentation.profile.ProfileScreen
import com.chefai.cooking.presentation.saved.SavedScreen
import com.chefai.cooking.presentation.scanner.IngredientScannerScreen
import com.chefai.cooking.presentation.search.SearchScreen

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

        composable<Saved> {
            SavedScreen(
                viewModel = hiltViewModel(),
                onRecipeClick = { recipeId -> navigator.navigate(RecipeDetail(recipeId)) },
                onExplore = { navigator.navigateToTopLevel(TopLevelDestination.DISCOVER) },
            )
        }
        composable<Profile> {
            ProfileScreen(
                viewModel = hiltViewModel(),
                onUpgrade = { navigator.navigate(Paywall("profile")) },
                onEditPreferences = { navigator.navigate(EditPreferences) },
            )
        }
        composable<EditPreferences> {
            EditPreferencesScreen(
                viewModel = hiltViewModel(),
                onBack = navigator::back,
                // A new Home, so recommendations follow the new diets.
                onSaved = { navigator.navigate(Home) },
            )
        }

        composable<Search> {
            SearchScreen(
                viewModel = hiltViewModel(),
                onBack = navigator::back,
                onRecipeClick = { recipeId -> navigator.navigate(RecipeDetail(recipeId)) },
            )
        }
        composable<RecipeDetail> { entry ->
            val recipeId = entry.toRoute<RecipeDetail>().recipeId
            RecipeDetailScreen(
                viewModel = recipeDetailViewModel(recipeId),
                onBack = navigator::back,
                onStartCooking = { navigator.navigate(CookingMode(recipeId)) },
                onAskAssistant = { navigator.navigate(CookingAssistant(recipeId)) },
                onGenerateAnother = navigator::returnToGenerator,
            )
        }
        composable<CookingMode> { entry ->
            val recipeId = entry.toRoute<CookingMode>().recipeId
            CookingModeScreen(
                viewModel = recipeDetailViewModel(recipeId),
                onExit = navigator::back,
                onAskAssistant = { step -> navigator.navigate(CookingAssistant(recipeId, step)) },
            )
        }

        composable<RecipeGenerator> { entry ->
            val scanned by entry.savedStateHandle
                .getStateFlow<ArrayList<String>?>(SCANNED_INGREDIENTS_KEY, null)
                .collectAsStateWithLifecycle()
            RecipeGeneratorScreen(
                viewModel = hiltViewModel(),
                scannedIngredients = scanned,
                onScannedIngredientsUsed = { entry.savedStateHandle[SCANNED_INGREDIENTS_KEY] = null },
                onBack = navigator::back,
                onScan = { navigator.navigate(IngredientScanner) },
                onGenerated = { recipeId -> navigator.navigate(RecipeDetail(recipeId)) },
                onUpgrade = { navigator.navigate(Paywall("generator")) },
            )
        }
        composable<IngredientScanner> {
            IngredientScannerScreen(
                viewModel = hiltViewModel(),
                onBack = navigator::back,
                onUseIngredients = { navigator.backWithResult(SCANNED_INGREDIENTS_KEY, ArrayList(it)) },
                onUpgrade = { navigator.navigate(Paywall("scanner")) },
            )
        }
        composable<CookingAssistant> { entry ->
            val route = entry.toRoute<CookingAssistant>()
            CookingAssistantScreen(
                viewModel = hiltViewModel<CookingAssistantViewModel, CookingAssistantViewModel.Factory>(
                    creationCallback = { it.create(route.recipeId, route.step.takeIf { step -> step > 0 }) },
                ),
                onBack = navigator::back,
                onUpgrade = { navigator.navigate(Paywall("assistant")) },
            )
        }
        composable<Paywall> { entry ->
            val source = entry.toRoute<Paywall>().source
            PaywallScreen(
                viewModel = hiltViewModel<PaywallViewModel, PaywallViewModel.Factory>(
                    creationCallback = { it.create(source) },
                ),
                onClose = navigator::back,
            )
        }
    }
}

private const val SCANNED_INGREDIENTS_KEY = "scanned_ingredients"

@Composable
private fun recipeDetailViewModel(recipeId: String): RecipeDetailViewModel =
    hiltViewModel<RecipeDetailViewModel, RecipeDetailViewModel.Factory>(
        creationCallback = { it.create(recipeId) },
    )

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
