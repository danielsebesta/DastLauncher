package dev.sebesta.dastlauncher.feature.home.ui

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.ui.rail.RailEntry
import dev.sebesta.dastlauncher.feature.home.HomeShortcut
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.ShortcutRowIcon
import dev.sebesta.dastlauncher.feature.home.returning.ReturnLayer

internal class HomeScene(
    val state: HomeUiState.Ready,
    val metrics: HomeMetrics,
    val entries: List<RailEntry>,
    val gestures: HomeGestures,
    val column: HomeColumnState,
    val columnCount: Int,
    val scrim: ListScrim,
    val covered: Boolean = false,
    val loadShortcutRowIcon: (suspend (HomeShortcut, Int) -> ShortcutRowIcon?)? = null,
    val returnLayer: () -> ReturnLayer = { ReturnLayer.Home },
)

internal fun homeColumnCount(width: Dp, height: Dp): Int =
    if (width >= HomeTokens.TwoColumnMinWidth && height >= HomeTokens.CompactHeight) 2 else 1

internal fun HomeScene.headerShift(): Float = column.scrolledFromRest.coerceAtMost(metrics.topLine)

internal fun HomeScene.headerOnScreen(): Boolean = column.scrolledFromRest < metrics.topLine

internal fun HomeScene.headerAlpha(): Float = if (headerOnScreen()) 1f - scrim.visible else 0f

internal fun HomeScene.headerBounds(coordinates: LayoutCoordinates?): Rect =
    coordinates?.takeIf { it.isAttached && headerAlpha() > 0f && !column.coversHome }?.boundsInWindow() ?: Rect.Zero
