package com.chefai.cooking.presentation.discover.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.chefai.cooking.R
import com.chefai.cooking.base.presentation.component.SectionTitle
import com.chefai.cooking.domain.model.recipe.RecipeCategory
import com.chefai.cooking.domain.model.recipe.RecipeCategoryPreview
import com.chefai.cooking.presentation.discover.labelRes
import com.chefai.cooking.ui.theme.ChefAiShapes
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing

const val DISCOVER_CATEGORIES_LOADING_TAG = "discover_categories_loading"

/**
 * Category grid (F03 §4.2): three per row on Compact widths, all six in one row when wider, so
 * items stay small on large windows instead of stretching (F03 §9).
 */
@Composable
fun RecipeCategorySection(
    categories: List<RecipeCategoryPreview>,
    contentWidth: Dp,
    onCategoryClick: (RecipeCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.spacing3), modifier = modifier) {
        SectionTitle(stringResource(R.string.discover_categories_title))
        CategoryRows(count = categories.size, columns = categoryColumns(contentWidth)) { index, itemModifier ->
            val preview = categories[index]
            RecipeCategoryItem(
                preview = preview,
                onClick = { onCategoryClick(preview.category) },
                modifier = itemModifier,
            )
        }
    }
}

/** One category: representative photo (chef-hat placeholder underneath) and its name. */
@Composable
fun RecipeCategoryItem(
    preview: RecipeCategoryPreview,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = ChefAiShapes.card,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(Dimensions.borderWidth, ChefAiTheme.extendedColors.border),
        modifier = modifier,
    ) {
        Column {
            CategoryImage(preview.imageUrl)
            Text(
                text = stringResource(preview.category.labelRes()),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.spacing2, vertical = Spacing.spacing3),
            )
        }
    }
}

@Composable
private fun CategoryImage(imageUrl: String?) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(CATEGORY_IMAGE_RATIO)
            .background(ChefAiTheme.extendedColors.accentContainer),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_chef_hat),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(Dimensions.iconLarge),
        )
        if (imageUrl != null) {
            // Decorative: the item is announced by the category name.
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/** Skeleton with the same grid and proportions as the loaded categories (F03 §10). */
@Composable
fun RecipeCategorySectionPlaceholder(
    contentWidth: Dp,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(R.string.discover_loading_categories)
    Column(
        verticalArrangement = Arrangement.spacedBy(Spacing.spacing3),
        modifier = modifier
            .testTag(DISCOVER_CATEGORIES_LOADING_TAG)
            .semantics(mergeDescendants = true) { contentDescription = description },
    ) {
        SectionTitle(stringResource(R.string.discover_categories_title))
        val fill = ChefAiTheme.extendedColors.border
        CategoryRows(count = RecipeCategory.entries.size, columns = categoryColumns(contentWidth)) { _, itemModifier ->
            Column(itemModifier.clip(ChefAiShapes.card).background(MaterialTheme.colorScheme.surface)) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(CATEGORY_IMAGE_RATIO)
                        .background(fill),
                )
                Box(
                    Modifier
                        .padding(Spacing.spacing3)
                        .fillMaxWidth()
                        .height(Dimensions.skeletonTextHeight)
                        .clip(ChefAiShapes.pill)
                        .background(fill),
                )
            }
        }
    }
}

/** Equal-width cells in rows of [columns]; a short last row keeps the same cell width. */
@Composable
private fun CategoryRows(
    count: Int,
    columns: Int,
    item: @Composable (index: Int, modifier: Modifier) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.spacing3)) {
        (0 until count).chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.spacing3)) {
                row.forEach { index -> item(index, Modifier.weight(1f)) }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

internal fun categoryColumns(contentWidth: Dp): Int = if (contentWidth < 560.dp) 3 else 6

private const val CATEGORY_IMAGE_RATIO = 1f
