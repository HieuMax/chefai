package com.chefai.cooking.base.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import coil3.compose.AsyncImage
import com.chefai.cooking.R
import com.chefai.cooking.domain.model.recipe.Recipe
import com.chefai.cooking.domain.model.recipe.RecipeDifficulty
import com.chefai.cooking.ui.theme.ChefAiShapes
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing

/**
 * Shared recipe card (COMPONENT_GUIDELINE §7): image, name and metadata. The whole card is one
 * button announced by the recipe name and metadata. A favorite action comes with F08.
 */
@Composable
fun RecipeCard(
    recipe: Recipe,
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
            RecipeImage(imageUrl = recipe.imageUrl)
            Column(
                verticalArrangement = Arrangement.spacedBy(Spacing.spacing1),
                modifier = Modifier.padding(Spacing.spacing3),
            ) {
                Text(
                    text = recipe.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    // Two lines reserved so cards in one row keep the same height.
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                RecipeMetadata(
                    preparationTimeMinutes = recipe.preparationTimeMinutes,
                    difficulty = recipe.difficulty,
                )
            }
        }
    }
}

/**
 * Cooking time and difficulty (COMPONENT_GUIDELINE §7 RecipeMetadata). Missing values are left out;
 * with neither, an empty line keeps the card height stable.
 */
@Composable
fun RecipeMetadata(
    preparationTimeMinutes: Int?,
    difficulty: RecipeDifficulty?,
    modifier: Modifier = Modifier,
) {
    val parts = listOfNotNull(
        preparationTimeMinutes?.let { stringResource(R.string.recipe_time_minutes, it) },
        difficulty?.let { stringResource(it.labelRes()) },
    )
    Text(
        text = parts.joinToString(separator = " · "),
        style = MaterialTheme.typography.labelMedium,
        color = ChefAiTheme.extendedColors.textSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

fun RecipeDifficulty.labelRes(): Int = when (this) {
    RecipeDifficulty.EASY -> R.string.recipe_difficulty_easy
    RecipeDifficulty.MEDIUM -> R.string.recipe_difficulty_medium
    RecipeDifficulty.HARD -> R.string.recipe_difficulty_hard
}

/**
 * Fixed-ratio recipe photo. The chef-hat placeholder sits underneath and stays visible while
 * loading, on error and when there is no image, so the layout never shifts (UI_SPEC §12).
 */
@Composable
private fun RecipeImage(imageUrl: String?) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(Dimensions.recipeImageAspectRatio)
            .background(ChefAiTheme.extendedColors.accentContainer),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_chef_hat),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(Dimensions.iconLarge),
        )
        if (imageUrl != null) {
            // Decorative: the card is announced by the recipe name.
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/** Loading skeleton with the same shape and proportions as [RecipeCard]. */
@Composable
fun RecipeCardPlaceholder(modifier: Modifier = Modifier) {
    val fill = ChefAiTheme.extendedColors.border
    Surface(
        shape = ChefAiShapes.card,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(Dimensions.borderWidth, fill),
        modifier = modifier.clearAndSetSemantics { },
    ) {
        Column {
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(Dimensions.recipeImageAspectRatio)
                    .background(fill),
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(Spacing.spacing2),
                modifier = Modifier.padding(Spacing.spacing3),
            ) {
                SkeletonLine(Modifier.fillMaxWidth(0.8f))
                SkeletonLine(Modifier.fillMaxWidth(0.5f))
            }
        }
    }
}

@Composable
private fun SkeletonLine(modifier: Modifier) {
    Box(
        modifier
            .height(Dimensions.skeletonTextHeight)
            .clip(ChefAiShapes.pill)
            .background(ChefAiTheme.extendedColors.border),
    )
}
