package com.chefai.cooking.presentation.cooking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chefai.cooking.R
import com.chefai.cooking.base.presentation.component.ChefAiTextButton
import com.chefai.cooking.base.presentation.component.ContentMessage
import com.chefai.cooking.base.presentation.component.LoadingContent
import com.chefai.cooking.base.presentation.component.PrimaryButton
import com.chefai.cooking.base.presentation.component.ScreenScaffold
import com.chefai.cooking.base.presentation.component.SecondaryButton
import com.chefai.cooking.base.presentation.component.SectionTitle
import com.chefai.cooking.base.presentation.component.messageRes
import com.chefai.cooking.domain.model.recipe.RecipeDetails
import com.chefai.cooking.presentation.detail.IngredientList
import com.chefai.cooking.presentation.detail.RecipeDetailContent
import com.chefai.cooking.presentation.detail.RecipeDetailEvent
import com.chefai.cooking.presentation.detail.RecipeDetailViewModel
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing
import kotlinx.coroutines.launch

/** Cooking Mode (F06): one step at a time, with the screen kept on. No ads or upsells appear here. */
@Composable
fun CookingModeScreen(
    viewModel: RecipeDetailViewModel,
    onExit: () -> Unit,
    onAskAssistant: (step: Int) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    when (val content = uiState.content) {
        RecipeDetailContent.Loading -> LoadingContent(stringResource(R.string.detail_loading))
        is RecipeDetailContent.Error -> ScreenScaffold(stringResource(R.string.cooking_title), onBack = onExit) {
            ContentMessage(
                title = stringResource(R.string.detail_error_title),
                description = stringResource(content.kind.messageRes()),
                actionText = stringResource(R.string.action_retry),
                onAction = { viewModel.onEvent(RecipeDetailEvent.Retry) },
                modifier = Modifier.padding(Spacing.spacing8),
            )
        }
        is RecipeDetailContent.Success -> CookingSteps(
            details = content.details,
            onExit = onExit,
            onCompleted = { viewModel.onEvent(RecipeDetailEvent.CookingCompleted) },
            onAskAssistant = onAskAssistant,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CookingSteps(
    details: RecipeDetails,
    onExit: () -> Unit,
    onCompleted: () -> Unit,
    onAskAssistant: (step: Int) -> Unit,
) {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    val pagerState = rememberPagerState { details.steps.size }
    val scope = rememberCoroutineScope()
    var showIngredients by rememberSaveable { mutableStateOf(false) }
    var isDone by rememberSaveable { mutableStateOf(false) }

    if (isDone) {
        CompletedContent(onExit)
        return
    }

    val step = pagerState.currentPage + 1
    ScreenScaffold(
        title = details.recipe.name,
        onBack = onExit,
        actions = {
            ChefAiTextButton(stringResource(R.string.detail_ingredients), onClick = { showIngredients = true })
        },
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(Spacing.spacing2),
            modifier = Modifier.padding(horizontal = Spacing.spacing4),
        ) {
            Text(
                text = stringResource(R.string.cooking_step, step, details.steps.size),
                style = MaterialTheme.typography.titleSmall,
                color = ChefAiTheme.extendedColors.textSecondary,
            )
            LinearProgressIndicator(
                progress = { step.toFloat() / details.steps.size },
                color = ChefAiTheme.extendedColors.success,
                trackColor = ChefAiTheme.extendedColors.border,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
            Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize()) {
                Text(
                    text = details.steps[page],
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier
                        .widthIn(max = Dimensions.contentMaxWidth)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(Spacing.spacing6),
                )
            }
        }
        ChefAiTextButton(
            text = stringResource(R.string.detail_ask_assistant),
            onClick = { onAskAssistant(step) },
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.spacing3),
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .widthIn(max = Dimensions.contentMaxWidth)
                .padding(Spacing.spacing4),
        ) {
            SecondaryButton(
                text = stringResource(R.string.cooking_previous),
                onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) } },
                enabled = pagerState.currentPage > 0,
                modifier = Modifier.weight(1f),
            )
            val isLast = step == details.steps.size
            PrimaryButton(
                text = stringResource(if (isLast) R.string.cooking_finish else R.string.cooking_next),
                onClick = {
                    if (isLast) {
                        isDone = true
                        onCompleted()
                    } else {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }
                },
                modifier = Modifier.weight(1f),
            )
        }
    }

    if (showIngredients) {
        ModalBottomSheet(
            onDismissRequest = { showIngredients = false },
            containerColor = MaterialTheme.colorScheme.background,
        ) {
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.spacing6)
                    .padding(bottom = Spacing.spacing6),
            ) {
                SectionTitle(stringResource(R.string.detail_ingredients))
                IngredientList(details.ingredients)
            }
        }
    }
}

@Composable
private fun CompletedContent(onExit: () -> Unit) {
    ScreenScaffold(title = "", onBack = onExit) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.spacing4, Alignment.CenterVertically),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(Spacing.spacing6),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_success_check),
                contentDescription = null,
                tint = ChefAiTheme.extendedColors.success,
                modifier = Modifier.size(Dimensions.illustrationIcon),
            )
            Text(stringResource(R.string.cooking_done_title), style = MaterialTheme.typography.headlineMedium)
            Text(
                text = stringResource(R.string.cooking_done_description),
                style = MaterialTheme.typography.bodyLarge,
                color = ChefAiTheme.extendedColors.textSecondary,
                textAlign = TextAlign.Center,
            )
            PrimaryButton(text = stringResource(R.string.cooking_back_to_recipe), onClick = onExit)
        }
    }
}
