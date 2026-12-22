package com.chefai.cooking.base.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Spacing

/** Heading of a content section on browsing screens (Home, Discover, recipe listings). */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier.semantics { heading() },
    )
}

/** Friendly full-width message for Empty and Error states, with an optional action (e.g. Retry). */
@Composable
fun ContentMessage(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.spacing2),
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = ChefAiTheme.extendedColors.textSecondary,
            textAlign = TextAlign.Center,
        )
        if (actionText != null && onAction != null) {
            PrimaryButton(text = actionText, onClick = onAction)
        }
    }
}

/**
 * Recipe grid columns from the width actually available to the grid (rail and margins excluded):
 * two on phones and Medium windows, three or four on Expanded windows (UI_SPEC §9, F02 §9, F03 §9).
 */
fun recipeGridColumns(contentWidth: Dp): Int = when {
    contentWidth < 700.dp -> 2
    contentWidth < 960.dp -> 3
    else -> 4
}

/** Below this content width the AI banner stacks its button under the text. */
val WideBannerMinWidth = 560.dp
