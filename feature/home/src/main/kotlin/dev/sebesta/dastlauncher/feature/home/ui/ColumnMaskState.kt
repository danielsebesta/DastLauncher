package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
internal fun rememberColumnMask(scene: HomeScene): ColumnMask {
    val column = scene.column
    val scrim = scene.scrim
    return remember(column, scrim) {
        ColumnMask(
            entry = { column.lastScrubbedEntry },
            othersAlpha = { 1f - column.mask.value * (1f - HomeTokens.SCRUB_DIMMED_ALPHA) },
            listAlpha = { scrim.listAlpha },
        )
    }
}
