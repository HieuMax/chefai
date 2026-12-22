package com.chefai.cooking.ui.theme

import androidx.compose.ui.unit.dp

/** Component dimensions from docs/UI_SPEC.md §6–7 and docs/design/ONBOARDING_SPEC.md §3. */
object Dimensions {
    val buttonHeight = 52.dp
    val buttonHorizontalPadding = 20.dp
    val minTouchTarget = 48.dp

    val iconSmall = 20.dp
    val iconStandard = 24.dp
    val iconLarge = 32.dp

    val borderWidth = 1.dp
    val borderWidthSelected = 2.dp

    val progressBarHeight = 6.dp
    val pageIndicatorDot = 8.dp
    val selectionCardMinHeight = 72.dp
    val featureIconContainer = 48.dp

    // Placeholder illustration sizing until approved artwork is delivered (see F01 known limitations).
    val illustrationContainer = 160.dp
    val illustrationContainerLarge = 220.dp
    val illustrationIcon = 72.dp

    /** Max width for reading/form content on Medium and Expanded windows (UI_SPEC §8 "use widthIn"). */
    val contentMaxWidth = 560.dp
    /** Max width for two-pane layouts on Expanded windows. */
    val twoPaneMaxWidth = 1040.dp

    /** Max width for multi-column browsing content (Home recipe grid) on Expanded windows. */
    val browseContentMaxWidth = 1040.dp

    // Recipe cards (COMPONENT_GUIDELINE §7). One image ratio everywhere so cards stay consistent.
    const val recipeImageAspectRatio = 4f / 3f
    val featuredRecipeCardWidth = 260.dp
    /** Recipe cards in Discover collection carousels: narrower, so more of the row is visible. */
    val collectionRecipeCardWidth = 200.dp
    val skeletonTextHeight = 14.dp
}
