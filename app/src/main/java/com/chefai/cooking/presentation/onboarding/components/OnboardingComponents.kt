package com.chefai.cooking.presentation.onboarding.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import com.chefai.cooking.R
import com.chefai.cooking.base.presentation.component.ChefAiTextButton
import com.chefai.cooking.base.presentation.component.PrimaryButton
import com.chefai.cooking.base.presentation.component.SecondaryButton
import com.chefai.cooking.base.presentation.component.StepProgressBar
import com.chefai.cooking.ui.theme.ChefAiShapes
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing

/** Consistent page padding, vertical scrolling and constrained width (COMPONENT_GUIDELINE §9). */
@Composable
fun OnboardingPageContainer(
    modifier: Modifier = Modifier,
    maxWidth: Dp = Dimensions.contentMaxWidth,
    horizontalAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            horizontalAlignment = horizontalAlignment,
            modifier = Modifier
                .widthIn(max = maxWidth)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.spacing6, vertical = Spacing.spacing4),
            content = content,
        )
    }
}

/** Centers a bar (header or actions) and constrains it to the content width. */
@Composable
fun OnboardingBarContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .widthIn(max = Dimensions.contentMaxWidth)
                .fillMaxWidth()
                .padding(horizontal = Spacing.spacing4),
        ) { content() }
    }
}

/**
 * Top bar of the pager: Back + step progress on preference pages, and Skip on every pager page.
 * [step] is null on Feature Introduction, which uses page dots instead of the progress bar.
 */
@Composable
fun OnboardingHeader(
    step: Int?,
    stepCount: Int,
    onBack: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.spacing2),
    ) {
        Box(Modifier.size(Dimensions.minTouchTarget), contentAlignment = Alignment.Center) {
            if (step != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(R.drawable.ic_back),
                        contentDescription = stringResource(R.string.action_back),
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.spacing1),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = Spacing.spacing4),
        ) {
            if (step != null) {
                val description = stringResource(R.string.onboarding_step_progress_description, step, stepCount)
                Text(
                    text = stringResource(R.string.onboarding_step_progress, step, stepCount),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { contentDescription = description },
                )
                StepProgressBar(progress = step.toFloat() / stepCount)
            }
        }
        ChefAiTextButton(text = stringResource(R.string.action_skip), onClick = onSkip)
    }
}

/** Bottom actions: Continue, plus Back when [onBack] is provided (COMPONENT_GUIDELINE §8). */
@Composable
fun OnboardingNavigationBar(
    onContinue: () -> Unit,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Spacing.spacing3),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.spacing4),
    ) {
        if (onBack != null) {
            SecondaryButton(
                text = stringResource(R.string.action_back),
                onClick = onBack,
                modifier = Modifier.weight(1f),
            )
        }
        PrimaryButton(
            text = stringResource(R.string.action_continue),
            onClick = onContinue,
            trailingIcon = painterResource(R.drawable.ic_arrow_right),
            modifier = Modifier.weight(if (onBack != null) 1.6f else 1f),
        )
    }
}

/** Heading + supporting text used at the top of each onboarding page. */
@Composable
fun OnboardingTitle(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Center,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(Spacing.spacing2),
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = textAlign,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { heading() },
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge,
            color = ChefAiTheme.extendedColors.textSecondary,
            textAlign = textAlign,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * Hero illustration slot. Approved artwork (chef robot, food bowls, confetti) has not been
 * delivered yet, so this renders an approved icon inside the 24dp illustration container.
 * Swap the content for the artwork once it is added to the asset catalog.
 */
@Composable
fun OnboardingIllustration(
    @DrawableRes iconRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    large: Boolean = false,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color = ChefAiTheme.extendedColors.accentContainer,
) {
    Surface(
        shape = ChefAiShapes.illustration,
        color = containerColor,
        modifier = modifier.size(if (large) Dimensions.illustrationContainerLarge else Dimensions.illustrationContainer),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(Dimensions.illustrationIcon),
            )
        }
    }
}

/** "Chef" in primary + "AI" in the secondary accent, as in the approved Welcome design. */
@Composable
fun BrandTitle(modifier: Modifier = Modifier) {
    val accent = MaterialTheme.colorScheme.secondary
    val text = buildAnnotatedString {
        withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) {
            append(stringResource(R.string.welcome_brand_prefix))
        }
        withStyle(SpanStyle(color = accent)) { append(stringResource(R.string.welcome_brand_suffix)) }
    }
    Text(
        text = text,
        style = MaterialTheme.typography.headlineLarge,
        textAlign = TextAlign.Center,
        modifier = modifier.semantics { heading() },
    )
}

/** Feature row on the introduction page (ONBOARDING_SPEC §3.6). */
@Composable
fun FeatureIntroductionCard(
    @DrawableRes iconRes: Int,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = ChefAiShapes.card,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(Dimensions.borderWidth, ChefAiTheme.extendedColors.border),
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(Spacing.spacing4),
        ) {
            Surface(
                shape = CircleShape,
                color = ChefAiTheme.extendedColors.accentContainer,
                modifier = Modifier.size(Dimensions.featureIconContainer),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(Dimensions.iconStandard),
                    )
                }
            }
            Spacer(Modifier.width(Spacing.spacing4))
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.spacing1)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ChefAiTheme.extendedColors.textSecondary,
                )
            }
        }
    }
}

/**
 * Lays [items] out in [columns] equal-width columns with equal row heights.
 * A plain Column/Row is used instead of a lazy grid: the option count is small and fixed, and the
 * grid lives inside the page's vertical scroll.
 */
@Composable
fun <T> OptionGrid(
    items: List<T>,
    columns: Int,
    modifier: Modifier = Modifier,
    itemContent: @Composable (item: T, modifier: Modifier) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(Spacing.spacing3),
        modifier = modifier.fillMaxWidth(),
    ) {
        items.chunked(columns).forEach { rowItems ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.spacing3),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                rowItems.forEach { item ->
                    itemContent(item, Modifier.weight(1f).fillMaxHeight())
                }
                repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}
