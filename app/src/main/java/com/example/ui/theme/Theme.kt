package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val WarnetDarkColorScheme = darkColorScheme(
    primary = SteelCyan,
    onPrimary = ObsidianBg,
    primaryContainer = SlateSurfaceHigh,
    onPrimaryContainer = SteelCyan,
    secondary = BrandAmber,
    onSecondary = ObsidianBg,
    secondaryContainer = SlateSurfaceHigh,
    onSecondaryContainer = BrandAmber,
    tertiary = StatusGreen,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateSurfaceHigh,
    onSurfaceVariant = TextSecondary,
    outline = SlateOutline,
    error = StatusRed,
    onError = ObsidianBg
)

private val WarnetShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun WarnetLifeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = WarnetDarkColorScheme,
        typography = WarnetTypography,
        shapes = WarnetShapes,
        content = content
    )
}
