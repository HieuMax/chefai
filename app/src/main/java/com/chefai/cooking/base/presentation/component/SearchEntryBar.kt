package com.chefai.cooking.base.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.chefai.cooking.R
import com.chefai.cooking.ui.theme.ChefAiShapes
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing

/**
 * Search entry point (F02 §4.2, F03 §4.1). Looks like an input, but is a button that opens Search:
 * the calling screen holds no query and no search logic.
 *
 * No search glyph yet: the approved icon set has none (ASSET_CATALOG §4 — reported as missing).
 */
@Composable
fun SearchEntryBar(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = ChefAiShapes.input,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(Dimensions.borderWidth, ChefAiTheme.extendedColors.border),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Dimensions.buttonHeight),
    ) {
        Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.padding(horizontal = Spacing.spacing4)) {
            Text(
                text = stringResource(R.string.search_entry_placeholder),
                style = MaterialTheme.typography.bodyLarge,
                color = ChefAiTheme.extendedColors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(vertical = Spacing.spacing3),
            )
        }
    }
}
