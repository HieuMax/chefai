package com.chefai.cooking.base.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.chefai.cooking.R
import com.chefai.cooking.ui.theme.ChefAiShapes
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing

/**
 * AI Recipe Generator entry point (F02 §4.3, F03 §4.4): title, description and the Generate Recipe
 * CTA. Each screen supplies its own copy. Stacked with a full-width button on narrow widths;
 * button beside the text when [wide].
 */
@Composable
fun AiGeneratorBanner(
    title: String,
    description: String,
    onGenerateClick: () -> Unit,
    wide: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = ChefAiShapes.card,
        color = ChefAiTheme.extendedColors.accentContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        val padding = Modifier.padding(if (wide) Spacing.spacing6 else Spacing.spacing4)
        if (wide) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.spacing6),
                modifier = padding,
            ) {
                BannerText(title, description, Modifier.weight(1f))
                GenerateButton(onGenerateClick)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.spacing4), modifier = padding) {
                BannerText(title, description)
                GenerateButton(onGenerateClick, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun BannerText(title: String, description: String, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(Spacing.spacing3),
        modifier = modifier,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(Dimensions.featureIconContainer)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface),
        ) {
            // Decorative: the title names the feature.
            Icon(
                painter = painterResource(R.drawable.ic_recipe_generator),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(Dimensions.iconStandard),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.spacing1)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun GenerateButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    PrimaryButton(
        text = stringResource(R.string.ai_generator_cta),
        onClick = onClick,
        trailingIcon = painterResource(R.drawable.ic_arrow_right),
        modifier = modifier,
    )
}
