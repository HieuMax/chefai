package com.chefai.cooking.base.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.chefai.cooking.R
import com.chefai.cooking.ui.theme.ChefAiShapes
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing

/** Labelled group of selectable chips. The caller decides whether one or several can be selected. */
@Composable
fun <T> ChoiceChips(
    title: String,
    options: List<T>,
    isSelected: (T) -> Boolean,
    onClick: (T) -> Unit,
    label: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val extended = ChefAiTheme.extendedColors
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.spacing1), modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.spacing2)) {
            options.forEach { option ->
                val selected = isSelected(option)
                FilterChip(
                    selected = selected,
                    onClick = { onClick(option) },
                    enabled = enabled,
                    label = { Text(label(option), style = MaterialTheme.typography.labelLarge) },
                    // A check as well as color marks the selection (UI_SPEC §2.2).
                    leadingIcon = if (selected) {
                        {
                            Icon(
                                painter = painterResource(R.drawable.ic_success_check),
                                contentDescription = null,
                                modifier = Modifier.size(Dimensions.iconSmall),
                            )
                        }
                    } else {
                        null
                    },
                    shape = ChefAiShapes.chip,
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = MaterialTheme.colorScheme.onSurface,
                        selectedContainerColor = extended.successContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                        selectedLeadingIconColor = extended.success,
                    ),
                )
            }
        }
    }
}
