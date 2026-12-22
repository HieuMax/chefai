package com.chefai.cooking.base.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.chefai.cooking.R
import com.chefai.cooking.ui.theme.ChefAiShapes
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing

/** Ingredients the user can remove with a tap (Generator and Scanner). */
@Composable
fun IngredientChips(
    names: List<String>,
    onRemove: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.spacing2), modifier = modifier) {
        names.forEach { name ->
            InputChip(
                selected = false,
                onClick = { onRemove(name) },
                enabled = enabled,
                label = { Text(name, style = MaterialTheme.typography.labelLarge) },
                trailingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.ingredient_remove, name),
                        modifier = Modifier.size(Dimensions.iconSmall),
                    )
                },
                shape = ChefAiShapes.chip,
                colors = InputChipDefaults.inputChipColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        }
    }
}
