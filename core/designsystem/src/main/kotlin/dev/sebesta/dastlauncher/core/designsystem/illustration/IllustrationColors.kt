package dev.sebesta.dastlauncher.core.designsystem.illustration

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

internal class IllustrationColors(
    val strong: Color,
    val soft: Color,
    val accent: Color,
    val onAccent: Color,
)

internal fun ColorScheme.illustrationColors(): IllustrationColors = IllustrationColors(
    strong = primary,
    soft = primaryContainer,
    accent = tertiary,
    onAccent = onTertiary,
)
