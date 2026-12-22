package com.chefai.cooking.presentation.generator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chefai.cooking.R
import com.chefai.cooking.base.presentation.component.ChefAiTextButton
import com.chefai.cooking.base.presentation.component.ChoiceChips
import com.chefai.cooking.base.presentation.component.ErrorText
import com.chefai.cooking.base.presentation.component.FormColumn
import com.chefai.cooking.base.presentation.component.IngredientChips
import com.chefai.cooking.base.presentation.component.PrimaryButton
import com.chefai.cooking.base.presentation.component.ScreenScaffold
import com.chefai.cooking.base.presentation.component.SecondaryButton
import com.chefai.cooking.base.presentation.component.labelRes
import com.chefai.cooking.base.presentation.component.messageRes
import com.chefai.cooking.domain.model.ai.RecipeGenerationRequest
import com.chefai.cooking.domain.model.common.AppErrorKind
import com.chefai.cooking.domain.model.onboarding.DietaryPreference
import com.chefai.cooking.domain.model.onboarding.PreferenceSelectionRules
import com.chefai.cooking.domain.model.recipe.RecipeDifficulty
import com.chefai.cooking.presentation.base.IBaseEvent
import com.chefai.cooking.presentation.credits.CreditsBar
import com.chefai.cooking.presentation.onboarding.components.resources
import com.chefai.cooking.ui.theme.ChefAiShapes
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing

private val TIME_OPTIONS = listOf(15, 30, 60)

/** Sent to the AI as text, so the names are also what the user reads. */
private val CUISINES = listOf("Vietnamese", "Italian", "Japanese", "Indian", "Mexican", "Mediterranean")

@Composable
fun RecipeGeneratorScreen(
    viewModel: RecipeGeneratorViewModel,
    scannedIngredients: List<String>?,
    onScannedIngredientsUsed: () -> Unit,
    onBack: () -> Unit,
    onScan: () -> Unit,
    onGenerated: (recipeId: String) -> Unit,
    onUpgrade: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(scannedIngredients) {
        if (scannedIngredients != null) {
            viewModel.onEvent(RecipeGeneratorEvent.IngredientsScanned(scannedIngredients))
            onScannedIngredientsUsed()
        }
    }

    ScreenScaffold(title = stringResource(R.string.generator_title), onBack = onBack) {
        FormColumn {
            CreditsBar(
                quotaExhausted = uiState.error == AppErrorKind.QUOTA_EXHAUSTED,
                onOfferDismissed = { viewModel.onEvent(RecipeGeneratorEvent.ErrorShown) },
                onUpgrade = onUpgrade,
            )
            IngredientSection(uiState, viewModel::onEvent, onScan)
            PreferenceSection(uiState.request, enabled = !uiState.isGenerating) {
                viewModel.onEvent(RecipeGeneratorEvent.RequestChanged(it))
            }
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(Spacing.spacing2),
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .widthIn(max = Dimensions.contentMaxWidth)
                .padding(Spacing.spacing4),
        ) {
            uiState.error?.takeIf { it != AppErrorKind.QUOTA_EXHAUSTED }?.let {
                ErrorText(stringResource(it.messageRes()))
            }
            if (uiState.isGenerating) {
                Text(stringResource(R.string.generator_generating), style = MaterialTheme.typography.bodyMedium)
            }
            PrimaryButton(
                text = stringResource(R.string.ai_generator_cta),
                onClick = { viewModel.onEvent(RecipeGeneratorEvent.Generate(onGenerated)) },
                enabled = uiState.canGenerate,
                isLoading = uiState.isGenerating,
                loadingDescription = stringResource(R.string.generator_generating),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun IngredientSection(uiState: RecipeGeneratorState, onEvent: (IBaseEvent) -> Unit, onScan: () -> Unit) {
    val enabled = !uiState.isGenerating
    Text(stringResource(R.string.generator_ingredients_title), style = MaterialTheme.typography.titleMedium)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.spacing2),
    ) {
        OutlinedTextField(
            value = uiState.ingredientInput,
            onValueChange = { onEvent(RecipeGeneratorEvent.IngredientInputChanged(it)) },
            placeholder = { Text(stringResource(R.string.generator_ingredients_hint)) },
            singleLine = true,
            enabled = enabled,
            shape = ChefAiShapes.input,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            // Keeps the keyboard open so several ingredients can be entered in a row.
            keyboardActions = KeyboardActions(onDone = { onEvent(RecipeGeneratorEvent.AddIngredient) }),
            modifier = Modifier.weight(1f),
        )
        ChefAiTextButton(
            text = stringResource(R.string.action_add),
            onClick = { onEvent(RecipeGeneratorEvent.AddIngredient) },
            enabled = enabled && uiState.ingredientInput.isNotBlank(),
        )
    }
    IngredientChips(
        names = uiState.request.ingredients,
        onRemove = { onEvent(RecipeGeneratorEvent.RemoveIngredient(it)) },
        enabled = enabled,
    )
    SecondaryButton(
        text = stringResource(R.string.generator_scan),
        onClick = onScan,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun PreferenceSection(
    request: RecipeGenerationRequest,
    enabled: Boolean,
    onChange: (RecipeGenerationRequest) -> Unit,
) {
    ChoiceChips(
        title = stringResource(R.string.filter_diet),
        options = DietaryPreference.entries,
        isSelected = { it in request.diets },
        onClick = { onChange(request.copy(diets = PreferenceSelectionRules.toggleDietary(request.diets, it))) },
        label = { stringResource(it.resources.label) },
        enabled = enabled,
    )
    ChoiceChips(
        title = stringResource(R.string.generator_cuisine),
        options = CUISINES,
        isSelected = { it == request.cuisine },
        onClick = { onChange(request.copy(cuisine = it.takeIf { it != request.cuisine })) },
        label = { it },
        enabled = enabled,
    )
    ChoiceChips(
        title = stringResource(R.string.filter_time),
        options = TIME_OPTIONS,
        isSelected = { it == request.maxMinutes },
        onClick = { onChange(request.copy(maxMinutes = it.takeIf { it != request.maxMinutes })) },
        label = { stringResource(R.string.filter_max_minutes, it) },
        enabled = enabled,
    )
    ChoiceChips(
        title = stringResource(R.string.filter_difficulty),
        options = RecipeDifficulty.entries,
        isSelected = { it == request.difficulty },
        onClick = { onChange(request.copy(difficulty = it.takeIf { it != request.difficulty })) },
        label = { stringResource(it.labelRes()) },
        enabled = enabled,
    )
    ChoiceChips(
        title = stringResource(R.string.generator_servings),
        options = listOf(1, 2, 4, 6),
        isSelected = { it == request.servings },
        onClick = { onChange(request.copy(servings = it)) },
        label = { it.toString() },
        enabled = enabled,
    )
    OutlinedTextField(
        value = request.instructions.orEmpty(),
        onValueChange = {
            onChange(request.copy(instructions = it.take(RecipeGenerationRequest.MAX_INSTRUCTIONS_LENGTH)))
        },
        label = { Text(stringResource(R.string.generator_instructions)) },
        enabled = enabled,
        shape = ChefAiShapes.input,
        minLines = 2,
        modifier = Modifier.fillMaxWidth(),
    )
}
