package com.chefai.cooking.presentation.credits

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chefai.cooking.R
import com.chefai.cooking.base.presentation.component.ChefAiTextButton
import com.chefai.cooking.base.presentation.component.ErrorText
import com.chefai.cooking.base.presentation.component.PrimaryButton
import com.chefai.cooking.base.presentation.component.SecondaryButton
import com.chefai.cooking.base.presentation.component.messageRes
import com.chefai.cooking.domain.model.monetization.RewardOutcome
import com.chefai.cooking.presentation.base.IBaseEvent
import com.chefai.cooking.ui.theme.ChefAiShapes
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/**
 * Remaining AI credits with a way to get more. Hidden until the backend has reported them.
 * Also hosts the offer sheet, which opens by itself when [quotaExhausted] becomes true.
 */
@Composable
fun CreditsBar(
    quotaExhausted: Boolean,
    onOfferDismissed: () -> Unit,
    onUpgrade: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CreditsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var openedByUser by rememberSaveable { mutableStateOf(false) }

    val usage = uiState.status?.usage
    if (usage != null) {
        Surface(
            shape = ChefAiShapes.card,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(Dimensions.borderWidth, ChefAiTheme.extendedColors.border),
            modifier = modifier.fillMaxWidth(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = Spacing.spacing4, end = Spacing.spacing2),
            ) {
                Text(
                    text = stringResource(R.string.credits_remaining, usage.remaining, usage.limit),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = Spacing.spacing3),
                )
                if (!usage.isPremium) {
                    ChefAiTextButton(text = stringResource(R.string.credits_get_more), onClick = { openedByUser = true })
                }
            }
        }
    }

    if (openedByUser || quotaExhausted) {
        val close = {
            openedByUser = false
            onOfferDismissed()
        }
        CreditsOfferSheet(
            uiState = uiState,
            onEvent = viewModel::onEvent,
            onUpgrade = {
                close()
                onUpgrade()
            },
            onDismiss = close,
        )
    }
}

/** The three ways on when credits run out: wait, watch an ad, or upgrade (F16 §1.1). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreditsOfferSheet(
    uiState: CreditsState,
    onEvent: (IBaseEvent) -> Unit,
    onUpgrade: () -> Unit,
    onDismiss: () -> Unit,
) {
    LaunchedEffect(Unit) { onEvent(CreditsEvent.OfferShown) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(Spacing.spacing3),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = Spacing.spacing6, end = Spacing.spacing6, bottom = Spacing.spacing6),
        ) {
            val status = uiState.status
            Text(stringResource(R.string.credits_offer_title), style = MaterialTheme.typography.headlineSmall)
            if (status != null) {
                Text(
                    text = stringResource(
                        R.string.credits_offer_description,
                        status.usage.remaining,
                        status.usage.resetAt.formatTime(),
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = ChefAiTheme.extendedColors.textSecondary,
                )
            }
            RewardMessage(uiState)
            if (status?.canWatchAd == true) {
                PrimaryButton(
                    text = pluralStringResource(
                        R.plurals.credits_watch_ad,
                        status.usage.rewardCredits,
                        status.usage.rewardCredits,
                    ),
                    onClick = { onEvent(CreditsEvent.WatchAd) },
                    isLoading = uiState.isWatchingAd,
                    loadingDescription = stringResource(R.string.credits_ad_loading),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = pluralStringResource(
                        R.plurals.credits_ads_left,
                        status.usage.rewardsRemainingToday,
                        status.usage.rewardsRemainingToday,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = ChefAiTheme.extendedColors.textSecondary,
                )
            }
            SecondaryButton(
                text = stringResource(R.string.credits_upgrade),
                onClick = onUpgrade,
                enabled = !uiState.isWatchingAd,
                modifier = Modifier.fillMaxWidth(),
            )
            ChefAiTextButton(
                text = stringResource(R.string.action_not_now),
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun RewardMessage(uiState: CreditsState) {
    val outcomeMessage = when (uiState.outcome) {
        RewardOutcome.GRANTED -> R.string.reward_granted
        RewardOutcome.PENDING -> R.string.reward_pending
        RewardOutcome.DISMISSED -> R.string.reward_dismissed
        RewardOutcome.AD_UNAVAILABLE -> R.string.reward_unavailable
        null -> null
    }
    when {
        uiState.error != null -> ErrorText(stringResource(uiState.error.messageRes()))
        outcomeMessage != null -> Text(
            text = stringResource(outcomeMessage),
            style = MaterialTheme.typography.titleSmall,
            color = if (uiState.outcome == RewardOutcome.GRANTED) {
                ChefAiTheme.extendedColors.success
            } else {
                MaterialTheme.colorScheme.onBackground
            },
        )
    }
}

fun Instant.formatTime(): String =
    DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withZone(ZoneId.systemDefault()).format(this)

fun Instant.formatDate(): String =
    DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withZone(ZoneId.systemDefault()).format(this)
