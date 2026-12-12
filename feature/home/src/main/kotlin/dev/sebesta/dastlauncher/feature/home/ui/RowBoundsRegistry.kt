package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect

internal enum class RowLayer {
    Favourites,
    AppList,
}

/**
 * Where each visible row is, in window coordinates. The touch arbiter needs it to know what lies under a finger,
 * and a launch needs it for its source bounds. Rows add and remove themselves as they scroll in and out.
 */
internal class RowBoundsRegistry {
    private val bounds = RowLayer.entries.associateWith { HashMap<String, Rect>() }

    fun update(layer: RowLayer, id: String, rect: Rect) {
        bounds.getValue(layer)[id] = rect
    }

    fun remove(layer: RowLayer, id: String) {
        bounds.getValue(layer).remove(id)
    }

    fun boundsOf(layer: RowLayer, id: String): Rect? = bounds.getValue(layer)[id]

    fun rowAt(layer: RowLayer, x: Float, y: Float): String? =
        bounds.getValue(layer).entries.firstOrNull { it.value.contains(Offset(x, y)) }?.key

    fun rowAtHeight(layer: RowLayer, y: Float): String? =
        bounds.getValue(layer).entries.firstOrNull { y >= it.value.top && y < it.value.bottom }?.key
}
