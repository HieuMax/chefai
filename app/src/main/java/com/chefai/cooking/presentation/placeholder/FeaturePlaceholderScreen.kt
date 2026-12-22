package com.chefai.cooking.presentation.placeholder

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.chefai.cooking.R
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing

/**
 * Stand-in for destinations specified in later features (Discover, Saved, Profile, Search,
 * AI Generator, Recipe Detail), so Home's navigation can be wired and tested now.
 * Each is replaced by its feature's real screen.
 */
@Composable
fun FeaturePlaceholderScreen(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    Box(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack, modifier = Modifier.padding(Spacing.spacing2)) {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.action_back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(Dimensions.iconStandard),
                )
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.spacing2),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(Spacing.spacing6),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(R.string.placeholder_description),
                style = MaterialTheme.typography.bodyLarge,
                color = ChefAiTheme.extendedColors.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}
