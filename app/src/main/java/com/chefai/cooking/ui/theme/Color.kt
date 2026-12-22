package com.chefai.cooking.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Brand palette from docs/UI_SPEC.md §2.1. Only the design system may reference these values.
internal val BrandPrimary = Color(0xFF243D32)
internal val BrandSecondary = Color(0xFFE9A23B)
internal val BrandBackground = Color(0xFFFAF9F6)
internal val BrandSurface = Color(0xFFFFFFFF)
internal val BrandTextPrimary = Color(0xFF252923)
internal val BrandTextSecondary = Color(0xFF858A80)
internal val BrandSuccess = Color(0xFF38845A)
internal val BrandError = Color(0xFFC64B45)
internal val BrandBorder = Color(0xFFE8E3D9)
internal val BrandDisabled = Color(0xFFD8D8D3)
internal val BrandOnColor = Color(0xFFFFFFFF)

/**
 * Semantic tokens that Material 3's ColorScheme has no direct slot for.
 * Tinted container colors are derived from approved palette colors (alpha only), not new hues.
 */
@Immutable
data class ChefAiExtendedColors(
    val textSecondary: Color,
    val success: Color,
    val successContainer: Color,
    val accentContainer: Color,
    val border: Color,
    val disabled: Color,
)

internal val LightExtendedColors = ChefAiExtendedColors(
    textSecondary = BrandTextSecondary,
    success = BrandSuccess,
    successContainer = BrandSuccess.copy(alpha = 0.08f),
    accentContainer = BrandSecondary.copy(alpha = 0.16f),
    border = BrandBorder,
    disabled = BrandDisabled,
)

internal val LocalChefAiExtendedColors = staticCompositionLocalOf { LightExtendedColors }
