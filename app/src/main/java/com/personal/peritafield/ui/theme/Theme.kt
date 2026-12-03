package com.personal.peritafield.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = PFColors.Crimson,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF3D9D6),
    onPrimaryContainer = Color(0xFF3F0E12),
    secondary = PFColors.InkMuted,
    onSecondary = Color.White,
    secondaryContainer = PFColors.SurfaceMuted,
    onSecondaryContainer = PFColors.Ink,
    background = PFColors.Cream,
    onBackground = PFColors.Ink,
    surface = PFColors.Surface,
    onSurface = PFColors.Ink,
    surfaceVariant = PFColors.SurfaceMuted,
    onSurfaceVariant = PFColors.InkMuted,
    outline = PFColors.Outline,
    error = PFColors.Error,
    onError = Color.White,
)

@Composable
fun PeritaFieldTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, typography = PFTypography, content = content)
}