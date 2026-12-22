package com.chefai.cooking.presentation.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chefai.cooking.R
import com.chefai.cooking.base.presentation.component.AdaptiveLayout
import com.chefai.cooking.base.presentation.component.ChefAiTextButton
import com.chefai.cooking.base.presentation.component.ChoiceChips
import com.chefai.cooking.base.presentation.component.ContentMessage
import com.chefai.cooking.base.presentation.component.RecipeCard
import com.chefai.cooking.base.presentation.component.ScreenScaffold
import com.chefai.cooking.base.presentation.component.labelRes
import com.chefai.cooking.base.presentation.component.recipeGridColumns
import com.chefai.cooking.domain.model.onboarding.DietaryPreference
import com.chefai.cooking.domain.model.recipe.RecipeDifficulty
import com.chefai.cooking.domain.model.recipe.RecipeFilters
import com.chefai.cooking.presentation.base.IBaseEvent
import com.chefai.cooking.presentation.onboarding.components.resources
import com.chefai.cooking.ui.theme.ChefAiShapes
import com.chefai.cooking.ui.theme.Spacing

private val TIME_OPTIONS = listOf(15, 30, 60)

@Composable
fun SearchScreen(viewModel: SearchViewModel, onBack: () -> Unit, onRecipeClick: (String) -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showFilters by rememberSaveable { mutableStateOf(false) }

    ScreenScaffold(
        title = stringResource(R.string.search_title),
        onBack = onBack,
        actions = {
            ChefAiTextButton(
                text = stringResource(if (showFilters) R.string.search_hide_filters else R.string.search_show_filters),
                onClick = { showFilters = !showFilters },
            )
        },
    ) {
        SearchField(
            query = uiState.query,
            onQueryChange = { viewModel.onEvent(SearchEvent.QueryChanged(it)) },
            modifier = Modifier.padding(horizontal = Spacing.spacing4),
        )
        AdaptiveLayout(Modifier.weight(1f)) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(recipeGridColumns(maxWidth)),
                contentPadding = PaddingValues(Spacing.spacing4),
                horizontalArrangement = Arrangement.spacedBy(Spacing.spacing4),
                verticalArrangement = Arrangement.spacedBy(Spacing.spacing4),
                modifier = Modifier.fillMaxSize(),
            ) {
                if (showFilters) {
                    item(key = "filters", span = { GridItemSpan(maxLineSpan) }) {
                        Filters(uiState.filters, viewModel::onEvent)
                    }
                }
                val results = uiState.results.orEmpty()
                items(results, key = { it.id }) { recipe ->
                    RecipeCard(recipe = recipe, onClick = { onRecipeClick(recipe.id) })
                }
                if (uiState.hasError) {
                    item(key = "error", span = { GridItemSpan(maxLineSpan) }) {
                        ContentMessage(
                            title = stringResource(R.string.browse_error_title),
                            description = stringResource(R.string.browse_error_description),
                            actionText = stringResource(R.string.action_retry),
                            onAction = { viewModel.onEvent(SearchEvent.Retry) },
                        )
                    }
                } else if (uiState.results?.isEmpty() == true) {
                    item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
                        ContentMessage(
                            title = stringResource(R.string.search_empty_title),
                            description = stringResource(R.string.search_empty_description),
                            actionText = stringResource(R.string.search_clear_filters)
                                .takeIf { uiState.filters.isActive },
                            onAction = { viewModel.onEvent(SearchEvent.FiltersChanged(RecipeFilters())) },
                            modifier = Modifier.padding(top = Spacing.spacing8),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit, modifier: Modifier) {
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    // Only the first time: Back from a recipe must not bring the keyboard up again.
    var focused by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!focused) focusRequester.requestFocus()
        focused = true
    }
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(stringResource(R.string.search_placeholder)) },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(painterResource(R.drawable.ic_close), stringResource(R.string.search_clear))
                }
            }
        } else {
            null
        },
        singleLine = true,
        shape = ChefAiShapes.input,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        // Results are already live; Search only closes the keyboard.
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(focusRequester),
    )
}

@Composable
private fun Filters(filters: RecipeFilters, onEvent: (IBaseEvent) -> Unit) {
    fun update(new: RecipeFilters) = onEvent(SearchEvent.FiltersChanged(new))
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.spacing3)) {
        ChoiceChips(
            title = stringResource(R.string.filter_time),
            options = TIME_OPTIONS,
            isSelected = { it == filters.maxMinutes },
            onClick = { update(filters.copy(maxMinutes = it.takeIf { it != filters.maxMinutes })) },
            label = { stringResource(R.string.filter_max_minutes, it) },
        )
        ChoiceChips(
            title = stringResource(R.string.filter_difficulty),
            options = RecipeDifficulty.entries,
            isSelected = { it == filters.difficulty },
            onClick = { update(filters.copy(difficulty = it.takeIf { it != filters.difficulty })) },
            label = { stringResource(it.labelRes()) },
        )
        ChoiceChips(
            title = stringResource(R.string.filter_diet),
            options = DietaryPreference.entries - DietaryPreference.NO_RESTRICTIONS,
            isSelected = { it in filters.diets },
            onClick = { update(filters.copy(diets = if (it in filters.diets) filters.diets - it else filters.diets + it)) },
            label = { stringResource(it.resources.label) },
        )
        if (filters.isActive) {
            ChefAiTextButton(text = stringResource(R.string.search_clear_filters), onClick = { update(RecipeFilters()) })
        }
    }
}
