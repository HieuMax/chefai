package com.chefai.cooking.base.presentation.component

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import com.chefai.cooking.util.WindowWidthClass
import com.chefai.cooking.util.isShortHeight

@Immutable
data class AdaptiveInfo(
    val widthClass: WindowWidthClass,
    val isShortHeight: Boolean,
) {
    /** Side-by-side hero/content layout: Expanded width, or a wide-but-short window (phone landscape). */
    val useTwoPane: Boolean
        get() = widthClass == WindowWidthClass.Expanded ||
            (widthClass == WindowWidthClass.Medium && isShortHeight)
}

/** Measures the space actually available (window, split screen, or pane) and exposes it as [AdaptiveInfo]. */
@Composable
fun AdaptiveLayout(
    modifier: Modifier = Modifier,
    content: @Composable BoxWithConstraintsScope.(AdaptiveInfo) -> Unit,
) {
    BoxWithConstraints(modifier) {
        content(AdaptiveInfo(WindowWidthClass.fromWidth(maxWidth), isShortHeight(maxHeight)))
    }
}
