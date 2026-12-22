package com.chefai.cooking.presentation.discover.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.chefai.cooking.R
import com.chefai.cooking.base.presentation.component.RecipeCard
import com.chefai.cooking.base.presentation.component.RecipeCardPlaceholder
import com.chefai.cooking.base.presentation.component.SectionTitle
import com.chefai.cooking.domain.model.discover.CollectionPreview
import com.chefai.cooking.domain.model.discover.RecipeCollection
import com.chefai.cooking.presentation.discover.description
import com.chefai.cooking.presentation.discover.titleRes
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing

const val DISCOVER_COLLECTIONS_LOADING_TAG = "discover_collections_loading"

/** Tag of a collection's carousel, for scrolling to its cards in tests. */
fun collectionRowTag(collection: RecipeCollection) = "discover_collection_${collection.id}"

/**
 * One curated collection (F03 §4.3): title, description, See all, and a carousel of preview
 * recipe cards. Empty collections never reach the UI (GetDiscoverCollections drops them).
 */
@Composable
fun CuratedCollectionSection(
    preview: CollectionPreview,
    onSeeAllClick: (RecipeCollection) -> Unit,
    onRecipeClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.spacing3), modifier = modifier) {
        val title = stringResource(preview.collection.titleRes())
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.spacing1)) {
                SectionTitle(title)
                Text(
                    text = preview.collection.description(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ChefAiTheme.extendedColors.textSecondary,
                )
            }
            val seeAllDescription = stringResource(R.string.discover_see_all_description, title)
            TextButton(
                onClick = { onSeeAllClick(preview.collection) },
                modifier = Modifier
                    .heightIn(min = Dimensions.minTouchTarget)
                    .semantics { contentDescription = seeAllDescription },
            ) {
                Text(stringResource(R.string.discover_see_all), style = MaterialTheme.typography.labelLarge)
            }
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.spacing4),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(collectionRowTag(preview.collection)),
        ) {
            items(preview.recipes, key = { it.id }) { recipe ->
                RecipeCard(
                    recipe = recipe,
                    onClick = { onRecipeClick(recipe.id) },
                    modifier = Modifier.width(Dimensions.collectionRecipeCardWidth),
                )
            }
        }
    }
}

/** Skeleton for one collection, with the same layout as the loaded carousel (F03 §10). */
@Composable
fun CuratedCollectionPlaceholder(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.discover_loading_collections)
    Column(
        verticalArrangement = Arrangement.spacedBy(Spacing.spacing3),
        modifier = modifier
            .testTag(DISCOVER_COLLECTIONS_LOADING_TAG)
            .semantics(mergeDescendants = true) { contentDescription = description },
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.spacing4),
            // Unbounded width so the fixed-width skeletons keep their size; overflow is clipped.
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState(), enabled = false),
        ) {
            repeat(PLACEHOLDER_CARD_COUNT) {
                RecipeCardPlaceholder(Modifier.width(Dimensions.collectionRecipeCardWidth))
            }
        }
    }
}

private const val PLACEHOLDER_CARD_COUNT = 6
