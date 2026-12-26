package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
internal fun rememberColumnMask(scene: HomeScene): ColumnMask {
    val column = scene.column
    val scrim = scene.scrim
    return remember(column, scrim) { columnMask(column, scrim) }
}

internal fun columnMask(column: HomeColumnState, scrim: ListScrim) = ColumnMask(
    entry = { column.lastScrubbedEntry },
    othersAlpha = { 1f - column.maskShare },
    listAlpha = { scrim.listAlpha },
)
