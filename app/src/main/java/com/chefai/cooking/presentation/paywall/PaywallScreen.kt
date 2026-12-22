package com.chefai.cooking.presentation.paywall

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chefai.cooking.R
import com.chefai.cooking.base.presentation.component.ChefAiTextButton
import com.chefai.cooking.base.presentation.component.ContentMessage
import com.chefai.cooking.base.presentation.component.ErrorText
import com.chefai.cooking.base.presentation.component.FormColumn
import com.chefai.cooking.base.presentation.component.PrimaryButton
import com.chefai.cooking.base.presentation.component.ScreenScaffold
import com.chefai.cooking.base.presentation.component.SecondaryButton
import com.chefai.cooking.base.presentation.component.SelectionCard
import com.chefai.cooking.base.presentation.component.SelectionCardLayout
import com.chefai.cooking.base.presentation.component.SelectionMode
import com.chefai.cooking.base.presentation.component.messageRes
import com.chefai.cooking.domain.model.monetization.BillingPeriod
import com.chefai.cooking.domain.model.monetization.SubscriptionPlan
import com.chefai.cooking.domain.model.monetization.SubscriptionRules
import com.chefai.cooking.domain.model.monetization.UsageStatus
import com.chefai.cooking.presentation.base.IBaseEvent
import com.chefai.cooking.presentation.credits.formatDate
import com.chefai.cooking.ui.theme.ChefAiShapes
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing

/** Paywall (F15 §5). Always dismissible, and never promises unlimited AI use. */
@Composable
fun PaywallScreen(viewModel: PaywallViewModel, onClose: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ScreenScaffold(title = stringResource(R.string.paywall_title), onBack = onClose) {
        FormColumn {
            val usage = uiState.usage
            if (usage?.isPremium == true) {
                PremiumActive(usage, onClose)
            } else {
                Offer(uiState, viewModel::onEvent)
            }
        }
    }
}

@Composable
private fun ColumnScope.PremiumActive(usage: UsageStatus, onClose: () -> Unit) {
    Icon(
        painter = painterResource(R.drawable.ic_success_check),
        contentDescription = null,
        tint = ChefAiTheme.extendedColors.success,
        modifier = Modifier
            .size(Dimensions.illustrationIcon)
            .align(Alignment.CenterHorizontally),
    )
    ContentMessage(
        title = stringResource(R.string.paywall_active_title),
        description = stringResource(R.string.paywall_active_description, usage.remaining),
        actionText = stringResource(R.string.action_continue),
        onAction = onClose,
    )
    usage.subscription?.let {
        Text(
            text = stringResource(
                if (it.autoRenewing) R.string.subscription_renews else R.string.subscription_ends,
                it.expiresAt.formatDate(),
            ),
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ColumnScope.Offer(uiState: PaywallState, onEvent: (IBaseEvent) -> Unit) {
    Text(stringResource(R.string.paywall_headline), style = MaterialTheme.typography.headlineMedium)
    listOf(R.string.paywall_benefit_credits, R.string.paywall_benefit_tools, R.string.paywall_benefit_ads).forEach {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.spacing3)) {
            Icon(
                painter = painterResource(R.drawable.ic_success_check),
                contentDescription = null,
                tint = ChefAiTheme.extendedColors.success,
                modifier = Modifier.size(Dimensions.iconStandard),
            )
            Text(stringResource(it), style = MaterialTheme.typography.bodyLarge)
        }
    }
    if (uiState.isTestStore) {
        Text(
            text = stringResource(R.string.paywall_test_store),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier
                .fillMaxWidth()
                .clip(ChefAiShapes.chip)
                .background(ChefAiTheme.extendedColors.accentContainer)
                .padding(Spacing.spacing3),
        )
    }

    uiState.error?.let { ErrorText(stringResource(it.messageRes())) }
    uiState.notice?.let {
        val text = when (it) {
            PaywallNotice.PURCHASE_PENDING -> R.string.paywall_pending
            PaywallNotice.NOTHING_TO_RESTORE -> R.string.paywall_nothing_to_restore
        }
        Text(stringResource(text), style = MaterialTheme.typography.bodyMedium)
    }

    val plans = uiState.plans
    when {
        plans != null -> Plans(plans, uiState, onEvent)
        uiState.error != null -> SecondaryButton(
            text = stringResource(R.string.action_retry),
            onClick = { onEvent(PaywallEvent.RetryPlans) },
        )
        else -> CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
private fun ColumnScope.Plans(plans: List<SubscriptionPlan>, uiState: PaywallState, onEvent: (IBaseEvent) -> Unit) {
    val saving = SubscriptionRules.yearlySavingPercent(plans)
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.spacing3)) {
        plans.forEach { plan ->
            val isYearly = plan.period == BillingPeriod.YEARLY
            SelectionCard(
                title = stringResource(if (isYearly) R.string.plan_yearly else R.string.plan_monthly),
                description = plan.priceText() +
                    if (isYearly && saving != null) "\n" + stringResource(R.string.plan_saving, saving) else "",
                icon = painterResource(R.drawable.ic_chef_hat),
                selected = plan.productId == uiState.selectedProductId,
                onClick = { onEvent(PaywallEvent.SelectPlan(plan.productId)) },
                selectionMode = SelectionMode.Single,
                layout = SelectionCardLayout.Horizontal,
                enabled = !uiState.isProcessing,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
    PrimaryButton(
        text = stringResource(R.string.paywall_subscribe),
        onClick = { onEvent(PaywallEvent.Subscribe) },
        isLoading = uiState.isProcessing,
        loadingDescription = stringResource(R.string.paywall_processing),
        modifier = Modifier.fillMaxWidth(),
    )
    plans.firstOrNull { it.productId == uiState.selectedProductId }?.let {
        Text(
            text = stringResource(R.string.paywall_terms, it.priceText()),
            style = MaterialTheme.typography.bodySmall,
            color = ChefAiTheme.extendedColors.textSecondary,
        )
    }
    ChefAiTextButton(
        text = stringResource(R.string.paywall_restore),
        onClick = { onEvent(PaywallEvent.Restore) },
        enabled = !uiState.isProcessing,
        modifier = Modifier.align(Alignment.CenterHorizontally),
    )
}

@Composable
private fun SubscriptionPlan.priceText(): String = stringResource(
    if (period == BillingPeriod.YEARLY) R.string.plan_price_yearly else R.string.plan_price_monthly,
    formattedPrice,
)
