package com.chefai.cooking.base.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.chefai.cooking.presentation.home.HomeScreen
import com.chefai.cooking.presentation.onboarding.OnboardingViewModel
import com.chefai.cooking.presentation.onboarding.screens.CompletionScreen
import com.chefai.cooking.presentation.onboarding.screens.OnboardingStepsScreen
import com.chefai.cooking.presentation.onboarding.screens.WelcomeScreen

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
            HomeScreen()
        }
    }
}

/** One OnboardingViewModel shared by every destination in [OnboardingGraph]. */
@Composable
private fun onboardingViewModel(navController: NavHostController, entry: NavBackStackEntry): OnboardingViewModel {
    val graphEntry = remember(entry) { navController.getBackStackEntry<OnboardingGraph>() }
    return hiltViewModel(viewModelStoreOwner = graphEntry)
}
