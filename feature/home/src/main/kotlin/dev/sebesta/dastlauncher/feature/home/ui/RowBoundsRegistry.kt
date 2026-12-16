package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow

/** Which part of the column a row belongs to. An app can be in both, so a row is known by layer and id. */
internal enum class RowLayer {
    Favourites,
    AppList,
}

internal data class RowRef(val layer: RowLayer, val id: String)

/**
 * Where each visible row is, in window coordinates. The touch arbiter needs it to know what lies under a finger,
 * and a launch needs it for its source bounds. Rows add and remove themselves as they scroll in and out.
 *
 * Rows hand over their [LayoutCoordinates] rather than a resolved [Rect]: `boundsInWindow()` walks the layout
 * tree, and the placement pass runs on every scroll frame, while the bounds are only ever read on touch-down,
 * drag or launch. Resolving lazily keeps the per-frame write a plain reference store.
 */
internal class RowBoundsRegistry {
    private val coordinates = RowLayer.entries.associateWith { HashMap<String, LayoutCoordinates>() }
    private val providers = RowLayer.entries.associateWith { HashMap<String, () -> Rect?>() }

    fun update(layer: RowLayer, id: String, coordinates: LayoutCoordinates) {
        this.coordinates.getValue(layer)[id] = coordinates
        providers.getValue(layer).remove(id)
    }

    /** Fixed bounds for tests, where there is no layout to ask. */
    fun update(layer: RowLayer, id: String, bounds: () -> Rect?) {
        providers.getValue(layer)[id] = bounds
        coordinates.getValue(layer).remove(id)
    }

    fun remove(layer: RowLayer, id: String) {
        coordinates.getValue(layer).remove(id)
        providers.getValue(layer).remove(id)
    }

    fun boundsOf(layer: RowLayer, id: String): Rect? =
        coordinates.getValue(layer)[id]?.windowBounds() ?: providers.getValue(layer)[id]?.invoke()

    fun rowAt(x: Float, y: Float): RowRef? = find { it.contains(Offset(x, y)) }

    fun rowAtHeight(y: Float): RowRef? = find { y >= it.top && y < it.bottom }

    private fun find(matches: (Rect) -> Boolean): RowRef? = RowLayer.entries.firstNotNullOfOrNull { layer ->
        val coordMatch = coordinates.getValue(layer).entries.firstNotNullOfOrNull { (id, coords) ->
            coords.windowBounds()?.let { bounds -> if (matches(bounds)) RowRef(layer, id) else null }
        }
        coordMatch ?: providers.getValue(layer).entries.firstNotNullOfOrNull { (id, provider) ->
            provider()?.let { bounds -> if (matches(bounds)) RowRef(layer, id) else null }
        }
    }

    /** A row can be disposed between the touch and this read; its coordinates are then detached and refuse. */
    private fun LayoutCoordinates.windowBounds(): Rect? =
        if (isAttached) runCatching { boundsInWindow() }.getOrNull() else null
}
