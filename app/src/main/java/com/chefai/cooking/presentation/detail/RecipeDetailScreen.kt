package com.chefai.cooking.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chefai.cooking.R
import com.chefai.cooking.base.presentation.component.AdaptiveLayout
import com.chefai.cooking.base.presentation.component.ContentMessage
import com.chefai.cooking.base.presentation.component.ErrorText
import com.chefai.cooking.base.presentation.component.LoadingContent
import com.chefai.cooking.base.presentation.component.PrimaryButton
import com.chefai.cooking.base.presentation.component.RecipeImage
import com.chefai.cooking.base.presentation.component.ScreenScaffold
import com.chefai.cooking.base.presentation.component.SecondaryButton
import com.chefai.cooking.base.presentation.component.SectionTitle
import com.chefai.cooking.base.presentation.component.labelRes
import com.chefai.cooking.base.presentation.component.messageRes
import com.chefai.cooking.domain.model.recipe.RecipeDetails
import com.chefai.cooking.domain.model.recipe.RecipeIngredient
import com.chefai.cooking.ui.theme.ChefAiShapes
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing

/** Recipe Detail (F05); also the result screen for AI recipes (F09), which adds a label and "generate another". */
@Composable
fun RecipeDetailScreen(
    viewModel: RecipeDetailViewModel,
    onBack: () -> Unit,
    onStartCooking: () -> Unit,
    onAskAssistant: () -> Unit,
    onGenerateAnother: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val details = (uiState.content as? RecipeDetailContent.Success)?.details

    ScreenScaffold(
        title = stringResource(if (details?.isAiGenerated == true) R.string.detail_ai_title else R.string.detail_title),
        onBack = onBack,
        actions = {
            if (details != null) {
                IconButton(onClick = { viewModel.onEvent(RecipeDetailEvent.ToggleFavorite) }) {
                    Icon(
                        painter = painterResource(
                            if (uiState.isFavorite) R.drawable.ic_saved_filled else R.drawable.ic_saved,
                        ),
                        contentDescription = stringResource(
                            if (uiState.isFavorite) R.string.detail_unsave else R.string.detail_save,
                        ),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(Dimensions.iconStandard),
                    )
                }
            }
        },
    ) {
        when (val content = uiState.content) {
            RecipeDetailContent.Loading -> LoadingContent(stringResource(R.string.detail_loading))
            is RecipeDetailContent.Error -> ContentMessage(
                title = stringResource(R.string.detail_error_title),
                description = stringResource(content.kind.messageRes()),
                actionText = stringResource(R.string.action_retry),
                onAction = { viewModel.onEvent(RecipeDetailEvent.Retry) },
                modifier = Modifier.padding(Spacing.spacing8),
            )
            is RecipeDetailContent.Success -> {
                RecipeBody(
                    details = content.details,
                    favoriteFailed = uiState.favoriteFailed,
                    onAskAssistant = onAskAssistant,
                    onGenerateAnother = onGenerateAnother,
                    modifier = Modifier.weight(1f),
                )
                PrimaryButton(
                    text = stringResource(R.string.detail_start_cooking),
                    onClick = onStartCooking,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .widthIn(max = Dimensions.contentMaxWidth)
                        .fillMaxWidth()
                        .padding(Spacing.spacing4),
                )
            }
        }
    }
}

@Composable
private fun RecipeBody(
    details: RecipeDetails,
    favoriteFailed: Boolean,
    onAskAssistant: () -> Unit,
    onGenerateAnother: () -> Unit,
    modifier: Modifier,
) {
    val overview: @Composable ColumnScope.() -> Unit = {
        Overview(details)
        if (favoriteFailed) ErrorText(stringResource(R.string.detail_save_error))
        SecondaryButton(
            text = stringResource(R.string.detail_ask_assistant),
            onClick = onAskAssistant,
            modifier = Modifier.fillMaxWidth(),
        )
        if (details.isAiGenerated) {
            SecondaryButton(
                text = stringResource(R.string.detail_generate_another),
                onClick = onGenerateAnother,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        SectionTitle(stringResource(R.string.detail_ingredients))
        IngredientList(details.ingredients)
    }
    val instructions: @Composable ColumnScope.() -> Unit = {
        SectionTitle(stringResource(R.string.detail_instructions))
        details.steps.forEachIndexed { index, step -> InstructionStep(index + 1, step) }
    }

    AdaptiveLayout(modifier.fillMaxWidth()) { info ->
        if (info.useTwoPane) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.spacing6),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = Dimensions.twoPaneMaxWidth)
                    .padding(horizontal = Spacing.spacing6),
            ) {
                Pane(Modifier.weight(1f), overview)
                Pane(Modifier.weight(1f), instructions)
            }
        } else {
            Pane(
                Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = Dimensions.contentMaxWidth)
                    .padding(horizontal = Spacing.spacing4),
            ) {
                overview()
                instructions()
            }
        }
    }
}

@Composable
private fun Pane(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(Spacing.spacing4),
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = Spacing.spacing2),
        content = content,
    )
}

@Composable
private fun Overview(details: RecipeDetails) {
    val recipe = details.recipe
    // An AI recipe has no photo; a large empty placeholder would only push the content down.
    if (recipe.imageUrl != null) RecipeImage(recipe.imageUrl, Modifier.clip(ChefAiShapes.card))
    if (details.isAiGenerated) {
        Text(
            text = stringResource(R.string.detail_ai_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .clip(ChefAiShapes.chip)
                .background(ChefAiTheme.extendedColors.accentContainer)
                .padding(horizontal = Spacing.spacing3, vertical = Spacing.spacing2),
        )
    }
    Text(recipe.name, style = MaterialTheme.typography.headlineMedium)
    val metadata = listOfNotNull(
        recipe.preparationTimeMinutes?.let { stringResource(R.string.recipe_time_minutes, it) },
        recipe.difficulty?.let { stringResource(it.labelRes()) },
        details.servings?.let { pluralStringResource(R.plurals.detail_servings, it, it) },
        details.cuisine,
    )
    if (metadata.isNotEmpty()) {
        Text(
            text = metadata.joinToString(" · "),
            style = MaterialTheme.typography.bodyMedium,
            color = ChefAiTheme.extendedColors.textSecondary,
        )
    }
    details.description?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
}

/** Shared with Cooking Mode's ingredient sheet. */
@Composable
fun IngredientList(ingredients: List<RecipeIngredient>, modifier: Modifier = Modifier) {
    Column(modifier) {
        ingredients.forEachIndexed { index, ingredient ->
            if (index > 0) HorizontalDivider(color = ChefAiTheme.extendedColors.border)
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.spacing4),
                modifier = Modifier.padding(vertical = Spacing.spacing3),
            ) {
                Text(ingredient.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                ingredient.quantity?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyLarge,
                        color = ChefAiTheme.extendedColors.textSecondary,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
            }
        }
    }
}

@Composable
private fun InstructionStep(number: Int, text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.spacing3)) {
        Text(
            text = "$number",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = ChefAiTheme.extendedColors.success,
            modifier = Modifier.widthIn(min = Spacing.spacing6),
        )
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}
