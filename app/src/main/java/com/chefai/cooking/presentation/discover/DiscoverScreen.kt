package com.chefai.cooking.presentation.discover

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.min
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chefai.cooking.R
import com.chefai.cooking.base.presentation.component.AdaptiveLayout
import com.chefai.cooking.base.presentation.component.AiGeneratorBanner
import com.chefai.cooking.base.presentation.component.ContentMessage
import com.chefai.cooking.base.presentation.component.SearchEntryBar
import com.chefai.cooking.base.presentation.component.WideBannerMinWidth
import com.chefai.cooking.domain.model.discover.CollectionPreview
import com.chefai.cooking.domain.model.discover.RecipeCollection
import com.chefai.cooking.domain.model.recipe.RecipeCategory
import com.chefai.cooking.domain.model.recipe.RecipeCategoryPreview
import com.chefai.cooking.presentation.base.IBaseEvent
import com.chefai.cooking.presentation.discover.components.CuratedCollectionPlaceholder
import com.chefai.cooking.presentation.discover.components.CuratedCollectionSection
import com.chefai.cooking.presentation.discover.components.DiscoverHeader
import com.chefai.cooking.presentation.discover.components.RecipeCategorySection
import com.chefai.cooking.presentation.discover.components.RecipeCategorySectionPlaceholder
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing
import com.chefai.cooking.util.WindowWidthClass

const val DISCOVER_LIST_TAG = "discover_list"

/**
 * Discover (F03). Navigation targets are passed in; Discover owns no search, filtering,
 * generation or detail logic.
 */
@Composable
fun DiscoverScreen(
    viewModel: DiscoverViewModel,
    onSearchClick: () -> Unit,
    onGenerateClick: () -> Unit,
    onCategoryClick: (RecipeCategory) -> Unit,
    onCollectionClick: (RecipeCollection) -> Unit,
    onRecipeClick: (recipeId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DiscoverContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onSearchClick = onSearchClick,
        onGenerateClick = onGenerateClick,
        onCategoryClick = onCategoryClick,
        onCollectionClick = onCollectionClick,
        onRecipeClick = onRecipeClick,
        modifier = modifier,
    )
}

/**
 * Stateless Discover, used by previews and UI tests. One LazyColumn holds every section so the
 * screen scrolls as a whole; content is centred and capped on wide windows (F03 §9).
 */
@Composable
fun DiscoverContent(
    uiState: DiscoverState,
    onEvent: (IBaseEvent) -> Unit,
    onSearchClick: () -> Unit,
    onGenerateClick: () -> Unit,
    onCategoryClick: (RecipeCategory) -> Unit,
    onCollectionClick: (RecipeCollection) -> Unit,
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
        // Centre constrained content with padding (not a narrower list) so the margins still scroll.
        val gutter = (maxWidth - contentWidth) / 2
        val onRetry = { onEvent(DiscoverEvent.Retry) }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = gutter, vertical = Spacing.spacing6),
            verticalArrangement = Arrangement.spacedBy(Spacing.spacing6),
            modifier = Modifier
                .fillMaxSize()
                .testTag(DISCOVER_LIST_TAG),
        ) {
            item(key = "header") { DiscoverHeader() }
            item(key = "search") { SearchEntryBar(onClick = onSearchClick) }
            when {
                uiState.isError -> item(key = "error") {
                    ContentMessage(
                        title = stringResource(R.string.discover_error_title),
                        description = stringResource(R.string.discover_error_description),
                        actionText = stringResource(R.string.action_retry),
                        onAction = onRetry,
                        modifier = Modifier.padding(vertical = Spacing.spacing4),
                    )
                }
                uiState.isEmpty -> item(key = "empty") {
                    ContentMessage(
                        title = stringResource(R.string.discover_empty_title),
                        description = stringResource(R.string.discover_empty_description),
                        modifier = Modifier.padding(vertical = Spacing.spacing4),
                    )
                }
                else -> categorySection(uiState.categories, contentWidth, onCategoryClick, onRetry)
            }
            item(key = "ai_generator") {
                AiGeneratorBanner(
                    title = stringResource(R.string.discover_ai_title),
                    description = stringResource(R.string.discover_ai_description),
                    onGenerateClick = onGenerateClick,
                    wide = contentWidth >= WideBannerMinWidth,
                )
            }
            if (!uiState.isError && !uiState.isEmpty) {
                collectionSections(uiState.collections, onCollectionClick, onRecipeClick, onRetry)
            }
        }
    }
}

private fun LazyListScope.categorySection(
    state: DiscoverSectionState<List<RecipeCategoryPreview>>,
    contentWidth: Dp,
    onCategoryClick: (RecipeCategory) -> Unit,
    onRetry: () -> Unit,
) {
    when (state) {
        DiscoverSectionState.Loading -> item(key = "categories_loading") {
            RecipeCategorySectionPlaceholder(contentWidth)
        }
        is DiscoverSectionState.Success -> item(key = "categories") {
            RecipeCategorySection(state.items, contentWidth, onCategoryClick)
        }
        // Nothing to show: the section is left out rather than shown empty.
        DiscoverSectionState.Empty -> Unit
        DiscoverSectionState.Error -> item(key = "categories_error") {
            SectionError(stringResource(R.string.discover_categories_error), onRetry)
        }
    }
}

private fun LazyListScope.collectionSections(
    state: DiscoverSectionState<List<CollectionPreview>>,
    onCollectionClick: (RecipeCollection) -> Unit,
    onRecipeClick: (String) -> Unit,
    onRetry: () -> Unit,
) {
    when (state) {
        DiscoverSectionState.Loading -> item(key = "collections_loading") { CuratedCollectionPlaceholder() }
        is DiscoverSectionState.Success -> items(state.items, key = { "collection_${it.collection.id}" }) { preview ->
            CuratedCollectionSection(
                preview = preview,
                onSeeAllClick = onCollectionClick,
                onRecipeClick = onRecipeClick,
            )
        }
        DiscoverSectionState.Empty -> Unit
        DiscoverSectionState.Error -> item(key = "collections_error") {
            SectionError(stringResource(R.string.discover_collections_error), onRetry)
        }
    }
}

/** Error for one section; the rest of Discover stays usable (F03 §6, §10). */
@Composable
private fun SectionError(title: String, onRetry: () -> Unit) {
    ContentMessage(
        title = title,
        description = stringResource(R.string.discover_error_description),
        actionText = stringResource(R.string.action_retry),
        onAction = onRetry,
    )
}
