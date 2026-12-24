package dev.sebesta.dastlauncher.core.designsystem.illustration

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

internal class IllustrationColors(
    val strong: Color,
    val soft: Color,
    val warm: Color,
    val line: Color,
)

internal fun ColorScheme.illustrationColors(): IllustrationColors = IllustrationColors(
    strong = primary,
    soft = primaryContainer,
    warm = tertiaryContainer,
    line = onSurface,
)
