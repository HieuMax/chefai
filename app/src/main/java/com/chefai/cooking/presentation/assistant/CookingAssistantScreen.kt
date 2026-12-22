package com.chefai.cooking.presentation.assistant

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chefai.cooking.R
import com.chefai.cooking.base.presentation.component.ChefAiTextButton
import com.chefai.cooking.base.presentation.component.ContentMessage
import com.chefai.cooking.base.presentation.component.ErrorText
import com.chefai.cooking.base.presentation.component.ScreenScaffold
import com.chefai.cooking.base.presentation.component.messageRes
import com.chefai.cooking.domain.model.ai.ChatMessage
import com.chefai.cooking.domain.model.common.AppErrorKind
import com.chefai.cooking.presentation.base.IBaseEvent
import com.chefai.cooking.presentation.credits.CreditsBar
import com.chefai.cooking.ui.theme.ChefAiShapes
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing

@Composable
fun CookingAssistantScreen(viewModel: CookingAssistantViewModel, onBack: () -> Unit, onUpgrade: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // The unanswered question stays in the chat; only the offer sheet is dismissed.
    var offerDismissed by rememberSaveable(uiState.error, uiState.isAnswering) { mutableStateOf(false) }

    ScreenScaffold(title = stringResource(R.string.assistant_title), onBack = onBack) {
        Column(
            modifier = Modifier
                .weight(1f)
                .align(Alignment.CenterHorizontally)
                .widthIn(max = Dimensions.contentMaxWidth)
                .fillMaxWidth(),
        ) {
            CreditsBar(
                quotaExhausted = uiState.error == AppErrorKind.QUOTA_EXHAUSTED && !offerDismissed,
                onOfferDismissed = { offerDismissed = true },
                onUpgrade = onUpgrade,
                modifier = Modifier.padding(horizontal = Spacing.spacing4),
            )
            Conversation(uiState, viewModel::onEvent, Modifier.weight(1f))
            Composer(uiState, viewModel::onEvent)
        }
    }
}

@Composable
private fun Conversation(uiState: CookingAssistantState, onEvent: (IBaseEvent) -> Unit, modifier: Modifier) {
    val listState = rememberLazyListState()
    LaunchedEffect(uiState.messages.size, uiState.isAnswering, uiState.error) {
        val last = listState.layoutInfo.totalItemsCount - 1
        if (last > 0) listState.animateScrollToItem(last)
    }
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(Spacing.spacing4),
        verticalArrangement = Arrangement.spacedBy(Spacing.spacing3),
        modifier = modifier.fillMaxWidth(),
    ) {
        uiState.recipeName?.let { name ->
            item {
                Text(
                    text = stringResource(R.string.assistant_context, name),
                    style = MaterialTheme.typography.labelMedium,
                    color = ChefAiTheme.extendedColors.textSecondary,
                )
            }
        }
        if (uiState.messages.isEmpty()) {
            item {
                ContentMessage(
                    title = stringResource(R.string.assistant_empty_title),
                    description = stringResource(R.string.assistant_empty_description),
                    modifier = Modifier.padding(vertical = Spacing.spacing8),
                )
            }
        }
        items(uiState.messages) { MessageBubble(it) }
        if (uiState.isAnswering) {
            item {
                val description = stringResource(R.string.assistant_answering)
                CircularProgressIndicator(
                    Modifier
                        .size(Dimensions.iconStandard)
                        .semantics { contentDescription = description },
                )
            }
        }
        uiState.error?.let { error ->
            item {
                Column {
                    ErrorText(stringResource(error.messageRes()))
                    ChefAiTextButton(
                        text = stringResource(R.string.action_retry),
                        onClick = { onEvent(CookingAssistantEvent.Retry) },
                    )
                }
            }
        }
        items(uiState.suggestions) { suggestion ->
            SuggestionChip(
                onClick = { onEvent(CookingAssistantEvent.SendSuggestion(suggestion)) },
                label = { Text(suggestion) },
                shape = ChefAiShapes.chip,
                colors = SuggestionChipDefaults.suggestionChipColors(
                    labelColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        }
    }
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    Box(
        contentAlignment = if (message.isFromUser) Alignment.CenterEnd else Alignment.CenterStart,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Surface(
            shape = ChefAiShapes.card,
            color = if (message.isFromUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth(BUBBLE_WIDTH_FRACTION)
                // Only answers are announced; the user has just typed the question.
                .semantics { if (!message.isFromUser) liveRegion = LiveRegionMode.Polite },
        ) {
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(Spacing.spacing4),
            )
        }
    }
}

@Composable
private fun Composer(uiState: CookingAssistantState, onEvent: (IBaseEvent) -> Unit) {
    val canSend = uiState.input.isNotBlank() && !uiState.isAnswering
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(Spacing.spacing4)) {
        OutlinedTextField(
            value = uiState.input,
            onValueChange = { onEvent(CookingAssistantEvent.InputChanged(it)) },
            placeholder = { Text(stringResource(R.string.assistant_hint)) },
            shape = ChefAiShapes.input,
            maxLines = 4,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = { onEvent(CookingAssistantEvent.Send) }, enabled = canSend) {
            Icon(painterResource(R.drawable.ic_arrow_right), stringResource(R.string.assistant_send))
        }
    }
}

private const val BUBBLE_WIDTH_FRACTION = 0.85f
