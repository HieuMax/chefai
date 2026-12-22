package com.chefai.cooking.presentation.discover.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.chefai.cooking.R
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Spacing

/** Screen title and supporting copy (F03 §4.1). The search entry follows it on the screen. */
@Composable
fun DiscoverHeader(modifier: Modifier = Modifier) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.spacing1), modifier = modifier) {
        Text(
            text = stringResource(R.string.discover_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.discover_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = ChefAiTheme.extendedColors.textSecondary,
        )
    }
}
