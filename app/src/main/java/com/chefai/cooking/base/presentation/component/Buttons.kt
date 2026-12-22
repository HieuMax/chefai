package com.chefai.cooking.base.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chefai.cooking.ui.theme.ChefAiShapes
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing

private val ButtonContentPadding = PaddingValues(
    horizontal = Dimensions.buttonHorizontalPadding,
    vertical = Spacing.spacing3,
)

/**
 * Most important action on a screen (COMPONENT_GUIDELINE §4).
 * While [isLoading] the button ignores clicks, preventing repeated actions.
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    trailingIcon: Painter? = null,
    loadingDescription: String? = null,
) {
    val extended = ChefAiTheme.extendedColors
    Button(
        onClick = { if (!isLoading) onClick() },
        enabled = enabled,
        shape = ChefAiShapes.button,
        contentPadding = ButtonContentPadding,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = extended.disabled,
            disabledContentColor = extended.textSecondary,
        ),
        modifier = modifier
            // heightIn (not height) so scaled text grows the button instead of clipping.
            .heightIn(min = Dimensions.buttonHeight)
            .semantics { if (isLoading && loadingDescription != null) stateDescription = loadingDescription },
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(Dimensions.iconSmall),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp,
            )
        } else {
            ButtonLabel(text = text, trailingIcon = trailingIcon)
        }
    }
}

/** Secondary action such as Back (COMPONENT_GUIDELINE §4). */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val extended = ChefAiTheme.extendedColors
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = ChefAiShapes.button,
        contentPadding = ButtonContentPadding,
        border = BorderStroke(Dimensions.borderWidth, extended.border),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            disabledContentColor = extended.textSecondary,
        ),
        modifier = modifier.heightIn(min = Dimensions.buttonHeight),
    ) {
        ButtonLabel(text = text, trailingIcon = null)
    }
}

/** Low-emphasis action such as Skip (COMPONENT_GUIDELINE §4). */
@Composable
fun ChefAiTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        shape = ChefAiShapes.button,
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onBackground),
        modifier = modifier.heightIn(min = Dimensions.minTouchTarget),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun ButtonLabel(text: String, trailingIcon: Painter?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
        if (trailingIcon != null) {
            Spacer(Modifier.width(Spacing.spacing2))
            // Decorative: the label already conveys the action.
            Icon(painter = trailingIcon, contentDescription = null, modifier = Modifier.size(Dimensions.iconSmall))
        }
    }
}
