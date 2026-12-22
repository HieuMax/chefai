package com.chefai.cooking.presentation.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.activity.compose.LocalActivity
import com.chefai.cooking.BuildConfig
import com.chefai.cooking.R
import com.chefai.cooking.base.presentation.component.ErrorText
import com.chefai.cooking.base.presentation.component.FormColumn
import com.chefai.cooking.base.presentation.component.PrimaryButton
import com.chefai.cooking.base.presentation.component.ScreenScaffold
import com.chefai.cooking.base.presentation.component.SecondaryButton
import com.chefai.cooking.base.presentation.component.messageRes
import com.chefai.cooking.domain.model.account.Account
import com.chefai.cooking.domain.model.monetization.UsageStatus
import com.chefai.cooking.domain.model.onboarding.OnboardingPreferences
import com.chefai.cooking.presentation.credits.formatDate
import com.chefai.cooking.presentation.credits.formatTime
import com.chefai.cooking.presentation.onboarding.components.resources
import com.chefai.cooking.ui.theme.ChefAiShapes
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(viewModel: ProfileViewModel, onUpgrade: () -> Unit, onEditPreferences: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // Also when returning from Play's subscription page, where the plan may have changed.
    LifecycleResumeEffect(viewModel) {
        viewModel.onEvent(ProfileEvent.Shown)
        onPauseOrDispose { }
    }
    val activity = LocalActivity.current
    val scope = rememberCoroutineScope()

    ScreenScaffold(title = stringResource(R.string.nav_profile)) {
        FormColumn {
            AccountCard(
                uiState = uiState,
                onSignIn = {
                    if (activity != null) {
                        scope.launch {
                            viewModel.onEvent(ProfileEvent.GoogleSignInFinished(requestGoogleIdToken(activity)))
                        }
                    }
                },
                onSignOut = { viewModel.onEvent(ProfileEvent.SignOut) },
            )
            PlanCard(uiState.usage, onUpgrade)
            PreferencesCard(uiState.preferences, onEditPreferences)
            Text(
                text = stringResource(R.string.profile_version, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.bodySmall,
                color = ChefAiTheme.extendedColors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun AccountCard(uiState: ProfileState, onSignIn: () -> Unit, onSignOut: () -> Unit) {
    ProfileCard(stringResource(R.string.profile_account)) {
        when (val account = uiState.account) {
            Account.Guest -> {
                SecondaryText(
                    stringResource(if (uiState.canSignIn) R.string.profile_guest else R.string.profile_guest_no_sign_in),
                )
                if (uiState.canSignIn) {
                    PrimaryButton(
                        text = stringResource(R.string.profile_sign_in),
                        onClick = onSignIn,
                        isLoading = uiState.isBusy,
                        loadingDescription = stringResource(R.string.profile_signing_in),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            is Account.SignedIn -> {
                account.displayName?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
                account.email?.let { SecondaryText(it) }
                SecondaryText(stringResource(R.string.profile_synced))
                SecondaryButton(
                    text = stringResource(R.string.profile_sign_out),
                    onClick = onSignOut,
                    enabled = !uiState.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        uiState.error?.let { ErrorText(stringResource(it.messageRes())) }
    }
}

@Composable
private fun PlanCard(usage: UsageStatus?, onUpgrade: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    ProfileCard(stringResource(R.string.profile_plan)) {
        if (usage == null) {
            SecondaryText(stringResource(R.string.profile_plan_unavailable))
            return@ProfileCard
        }
        Text(
            text = stringResource(if (usage.isPremium) R.string.plan_premium else R.string.plan_free),
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = stringResource(R.string.credits_remaining, usage.remaining, usage.limit),
            style = MaterialTheme.typography.bodyLarge,
        )
        SecondaryText(stringResource(R.string.credits_reset, usage.resetAt.formatTime()))
        val subscription = usage.subscription
        if (subscription == null) {
            PrimaryButton(
                text = stringResource(R.string.credits_upgrade),
                onClick = onUpgrade,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            SecondaryText(
                stringResource(
                    if (subscription.autoRenewing) R.string.subscription_renews else R.string.subscription_ends,
                    subscription.expiresAt.formatDate(),
                ),
            )
            SecondaryButton(
                text = stringResource(R.string.profile_manage_subscription),
                onClick = {
                    uriHandler.openUri(
                        "https://play.google.com/store/account/subscriptions" +
                            "?sku=${subscription.productId}&package=${BuildConfig.APPLICATION_ID}",
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun PreferencesCard(preferences: OnboardingPreferences, onEdit: () -> Unit) {
    ProfileCard(stringResource(R.string.profile_preferences)) {
        val labels = preferences.dietaryPreferences.map { it.resources.label } +
            preferences.cookingGoals.map { it.resources.label } +
            listOfNotNull(preferences.cookingExperience?.resources?.label)
        SecondaryText(
            if (labels.isEmpty()) {
                stringResource(R.string.profile_no_preferences)
            } else {
                labels.map { stringResource(it) }.joinToString(" · ")
            },
        )
        SecondaryButton(
            text = stringResource(R.string.profile_edit_preferences),
            onClick = onEdit,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ProfileCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = ChefAiShapes.card,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(Dimensions.borderWidth, ChefAiTheme.extendedColors.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(Spacing.spacing2),
            modifier = Modifier.padding(Spacing.spacing4),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
            content()
        }
    }
}

@Composable
private fun SecondaryText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = ChefAiTheme.extendedColors.textSecondary,
    )
}
