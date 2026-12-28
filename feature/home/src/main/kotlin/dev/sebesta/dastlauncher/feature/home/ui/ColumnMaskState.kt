package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.util.lerp

@Composable
internal fun rememberColumnMask(scene: HomeScene): ColumnMask {
    val column = scene.column
    val scrim = scene.scrim
    return remember(column, scrim) { columnMask(column, scrim) }
}

internal fun columnMask(column: HomeColumnState, scrim: ListScrim) = ColumnMask(
    entry = { column.lastScrubbedEntry },
    othersAlpha = { lerp(1f, HomeTokens.SCRUB_DIMMED_ALPHA, column.maskShare) },
    listAlpha = { scrim.listAlpha * column.entrance.value },
)
