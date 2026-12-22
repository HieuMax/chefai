package com.chefai.cooking.base.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.chefai.cooking.base.presentation.component.AdaptiveLayout
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.util.WindowWidthClass

const val BOTTOM_NAV_TAG = "bottom_navigation"
const val NAV_RAIL_TAG = "navigation_rail"

/**
 * Adaptive main navigation (COMPONENT_GUIDELINE §8, WIREFRAME §2): a bottom bar on Compact width,
 * a navigation rail on Medium and Expanded. It is shown only on top-level destinations;
 * onboarding and pushed screens (Search, Generator, Recipe Detail) use the full window.
 */
@Composable
fun AppNavigationScaffold(
    navController: NavHostController,
    onDestinationSelected: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val selected = TopLevelDestination.entries.firstOrNull { currentDestination.isOn(it) }

    AdaptiveLayout(modifier.fillMaxSize()) { info ->
        val compact = info.widthClass == WindowWidthClass.Compact
        val bottomBarDestination = selected?.takeIf { compact }
        val railDestination = selected?.takeIf { !compact }
        // A bar pads itself for the system insets it sits against; the screens beside it must not pad again.
        val consumedInsets = when {
            bottomBarDestination != null -> WindowInsets.systemBars.only(WindowInsetsSides.Bottom)
            railDestination != null -> WindowInsets.safeDrawing.only(WindowInsetsSides.Start)
            else -> WindowInsets(0)
        }
        // content() keeps one position in the tree whichever bar is shown (or none), so the NavHost
        // and its screens' saved UI state (e.g. scroll positions) survive a bar appearing, hiding or
        // switching: Back from a pushed screen or a width-class change must not rebuild the NavHost.
        Row(Modifier.fillMaxSize()) {
            if (railDestination != null) AppNavigationRail(railDestination, onDestinationSelected)
            Column(Modifier.weight(1f)) {
                Box(
                    Modifier
                        .weight(1f)
                        .consumeWindowInsets(consumedInsets),
                ) { content() }
                if (bottomBarDestination != null) AppBottomBar(bottomBarDestination, onDestinationSelected)
            }
        }
    }
}

private fun NavDestination?.isOn(destination: TopLevelDestination): Boolean =
    this?.hierarchy?.any { it.hasRoute(destination.route::class) } == true

@Composable
private fun AppBottomBar(
    selected: TopLevelDestination,
    onDestinationSelected: (TopLevelDestination) -> Unit,
) {
    val extended = ChefAiTheme.extendedColors
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface, modifier = Modifier.testTag(BOTTOM_NAV_TAG)) {
        TopLevelDestination.entries.forEach { destination ->
            NavigationBarItem(
                selected = destination == selected,
                onClick = { onDestinationSelected(destination) },
                // The label names the destination; the icon is decorative.
                icon = { Icon(painterResource(destination.iconRes), contentDescription = null) },
                label = { Text(stringResource(destination.labelRes)) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = extended.accentContainer,
                    unselectedIconColor = extended.textSecondary,
                    unselectedTextColor = extended.textSecondary,
                ),
            )
        }
    }
}

@Composable
private fun AppNavigationRail(
    selected: TopLevelDestination,
    onDestinationSelected: (TopLevelDestination) -> Unit,
) {
    val extended = ChefAiTheme.extendedColors
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start),
        modifier = Modifier.testTag(NAV_RAIL_TAG),
    ) {
        TopLevelDestination.entries.forEach { destination ->
            NavigationRailItem(
                selected = destination == selected,
                onClick = { onDestinationSelected(destination) },
                icon = { Icon(painterResource(destination.iconRes), contentDescription = null) },
                label = { Text(stringResource(destination.labelRes)) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = extended.accentContainer,
                    unselectedIconColor = extended.textSecondary,
                    unselectedTextColor = extended.textSecondary,
                ),
            )
        }
    }
}
