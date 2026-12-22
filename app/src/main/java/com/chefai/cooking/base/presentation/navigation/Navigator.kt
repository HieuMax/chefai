package com.chefai.cooking.base.presentation.navigation

import androidx.navigation.NavHostController
import javax.inject.Inject
import javax.inject.Singleton

/**
 * App-wide handle on MainActivity's NavController, so navigation rules live in one place.
 * The controller belongs to one activity instance: it is set when the NavHost is composed and
 * cleared when that composition leaves.
 */
@Singleton
class Navigator @Inject constructor() {

    private var navController: NavHostController? = null

    fun setNav(navController: NavHostController) {
        this.navController = navController
    }

    /** Drops [navController] when its activity's composition goes away; a newer one is kept. */
    fun clearNav(navController: NavHostController) {
        if (this.navController === navController) this.navController = null
    }

    fun navigate(route: AppRoute) {
        val navController = navController ?: return
        navController.navigate(route) {
            launchSingleTop = true
            when (route) {
                // Home becomes the root: onboarding can never be reached again with Back.
                is Home -> popUpTo(0) { inclusive = true }
                else -> Unit
            }
        }
    }

    /**
     * Switches tabs. Home stays the root, so Back from another tab returns to Home and Back from
     * Home leaves the app. Each tab's state is saved and restored when the user comes back to it.
     */
    fun navigateToTopLevel(destination: TopLevelDestination) {
        val navController = navController ?: return
        navController.navigate(destination.route) {
            popUpTo<Home> { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun back() {
        navController?.popBackStack()
    }

    /** Returns to the previous screen and leaves [value] in its saved state under [key]. */
    fun backWithResult(key: String, value: ArrayList<String>) {
        navController?.previousBackStackEntry?.savedStateHandle?.set(key, value)
        back()
    }

    /** From an AI recipe back to the form it came from, or to a new form (e.g. opened from Saved). */
    fun returnToGenerator() {
        if (navController?.popBackStack(RecipeGenerator, inclusive = false) != true) navigate(RecipeGenerator)
    }
}
