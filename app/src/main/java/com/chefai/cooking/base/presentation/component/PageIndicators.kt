package com.chefai.cooking.base.presentation.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import com.chefai.cooking.ui.theme.ChefAiShapes
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing

/** Rounded 6dp step progress bar (ONBOARDING_SPEC §3.4). */
@Composable
fun StepProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), label = "progress")
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(Dimensions.progressBarHeight)
            .clip(ChefAiShapes.pill)
            .background(ChefAiTheme.extendedColors.border)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(progress, 0f..1f) },
    ) {
        Box(
            Modifier
                .fillMaxWidth(animated)
                .fillMaxHeight()
                .clip(ChefAiShapes.pill)
                .background(MaterialTheme.colorScheme.primary),
        )
    }
}

/** Pager position dots. [description] is announced instead of individual dots. */
@Composable
fun PageIndicatorDots(
    pageCount: Int,
    currentPage: Int,
    description: String,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Spacing.spacing2),
        modifier = modifier.semantics(mergeDescendants = true) { contentDescription = description },
    ) {
        repeat(pageCount) { index ->
            val color by animateColorAsState(
                if (index == currentPage) MaterialTheme.colorScheme.primary else ChefAiTheme.extendedColors.border,
                label = "dot",
            )
            Box(
                Modifier
                    .size(Dimensions.pageIndicatorDot)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}
