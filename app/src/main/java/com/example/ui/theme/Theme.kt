package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ProvodkaColorScheme = darkColorScheme(
    primary = BlueprintBlue,
    onPrimary = SlateTextPrimary,
    primaryContainer = BlueprintBlueContainer,
    onPrimaryContainer = SlateTextPrimary,
    secondary = SlateTextMuted,
    onSecondary = SlateBackground,
    secondaryContainer = SlateSurfaceVariant,
    onSecondaryContainer = SlateTextPrimary,
    background = SlateBackground,
    onBackground = SlateTextPrimary,
    surface = SlateSurface,
    onSurface = SlateTextPrimary,
    surfaceVariant = SlateSurfaceVariant,
    onSurfaceVariant = SlateTextMuted,
    surfaceContainerLowest = SlateBackground,
    surfaceContainerLow = SlateBackground,
    surfaceContainer = SlateSurface,
    surfaceContainerHigh = SlateSurfaceVariant,
    surfaceContainerHighest = SlateOutline,
    outline = SlateOutline,
    outlineVariant = SlateOutline,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp)
)

@Composable
fun ProvodkaP10Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ProvodkaColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
