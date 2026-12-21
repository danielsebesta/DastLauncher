package dev.sebesta.dastlauncher.data.icons

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintPalette

@Composable
internal fun rememberShownGlyphPalette(): IconGlyphTintPalette {
    val scheme = MaterialTheme.colorScheme
    return remember(scheme) {
        IconGlyphTintPalette.fromCompose(
            onPrimaryContainer = scheme.onPrimaryContainer,
            onSecondaryContainer = scheme.onSecondaryContainer,
            onTertiaryContainer = scheme.onTertiaryContainer,
            onSurfaceVariant = scheme.onSurfaceVariant,
        )
    }
}
