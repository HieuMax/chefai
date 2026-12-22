package com.chefai.cooking.base.presentation.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.chefai.cooking.R

/** Primary destinations in WIREFRAME §2 order; shown in the bottom bar or navigation rail. */
enum class TopLevelDestination(
    val route: AppRoute,
    @param:DrawableRes val iconRes: Int,
    @param:StringRes val labelRes: Int,
) {
    HOME(Home, R.drawable.ic_home, R.string.nav_home),
    DISCOVER(Discover, R.drawable.ic_discover, R.string.nav_discover),
    SAVED(Saved, R.drawable.ic_saved, R.string.nav_saved),
    PROFILE(Profile, R.drawable.ic_profile, R.string.nav_profile),
}
