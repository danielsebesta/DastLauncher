package dev.sebesta.dastlauncher.data.icons.symbols

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

/**
 * Theme colours for bundled glyphs, mirroring how a themed monochrome icon uses
 * `primaryContainer` / `onPrimaryContainer` and the other container pairs (customisation spec rule 21).
 */
data class IconGlyphTintPalette(
    val onPrimaryContainer: Int,
    val onSecondaryContainer: Int,
    val onTertiaryContainer: Int,
    val onSurfaceVariant: Int,
) {
    fun colorFor(role: IconGlyphTintRole): Int = when (role) {
        IconGlyphTintRole.Primary -> onPrimaryContainer
        IconGlyphTintRole.Secondary -> onSecondaryContainer
        IconGlyphTintRole.Tertiary -> onTertiaryContainer
        IconGlyphTintRole.Neutral -> onSurfaceVariant
    }

    companion object {
        /** Black glyph when no palette is wired yet (Lane 17 passes the live scheme). */
        val Untinted = IconGlyphTintPalette(
            onPrimaryContainer = 0xFF000000.toInt(),
            onSecondaryContainer = 0xFF000000.toInt(),
            onTertiaryContainer = 0xFF000000.toInt(),
            onSurfaceVariant = 0xFF000000.toInt(),
        )

        fun fromCompose(
            onPrimaryContainer: Color,
            onSecondaryContainer: Color,
            onTertiaryContainer: Color,
            onSurfaceVariant: Color,
        ): IconGlyphTintPalette = IconGlyphTintPalette(
            onPrimaryContainer = onPrimaryContainer.toArgb(),
            onSecondaryContainer = onSecondaryContainer.toArgb(),
            onTertiaryContainer = onTertiaryContainer.toArgb(),
            onSurfaceVariant = onSurfaceVariant.toArgb(),
        )
    }
}
