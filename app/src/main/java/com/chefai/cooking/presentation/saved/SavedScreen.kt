package com.chefai.cooking.presentation.saved

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chefai.cooking.R
import com.chefai.cooking.base.presentation.component.AdaptiveLayout
import com.chefai.cooking.base.presentation.component.ContentMessage
import com.chefai.cooking.base.presentation.component.LoadingContent
import com.chefai.cooking.base.presentation.component.RecipeCard
import com.chefai.cooking.base.presentation.component.ScreenScaffold
import com.chefai.cooking.base.presentation.component.recipeGridColumns
import com.chefai.cooking.ui.theme.Spacing

@Composable
fun SavedScreen(viewModel: SavedViewModel, onRecipeClick: (String) -> Unit, onExplore: () -> Unit) {
    val recipes by viewModel.recipes.collectAsStateWithLifecycle()
    ScreenScaffold(title = stringResource(R.string.nav_saved)) {
        val saved = recipes
        when {
            saved == null -> LoadingContent(stringResource(R.string.browse_loading))
            saved.isEmpty() -> ContentMessage(
                title = stringResource(R.string.saved_empty_title),
                description = stringResource(R.string.saved_empty_description),
                actionText = stringResource(R.string.saved_explore),
                onAction = onExplore,
                modifier = Modifier.padding(Spacing.spacing8),
            )
            else -> AdaptiveLayout(Modifier.weight(1f)) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(recipeGridColumns(maxWidth)),
                    contentPadding = PaddingValues(Spacing.spacing4),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.spacing4),
                    verticalArrangement = Arrangement.spacedBy(Spacing.spacing4),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(saved, key = { it.id }) { recipe ->
                        RecipeCard(recipe = recipe, onClick = { onRecipeClick(recipe.id) })
                    }
                }
            }
        }
    }
}
