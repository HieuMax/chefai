package com.chefai.cooking.base.presentation.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import com.chefai.cooking.R
import com.chefai.cooking.ui.theme.ChefAiShapes
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing

enum class SelectionMode { Single, Multiple }

enum class SelectionCardLayout {
    /** Icon above a centered label — used in option grids. */
    Vertical,

    /** Icon left, title and description, check on the right — used in stacked lists. */
    Horizontal,
}

/**
 * Selectable option with icon, title and optional description (COMPONENT_GUIDELINE §6).
 *
 * Purely visual: which options may be combined is decided by the caller's state owner.
 * Selection is shown by border, tint *and* a check icon so it does not rely on color alone,
 * and is exposed to accessibility services as a checkbox or radio button.
 */
@Composable
fun SelectionCard(
    title: String,
    icon: Painter,
    selected: Boolean,
    onClick: () -> Unit,
    selectionMode: SelectionMode,
    modifier: Modifier = Modifier,
    description: String? = null,
    layout: SelectionCardLayout = SelectionCardLayout.Vertical,
    enabled: Boolean = true,
) {
    val extended = ChefAiTheme.extendedColors
    val borderColor by animateColorAsState(if (selected) extended.success else extended.border, label = "border")
    val containerColor by animateColorAsState(
        if (selected) extended.successContainer else MaterialTheme.colorScheme.surface,
        label = "container",
    )
    val selectionModifier = when (selectionMode) {
        SelectionMode.Multiple -> Modifier.toggleable(
            value = selected,
            enabled = enabled,
            role = Role.Checkbox,
            onValueChange = { onClick() },
        )
        SelectionMode.Single -> Modifier.selectable(
            selected = selected,
            enabled = enabled,
            role = Role.RadioButton,
            onClick = onClick,
        )
    }

    Surface(
        shape = ChefAiShapes.card,
        color = containerColor,
        border = BorderStroke(
            width = if (selected) Dimensions.borderWidthSelected else Dimensions.borderWidth,
            color = borderColor,
        ),
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .then(selectionModifier)
                .heightIn(min = Dimensions.selectionCardMinHeight)
                .padding(Spacing.spacing4),
        ) {
            when (layout) {
                SelectionCardLayout.Vertical -> VerticalContent(title, icon, description, selected)
                SelectionCardLayout.Horizontal -> HorizontalContent(title, icon, description, selected)
            }
        }
    }
}

@Composable
private fun VerticalContent(title: String, icon: Painter, description: String?, selected: Boolean) {
    Box(Modifier.fillMaxWidth()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.spacing2),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Spacing.spacing2),
        ) {
            OptionIcon(icon, Dimensions.iconLarge)
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            if (description != null) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = ChefAiTheme.extendedColors.textSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        }
        if (selected) {
            SelectedIndicator(Modifier.align(Alignment.TopEnd))
        }
    }
}

@Composable
private fun HorizontalContent(title: String, icon: Painter, description: String?, selected: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        OptionIcon(icon, Dimensions.iconLarge)
        Spacer(Modifier.width(Spacing.spacing4))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.spacing1)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (description != null) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ChefAiTheme.extendedColors.textSecondary,
                )
            }
        }
        Spacer(Modifier.width(Spacing.spacing2))
        // Reserve the indicator slot so text does not shift when selection changes.
        Box(Modifier.size(Dimensions.iconStandard)) {
            if (selected) SelectedIndicator()
        }
    }
}

@Composable
private fun OptionIcon(icon: Painter, size: androidx.compose.ui.unit.Dp) {
    // Decorative: the card title names the option.
    Icon(
        painter = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(size),
    )
}

@Composable
private fun SelectedIndicator(modifier: Modifier = Modifier) {
    // State is announced through the card's toggleable/selectable semantics.
    Icon(
        painter = painterResource(R.drawable.ic_success_check),
        contentDescription = null,
        tint = ChefAiTheme.extendedColors.success,
        modifier = modifier.size(Dimensions.iconStandard),
    )
}
