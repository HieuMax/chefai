package com.chefai.cooking.presentation.onboarding.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chefai.cooking.R
import com.chefai.cooking.base.presentation.component.AdaptiveLayout
import com.chefai.cooking.base.presentation.component.PrimaryButton
import com.chefai.cooking.presentation.onboarding.OnboardingEvent
import com.chefai.cooking.presentation.onboarding.OnboardingState
import com.chefai.cooking.presentation.onboarding.OnboardingViewModel
import com.chefai.cooking.presentation.onboarding.components.OnboardingBarContainer
import com.chefai.cooking.presentation.onboarding.components.OnboardingIllustration
import com.chefai.cooking.presentation.onboarding.components.OnboardingPageContainer
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing

/** F01-06 Completion. Persists on Start Cooking; stays here with a retryable error on failure. */
@Composable
fun CompletionScreen(
    viewModel: OnboardingViewModel,
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CompletionContent(
        uiState = uiState,
        onStartCooking = { viewModel.onEvent(OnboardingEvent.StartCooking(onCompleted)) },
        modifier = modifier,
    )
}

@Composable
fun CompletionContent(
    uiState: OnboardingState,
    onStartCooking: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Do not leave mid-write; back is allowed again once saving finishes or fails.
    BackHandler(enabled = uiState.isCompleting) {}

    AdaptiveLayout(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) { adaptive ->
        if (adaptive.useTwoPane) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.spacing8),
                    modifier = Modifier
                        .widthIn(max = Dimensions.twoPaneMaxWidth)
                        .padding(horizontal = Spacing.spacing6),
                ) {
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        SuccessIllustration(large = !adaptive.isShortHeight)
                    }
                    Column(Modifier.weight(1f)) {
                        OnboardingPageContainer(Modifier.weight(1f, fill = false)) { CompletionText(uiState) }
                        StartCookingButton(uiState, onStartCooking, Modifier.padding(Spacing.spacing6))
                    }
                }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                OnboardingPageContainer(Modifier.weight(1f)) {
                    Spacer(Modifier.height(Spacing.spacing12))
                    SuccessIllustration(large = false)
                    Spacer(Modifier.height(Spacing.spacing8))
                    CompletionText(uiState)
                }
                OnboardingBarContainer {
                    StartCookingButton(uiState, onStartCooking, Modifier.padding(vertical = Spacing.spacing4))
                }
            }
        }
    }
}

@Composable
private fun SuccessIllustration(large: Boolean) {
    OnboardingIllustration(
        iconRes = R.drawable.ic_success_check,
        contentDescription = null,
        large = large,
        iconTint = ChefAiTheme.extendedColors.success,
        containerColor = ChefAiTheme.extendedColors.successContainer,
    )
}

@Composable
private fun ColumnScope.CompletionText(uiState: OnboardingState) {
    Text(
        text = stringResource(R.string.completion_title),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { heading() },
    )
    Spacer(Modifier.height(Spacing.spacing3))
    Text(
        text = stringResource(R.string.completion_description),
        style = MaterialTheme.typography.bodyLarge,
        color = ChefAiTheme.extendedColors.textSecondary,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
    if (uiState.completionFailed) {
        Spacer(Modifier.height(Spacing.spacing6))
        Text(
            text = stringResource(R.string.completion_error),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
}

@Composable
private fun StartCookingButton(uiState: OnboardingState, onClick: () -> Unit, modifier: Modifier = Modifier) {
    PrimaryButton(
        text = stringResource(if (uiState.completionFailed) R.string.action_retry else R.string.completion_start_cooking),
        onClick = onClick,
        isLoading = uiState.isCompleting,
        loadingDescription = stringResource(R.string.completion_saving),
        trailingIcon = painterResource(R.drawable.ic_arrow_right),
        modifier = modifier.fillMaxWidth(),
    )
}

@Preview(name = "Error state", widthDp = 360, heightDp = 760)
@Composable
private fun CompletionPreview() {
    ChefAiTheme { CompletionContent(uiState = OnboardingState(completionFailed = true), onStartCooking = {}) }
}
