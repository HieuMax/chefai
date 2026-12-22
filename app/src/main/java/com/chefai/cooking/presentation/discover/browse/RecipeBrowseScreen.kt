package com.chefai.cooking.presentation.discover.browse

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.min
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chefai.cooking.R
import com.chefai.cooking.base.presentation.component.AdaptiveLayout
import com.chefai.cooking.base.presentation.component.ContentMessage
import com.chefai.cooking.base.presentation.component.RecipeCard
import com.chefai.cooking.base.presentation.component.RecipeCardPlaceholder
import com.chefai.cooking.base.presentation.component.recipeGridColumns
import com.chefai.cooking.domain.model.discover.RecipeBrowseSource
import com.chefai.cooking.presentation.base.IBaseEvent
import com.chefai.cooking.presentation.discover.description
import com.chefai.cooking.presentation.discover.labelRes
import com.chefai.cooking.presentation.discover.titleRes
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing
import com.chefai.cooking.util.WindowWidthClass

const val BROWSE_GRID_TAG = "recipe_browse_grid"
const val BROWSE_LOADING_TAG = "recipe_browse_loading"

@Composable
fun RecipeBrowseScreen(
    viewModel: RecipeBrowseViewModel,
    onBack: () -> Unit,
    onRecipeClick: (recipeId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    RecipeBrowseContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onBack = onBack,
        onRecipeClick = onRecipeClick,
        modifier = modifier,
    )
}

/**
 * Stateless recipe listing for a category or collection: back, title and an adaptive grid of
 * 2 / 3–4 columns (F03 §9). Pushed above the main navigation, like Recipe Detail.
 */
@Composable
fun RecipeBrowseContent(
    uiState: RecipeBrowseState,
    onEvent: (IBaseEvent) -> Unit,
    onBack: () -> Unit,
    onRecipeClick: (recipeId: String) -> Unit,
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
        val gutter = (maxWidth - contentWidth) / 2
        val columns = recipeGridColumns(contentWidth)

        Column(Modifier.fillMaxSize()) {
            BrowseTopBar(source = uiState.source, onBack = onBack)
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(
                    start = gutter,
                    end = gutter,
                    top = Spacing.spacing2,
                    bottom = Spacing.spacing6,
                ),
                horizontalArrangement = Arrangement.spacedBy(Spacing.spacing4),
                verticalArrangement = Arrangement.spacedBy(Spacing.spacing4),
                modifier = Modifier
                    .weight(1f)
                    .testTag(BROWSE_GRID_TAG),
            ) {
                sourceDescription(uiState.source)
                browseContent(uiState.content, columns, onRecipeClick, onRetry = { onEvent(RecipeBrowseEvent.Retry) })
            }
        }
    }
}

@Composable
private fun BrowseTopBar(source: RecipeBrowseSource, onBack: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.spacing2, vertical = Spacing.spacing2),
    ) {
        IconButton(onClick = onBack) {
            Icon(
                painter = painterResource(R.drawable.ic_back),
                contentDescription = stringResource(R.string.action_back),
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(Dimensions.iconStandard),
            )
        }
        Spacer(Modifier.width(Spacing.spacing2))
        Text(
            text = stringResource(source.browseTitleRes()),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 2,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
        )
    }
}

/** A collection's description under the title; categories have none. */
private fun LazyGridScope.sourceDescription(source: RecipeBrowseSource) {
    if (source is RecipeBrowseSource.Collection) {
        item(key = "description", span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = source.collection.description(),
                style = MaterialTheme.typography.bodyLarge,
                color = ChefAiTheme.extendedColors.textSecondary,
            )
        }
    }
}

private fun LazyGridScope.browseContent(
    content: RecipeBrowseContentState,
    columns: Int,
    onRecipeClick: (String) -> Unit,
    onRetry: () -> Unit,
) {
    when (content) {
        RecipeBrowseContentState.Loading -> items(count = columns * 3, key = { "loading_$it" }) { index ->
            // The first skeleton carries the announcement and test tag for the whole loading grid.
            val loadingDescription = stringResource(R.string.browse_loading)
            RecipeCardPlaceholder(
                if (index == 0) {
                    Modifier
                        .testTag(BROWSE_LOADING_TAG)
                        .semantics { contentDescription = loadingDescription }
                } else {
                    Modifier
                },
            )
        }
        is RecipeBrowseContentState.Success -> items(content.recipes, key = { it.id }) { recipe ->
            RecipeCard(recipe = recipe, onClick = { onRecipeClick(recipe.id) })
        }
        RecipeBrowseContentState.Empty -> item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
            ContentMessage(
                title = stringResource(R.string.browse_empty_title),
                description = stringResource(R.string.browse_empty_description),
                modifier = Modifier.padding(top = Spacing.spacing8),
            )
        }
        RecipeBrowseContentState.Error -> item(key = "error", span = { GridItemSpan(maxLineSpan) }) {
            ContentMessage(
                title = stringResource(R.string.browse_error_title),
                description = stringResource(R.string.browse_error_description),
                actionText = stringResource(R.string.action_retry),
                onAction = onRetry,
                modifier = Modifier.padding(top = Spacing.spacing8),
            )
        }
    }
}

private fun RecipeBrowseSource.browseTitleRes(): Int = when (this) {
    is RecipeBrowseSource.Category -> category.labelRes()
    is RecipeBrowseSource.Collection -> collection.titleRes()
}
