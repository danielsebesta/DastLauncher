package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect

/** Which part of the column a row belongs to. An app can be in both, so a row is known by layer and id. */
internal enum class RowLayer {
    Favourites,
    AppList,
}

internal data class RowRef(val layer: RowLayer, val id: String)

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

    fun rowAt(x: Float, y: Float): RowRef? = find { it.contains(Offset(x, y)) }

    fun rowAtHeight(y: Float): RowRef? = find { y >= it.top && y < it.bottom }

    private fun find(matches: (Rect) -> Boolean): RowRef? = RowLayer.entries.firstNotNullOfOrNull { layer ->
        bounds.getValue(layer).entries.firstOrNull { matches(it.value) }?.let { RowRef(layer, it.key) }
    }
}
