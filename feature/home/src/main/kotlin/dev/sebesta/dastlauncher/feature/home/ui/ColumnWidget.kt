package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.ui.LocalWidgetColumnPadding

internal fun HomeScene.columnPadding(density: Density, direction: LayoutDirection): PaddingValues = railPadding(
    thumbSide = state.preferences.thumbSide,
    stripWidth = state.preferences.railWidthDp.dp,
    thumbSideClear = with(density) { metrics.thumbSideClearance.toDp() },
    direction = direction,
)

@Composable
internal fun ColumnWidget(margins: PaddingValues, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalWidgetColumnPadding provides margins, content = content)
}
