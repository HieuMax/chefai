package com.chefai.cooking.util

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Width breakpoints from docs/UI_SPEC.md §8, computed from the space actually available. */
enum class WindowWidthClass {
    Compact,
    Medium,
    Expanded;

    companion object {
        fun fromWidth(width: Dp): WindowWidthClass = when {
            width < 600.dp -> Compact
            width < 840.dp -> Medium
            else -> Expanded
        }
    }
}

/** Short windows (phone landscape, split screen) where stacked hero layouts would not fit. */
fun isShortHeight(height: Dp): Boolean = height < 480.dp
