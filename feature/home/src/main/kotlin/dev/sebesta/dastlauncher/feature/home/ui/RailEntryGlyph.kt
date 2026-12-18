package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import dev.sebesta.dastlauncher.feature.home.rail.RailEntryKind

/** The glyph a rail entry draws instead of a letter: the star, the gear, or none for a letter section. */
@Composable
internal fun railEntryGlyph(kind: RailEntryKind, color: Color): (@Composable () -> Unit)? =
    when (kind) {
        RailEntryKind.Favourites -> {
            { StarGlyph(color) }
        }

        RailEntryKind.Settings -> {
            { GearGlyph(color) }
        }

        else -> null
    }
