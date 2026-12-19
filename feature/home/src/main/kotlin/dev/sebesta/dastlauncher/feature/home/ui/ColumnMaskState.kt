package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/**
 * One mask for the column's whole life: the scrubbed entry and the fades are read inside the rows' draw scopes, so
 * crossing a letter while scrubbing never rebuilds the item provider. The list rows fade in with the scrim as the
 * list opens and out with it as it closes.
 */
@Composable
internal fun rememberColumnMask(scene: HomeScene): ColumnMask {
    val column = scene.column
    val scrim = scene.scrim
    return remember(column, scrim) {
        ColumnMask(
            entry = { column.lastScrubbedEntry },
            othersAlpha = { 1f - column.mask.value * (1f - HomeTokens.SCRUB_DIMMED_ALPHA) },
            listAlpha = { scrim.visible },
        )
    }
}
