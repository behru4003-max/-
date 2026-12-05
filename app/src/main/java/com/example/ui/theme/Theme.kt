package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val MegaRocketDarkColorScheme = darkColorScheme(
    primary = CosmicSky,
    onPrimary = SpaceObsidian,
    primaryContainer = CosmicIndigo,
    onPrimaryContainer = TextPrimary,
    secondary = CosmicAmber,
    onSecondary = SpaceObsidian,
    secondaryContainer = CosmicOrange,
    onSecondaryContainer = TextPrimary,
    tertiary = CosmicPink,
    onTertiary = SpaceObsidian,
    background = SpaceObsidian,
    onBackground = TextPrimary,
    surface = SpaceSlate,
    onSurface = TextPrimary,
    surfaceVariant = GlassPanelBg,
    onSurfaceVariant = TextSecondary,
    outline = GlassPanelBorder,
    error = CosmicCrimson,
    onError = TextPrimary
)

@Composable
fun MegaRocketTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MegaRocketDarkColorScheme,
        typography = AppTypography,
        content = content
    )
}
