package com.chefai.cooking.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** Component shapes from docs/UI_SPEC.md §5. */
object ChefAiShapes {
    val button = RoundedCornerShape(14.dp)
    val input = RoundedCornerShape(14.dp)
    val chip = RoundedCornerShape(12.dp)
    val card = RoundedCornerShape(16.dp)
    val illustration = RoundedCornerShape(24.dp)
    val pill = RoundedCornerShape(percent = 50)
}

internal val ChefAiMaterialShapes = Shapes(
    small = ChefAiShapes.chip,
    medium = ChefAiShapes.button,
    large = ChefAiShapes.card,
    extraLarge = ChefAiShapes.illustration,
)
