package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun railEntryGlyph(kind: RailEntryKind, color: Color): (@Composable () -> Unit)? =
    when (kind) {
        RailEntryKind.Favourites -> {
            { StarGlyph(color) }
        }

        RailEntryKind.Settings -> {
            { GearGlyph(color) }
        }

        else -> null
    }
