package com.chefai.cooking.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.min
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chefai.cooking.R
import com.chefai.cooking.base.presentation.component.AdaptiveLayout
import com.chefai.cooking.base.presentation.component.AiGeneratorBanner
import com.chefai.cooking.base.presentation.component.ContentMessage
import com.chefai.cooking.base.presentation.component.SearchEntryBar
import com.chefai.cooking.base.presentation.component.WideBannerMinWidth
import com.chefai.cooking.base.presentation.component.recipeGridColumns
import com.chefai.cooking.presentation.base.IBaseEvent
import com.chefai.cooking.presentation.home.components.FeaturedRecipeSection
import com.chefai.cooking.presentation.home.components.HomeHeader
import com.chefai.cooking.presentation.home.components.homeLoadingSection
import com.chefai.cooking.presentation.home.components.recommendedRecipeSection
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing
import com.chefai.cooking.util.WindowWidthClass

const val HOME_GRID_TAG = "home_grid"

/** Home (F02). Navigation targets are passed in; Home owns no search, generation or detail logic. */
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onSearchClick: () -> Unit,
    onGenerateClick: () -> Unit,
    onRecipeClick: (recipeId: String) -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // Keeps the greeting current while Home is visible (also when returning from another tab or screen).
    LifecycleStartEffect(viewModel) {
        viewModel.onEvent(HomeEvent.ScreenStarted)
        onStopOrDispose { viewModel.onEvent(HomeEvent.ScreenStopped) }
    }
    HomeContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onSearchClick = onSearchClick,
        onGenerateClick = onGenerateClick,
        onRecipeClick = onRecipeClick,
        onProfileClick = onProfileClick,
        modifier = modifier,
    )
}

/**
 * Stateless Home, used by previews and UI tests. One LazyVerticalGrid holds every section, so the
 * whole screen scrolls together and recommended cards fill as many columns as the width allows.
 */
@Composable
fun HomeContent(
    uiState: HomeState,
    onEvent: (IBaseEvent) -> Unit,
    onSearchClick: () -> Unit,
    onGenerateClick: () -> Unit,
    onRecipeClick: (recipeId: String) -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AdaptiveLayout(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) { info ->
        val sidePadding = if (info.widthClass == WindowWidthClass.Compact) Spacing.spacing4 else Spacing.spacing6
        val contentWidth = min(maxWidth - sidePadding * 2, Dimensions.browseContentMaxWidth)
        // Centre constrained content with padding (not a narrower grid) so the margins still scroll.
        val gutter = (maxWidth - contentWidth) / 2
        val columns = recipeGridColumns(contentWidth)

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(horizontal = gutter, vertical = Spacing.spacing6),
            horizontalArrangement = Arrangement.spacedBy(Spacing.spacing4),
            verticalArrangement = Arrangement.spacedBy(Spacing.spacing4),
            modifier = Modifier
                .fillMaxSize()
                .testTag(HOME_GRID_TAG),
        ) {
            fullWidthItem("header") {
                HomeHeader(dayPeriod = uiState.dayPeriod, onProfileClick = onProfileClick)
            }
            fullWidthItem("search") {
                SearchEntryBar(onClick = onSearchClick)
            }
            fullWidthItem("ai_generator") {
                AiGeneratorBanner(
                    title = stringResource(R.string.home_ai_title),
                    description = stringResource(R.string.home_ai_description),
                    onGenerateClick = onGenerateClick,
                    wide = contentWidth >= WideBannerMinWidth,
                )
            }
            recipeContent(uiState.content, columns, onRecipeClick, onRetry = { onEvent(HomeEvent.Retry) })
        }
    }
}

private fun LazyGridScope.recipeContent(
    content: HomeContentState,
    columns: Int,
    onRecipeClick: (String) -> Unit,
    onRetry: () -> Unit,
) {
    when (content) {
        HomeContentState.Loading -> homeLoadingSection(columns)
        is HomeContentState.Success -> {
            if (content.featured.isNotEmpty()) {
                fullWidthItem("featured") {
                    FeaturedRecipeSection(
                        recipes = content.featured,
                        onRecipeClick = onRecipeClick,
                        modifier = Modifier.padding(top = Spacing.spacing2),
                    )
                }
            }
            recommendedRecipeSection(content.recommended, onRecipeClick)
        }
        HomeContentState.Empty -> fullWidthItem("empty") {
            ContentMessage(
                title = stringResource(R.string.home_empty_title),
                description = stringResource(R.string.home_empty_description),
                modifier = Modifier.padding(top = Spacing.spacing8),
            )
        }
        HomeContentState.Error -> fullWidthItem("error") {
            ContentMessage(
                title = stringResource(R.string.home_error_title),
                description = stringResource(R.string.home_error_description),
                actionText = stringResource(R.string.action_retry),
                onAction = onRetry,
                modifier = Modifier.padding(top = Spacing.spacing8),
            )
        }
    }
}

private fun LazyGridScope.fullWidthItem(key: String, content: @Composable () -> Unit) {
    item(key = key, span = { GridItemSpan(maxLineSpan) }) { content() }
}
