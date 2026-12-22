package com.chefai.cooking.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

private val LightColorScheme = lightColorScheme(
    primary = BrandPrimary,
    onPrimary = BrandOnColor,
    secondary = BrandSecondary,
    onSecondary = BrandTextPrimary,
    background = BrandBackground,
    onBackground = BrandTextPrimary,
    surface = BrandSurface,
    onSurface = BrandTextPrimary,
    surfaceVariant = BrandBackground,
    onSurfaceVariant = BrandTextSecondary,
    outline = BrandBorder,
    outlineVariant = BrandBorder,
    error = BrandError,
    onError = BrandOnColor,
)

/**
 * ChefAI theme. Light only: UI_SPEC §2.3 defines no approved dark palette yet, and dynamic color
 * is disabled so the brand palette is always applied.
 */
@Composable
fun ChefAiTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalChefAiExtendedColors provides LightExtendedColors) {
        MaterialTheme(
            colorScheme = LightColorScheme,
            typography = ChefAiTypography,
            shapes = ChefAiMaterialShapes,
            content = content,
        )
    }
}

/** Access point for ChefAI tokens that are not part of [MaterialTheme]. */
object ChefAiTheme {
    val extendedColors: ChefAiExtendedColors
        @Composable @ReadOnlyComposable get() = LocalChefAiExtendedColors.current
}
