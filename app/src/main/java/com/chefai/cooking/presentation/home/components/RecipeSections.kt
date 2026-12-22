package com.chefai.cooking.presentation.home.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.chefai.cooking.R
import com.chefai.cooking.base.presentation.component.PrimaryButton
import com.chefai.cooking.base.presentation.component.RecipeCard
import com.chefai.cooking.base.presentation.component.RecipeCardPlaceholder
import com.chefai.cooking.domain.model.recipe.Recipe
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing

const val FEATURED_ROW_TAG = "home_featured_row"
const val HOME_LOADING_TAG = "home_loading"

@Composable
fun HomeSectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier.semantics { heading() },
    )
}

/** Featured recipes as a horizontal carousel at every width (F02 §4.4). */
@Composable
fun FeaturedRecipeSection(
    recipes: List<Recipe>,
    onRecipeClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.spacing3), modifier = modifier) {
        HomeSectionTitle(stringResource(R.string.home_featured_title))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.spacing4),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(FEATURED_ROW_TAG),
        ) {
            items(recipes, key = { it.id }) { recipe ->
                RecipeCard(
                    recipe = recipe,
                    onClick = { onRecipeClick(recipe.id) },
                    modifier = Modifier.width(Dimensions.featuredRecipeCardWidth),
                )
            }
        }
    }
}

/**
 * "Recommended for You" as grid cells of the enclosing LazyVerticalGrid (F02 §4.5), so the column
 * count follows the available width. With no matches a short explanation replaces the cards.
 */
fun LazyGridScope.recommendedRecipeSection(
    recipes: List<Recipe>,
    onRecipeClick: (String) -> Unit,
) {
    item(key = "recommended_title", span = { GridItemSpan(maxLineSpan) }, contentType = "title") {
        HomeSectionTitle(stringResource(R.string.home_recommended_title))
    }
    if (recipes.isEmpty()) {
        item(key = "recommended_none", span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = stringResource(R.string.home_recommended_none),
                style = MaterialTheme.typography.bodyMedium,
                color = ChefAiTheme.extendedColors.textSecondary,
            )
        }
    } else {
        items(recipes, key = { "recommended_${it.id}" }, contentType = { "recipe" }) { recipe ->
            RecipeCard(recipe = recipe, onClick = { onRecipeClick(recipe.id) })
        }
    }
}

/**
 * Skeleton for both sections, in the same places and proportions as the loaded content so the
 * screen does not jump when recipes arrive (F02 §10).
 */
fun LazyGridScope.homeLoadingSection(columns: Int) {
    item(key = "loading_featured", span = { GridItemSpan(maxLineSpan) }) {
        val description = stringResource(R.string.home_loading)
        Column(
            verticalArrangement = Arrangement.spacedBy(Spacing.spacing3),
            modifier = Modifier
                .testTag(HOME_LOADING_TAG)
                .semantics(mergeDescendants = true) { contentDescription = description },
        ) {
            HomeSectionTitle(stringResource(R.string.home_featured_title))
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.spacing4),
                // Unbounded width so the fixed-width skeletons keep their size; overflow is clipped.
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState(), enabled = false),
            ) {
                repeat(FEATURED_SKELETON_COUNT) {
                    RecipeCardPlaceholder(Modifier.width(Dimensions.featuredRecipeCardWidth))
                }
            }
        }
    }
    item(key = "loading_recommended_title", span = { GridItemSpan(maxLineSpan) }) {
        HomeSectionTitle(stringResource(R.string.home_recommended_title))
    }
    items(count = columns * 2, key = { "loading_recommended_$it" }) {
        RecipeCardPlaceholder()
    }
}

/** Friendly full-width message for the Empty and Error states, with an optional action. */
@Composable
fun HomeMessage(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.spacing2),
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = ChefAiTheme.extendedColors.textSecondary,
            textAlign = TextAlign.Center,
        )
        if (actionText != null && onAction != null) {
            PrimaryButton(text = actionText, onClick = onAction)
        }
    }
}

private const val FEATURED_SKELETON_COUNT = 4
