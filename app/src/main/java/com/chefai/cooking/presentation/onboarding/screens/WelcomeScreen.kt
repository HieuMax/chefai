package com.chefai.cooking.presentation.onboarding.screens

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.chefai.cooking.R
import com.chefai.cooking.base.presentation.component.AdaptiveLayout
import com.chefai.cooking.base.presentation.component.PrimaryButton
import com.chefai.cooking.presentation.onboarding.components.BrandTitle
import com.chefai.cooking.presentation.onboarding.components.OnboardingBarContainer
import com.chefai.cooking.presentation.onboarding.components.OnboardingIllustration
import com.chefai.cooking.presentation.onboarding.components.OnboardingPageContainer
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing

/** F01-01 Welcome. No Skip and no progress indicator (ONBOARDING_SPEC §4.1). */
@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
                        WelcomeLogo(large = !adaptive.isShortHeight)
                    }
                    Column(Modifier.weight(1f)) {
                        OnboardingPageContainer(Modifier.weight(1f, fill = false)) { WelcomeText() }
                        GetStartedButton(onGetStarted, Modifier.padding(Spacing.spacing6))
                    }
                }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                OnboardingPageContainer(Modifier.weight(1f)) {
                    Spacer(Modifier.height(Spacing.spacing8))
                    WelcomeLogo(large = false)
                    Spacer(Modifier.height(Spacing.spacing6))
                    WelcomeText()
                }
                OnboardingBarContainer {
                    GetStartedButton(onGetStarted, Modifier.padding(vertical = Spacing.spacing4))
                }
            }
        }
    }
}

@Composable
private fun WelcomeLogo(large: Boolean) {
    OnboardingIllustration(
        iconRes = R.drawable.ic_chef_hat,
        contentDescription = stringResource(R.string.welcome_logo_description),
        large = large,
    )
}

@Composable
private fun ColumnScope.WelcomeText() {
    BrandTitle(Modifier.align(Alignment.CenterHorizontally))
    Spacer(Modifier.height(Spacing.spacing2))
    Text(
        text = stringResource(R.string.welcome_tagline),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(Spacing.spacing4))
    Text(
        text = stringResource(R.string.welcome_description),
        style = MaterialTheme.typography.bodyLarge,
        color = ChefAiTheme.extendedColors.textSecondary,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun GetStartedButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    PrimaryButton(
        text = stringResource(R.string.welcome_get_started),
        onClick = onClick,
        trailingIcon = painterResource(R.drawable.ic_arrow_right),
        modifier = modifier.fillMaxWidth(),
    )
}

@Preview(name = "Compact", widthDp = 360, heightDp = 760)
@Preview(name = "Expanded", widthDp = 1024, heightDp = 768)
@Composable
private fun WelcomeScreenPreview() {
    ChefAiTheme { WelcomeScreen(onGetStarted = {}) }
}
