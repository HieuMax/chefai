package com.chefai.cooking.presentation.onboarding.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.chefai.cooking.R
import com.chefai.cooking.base.presentation.component.AdaptiveInfo
import com.chefai.cooking.base.presentation.component.PageIndicatorDots
import com.chefai.cooking.base.presentation.component.SelectionCard
import com.chefai.cooking.base.presentation.component.SelectionCardLayout
import com.chefai.cooking.base.presentation.component.SelectionMode
import com.chefai.cooking.domain.model.onboarding.CookingExperience
import com.chefai.cooking.domain.model.onboarding.CookingGoal
import com.chefai.cooking.domain.model.onboarding.DietaryPreference
import com.chefai.cooking.presentation.onboarding.OnboardingPage
import com.chefai.cooking.presentation.onboarding.components.FeatureIntroductionCard
import com.chefai.cooking.presentation.onboarding.components.OnboardingIllustration
import com.chefai.cooking.presentation.onboarding.components.OnboardingPageContainer
import com.chefai.cooking.presentation.onboarding.components.OnboardingTitle
import com.chefai.cooking.presentation.onboarding.components.OptionGrid
import com.chefai.cooking.presentation.onboarding.components.resources
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing
import com.chefai.cooking.util.WindowWidthClass

/** F01-02 Feature Introduction (ONBOARDING_SPEC §4.2). */
@Composable
fun FeatureIntroductionPage(adaptive: AdaptiveInfo, modifier: Modifier = Modifier) {
    val dots = @Composable {
        PageIndicatorDots(
            pageCount = OnboardingPage.entries.size,
            currentPage = OnboardingPage.FEATURE_INTRO.ordinal,
            description = stringResource(
                R.string.intro_page_indicator,
                OnboardingPage.FEATURE_INTRO.ordinal + 1,
                OnboardingPage.entries.size,
            ),
        )
    }
    if (adaptive.useTwoPane) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.spacing8),
            modifier = modifier
                .fillMaxSize()
                .wrapContentWidth()
                .widthIn(max = Dimensions.twoPaneMaxWidth),
        ) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                OnboardingIllustration(R.drawable.ic_chef_hat, contentDescription = null, large = !adaptive.isShortHeight)
            }
            OnboardingPageContainer(Modifier.weight(1f)) {
                OnboardingTitle(
                    title = stringResource(R.string.intro_title),
                    description = stringResource(R.string.intro_description),
                    textAlign = TextAlign.Start,
                )
                Spacer(Modifier.height(Spacing.spacing6))
                FeatureCards()
                Spacer(Modifier.height(Spacing.spacing6))
                dots()
            }
        }
    } else {
        OnboardingPageContainer(modifier) {
            OnboardingIllustration(R.drawable.ic_chef_hat, contentDescription = null)
            Spacer(Modifier.height(Spacing.spacing6))
            OnboardingTitle(
                title = stringResource(R.string.intro_title),
                description = stringResource(R.string.intro_description),
            )
            Spacer(Modifier.height(Spacing.spacing6))
            FeatureCards()
            Spacer(Modifier.height(Spacing.spacing6))
            dots()
        }
    }
}

@Composable
private fun FeatureCards() {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.spacing3), modifier = Modifier.fillMaxWidth()) {
        FeatureIntroductionCard(
            iconRes = R.drawable.ic_recipe_generator,
            title = stringResource(R.string.intro_recipe_generator_title),
            description = stringResource(R.string.intro_recipe_generator_description),
        )
        FeatureIntroductionCard(
            iconRes = R.drawable.ic_ingredient_scanner,
            title = stringResource(R.string.intro_ingredient_scanner_title),
            description = stringResource(R.string.intro_ingredient_scanner_description),
        )
        FeatureIntroductionCard(
            iconRes = R.drawable.ic_cooking_assistant,
            title = stringResource(R.string.intro_cooking_assistant_title),
            description = stringResource(R.string.intro_cooking_assistant_description),
        )
    }
}

/** F01-03 Dietary Preferences: multi-select grid (ONBOARDING_SPEC §4.3). */
@Composable
fun DietaryPreferencesPage(
    adaptive: AdaptiveInfo,
    selected: Set<DietaryPreference>,
    onToggle: (DietaryPreference) -> Unit,
    modifier: Modifier = Modifier,
) {
    PreferenceGridPage(
        title = stringResource(R.string.dietary_title),
        description = stringResource(R.string.dietary_description),
        options = DietaryPreference.entries,
        adaptive = adaptive,
        modifier = modifier,
    ) { option, itemModifier ->
        val res = option.resources
        SelectionCard(
            title = stringResource(res.label),
            icon = painterResource(res.icon),
            selected = option in selected,
            onClick = { onToggle(option) },
            selectionMode = SelectionMode.Multiple,
            modifier = itemModifier,
        )
    }
}

/** F01-04 Cooking Goals: multi-select grid (ONBOARDING_SPEC §4.4). */
@Composable
fun CookingGoalsPage(
    adaptive: AdaptiveInfo,
    selected: Set<CookingGoal>,
    onToggle: (CookingGoal) -> Unit,
    modifier: Modifier = Modifier,
) {
    PreferenceGridPage(
        title = stringResource(R.string.goals_title),
        description = stringResource(R.string.goals_description),
        options = CookingGoal.entries,
        adaptive = adaptive,
        modifier = modifier,
    ) { option, itemModifier ->
        val res = option.resources
        SelectionCard(
            title = stringResource(res.label),
            icon = painterResource(res.icon),
            selected = option in selected,
            onClick = { onToggle(option) },
            selectionMode = SelectionMode.Multiple,
            modifier = itemModifier,
        )
    }
}

/** F01-05 Cooking Experience: single-select stacked cards (ONBOARDING_SPEC §4.5). */
@Composable
fun CookingExperiencePage(
    selected: CookingExperience?,
    onSelect: (CookingExperience) -> Unit,
    modifier: Modifier = Modifier,
) {
    OnboardingPageContainer(modifier) {
        OnboardingTitle(
            title = stringResource(R.string.experience_title),
            description = stringResource(R.string.experience_description),
        )
        Spacer(Modifier.height(Spacing.spacing6))
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.spacing3), modifier = Modifier.fillMaxWidth()) {
            CookingExperience.entries.forEach { option ->
                val res = option.resources
                SelectionCard(
                    title = stringResource(res.label),
                    description = res.description?.let { stringResource(it) },
                    icon = painterResource(res.icon),
                    selected = option == selected,
                    onClick = { onSelect(option) },
                    selectionMode = SelectionMode.Single,
                    layout = SelectionCardLayout.Horizontal,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun <T> PreferenceGridPage(
    title: String,
    description: String,
    options: List<T>,
    adaptive: AdaptiveInfo,
    modifier: Modifier = Modifier,
    itemContent: @Composable (item: T, modifier: Modifier) -> Unit,
) {
    val expanded = adaptive.widthClass == WindowWidthClass.Expanded
    OnboardingPageContainer(
        modifier = modifier,
        // Expanded windows get a third column; keep the grid readable rather than full width.
        maxWidth = if (expanded) Dimensions.twoPaneMaxWidth * 0.75f else Dimensions.contentMaxWidth,
    ) {
        OnboardingTitle(title = title, description = description)
        Spacer(Modifier.height(Spacing.spacing6))
        OptionGrid(items = options, columns = if (expanded) 3 else 2, itemContent = itemContent)
    }
}
