package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import dev.sebesta.dastlauncher.core.ui.launch.IconPlace

internal enum class RowLayer(val iconPlace: IconPlace) {
    Favourites(IconPlace.Home),
    AppList(IconPlace.AppList),
}

internal data class RowRef(val layer: RowLayer, val id: String)

internal class RowBoundsRegistry {
    private val coordinates = RowLayer.entries.associateWith { HashMap<String, LayoutCoordinates>() }
    private val providers = RowLayer.entries.associateWith { HashMap<String, () -> Rect?>() }

    fun update(layer: RowLayer, id: String, coordinates: LayoutCoordinates) {
        this.coordinates.getValue(layer)[id] = coordinates
        providers.getValue(layer).remove(id)
    }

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

    fun rowBeside(position: Offset): RowRef? = RowLayer.entries.firstNotNullOfOrNull { layer ->
        val ids = coordinates.getValue(layer).keys + providers.getValue(layer).keys
        ids.mapNotNull { id -> boundsOf(layer, id)?.let { RowRef(layer, id) to it } }
            .filter { (_, bounds) -> position.y >= bounds.top && position.y < bounds.bottom }
            .minByOrNull { (_, bounds) -> bounds.horizontalDistanceTo(position.x) }
            ?.first
    }

    private fun find(matches: (Rect) -> Boolean): RowRef? = RowLayer.entries.firstNotNullOfOrNull { layer ->
        val coordMatch = coordinates.getValue(layer).entries.firstNotNullOfOrNull { (id, coords) ->
            coords.windowBounds()?.let { bounds -> if (matches(bounds)) RowRef(layer, id) else null }
        }
        coordMatch ?: providers.getValue(layer).entries.firstNotNullOfOrNull { (id, provider) ->
            provider()?.let { bounds -> if (matches(bounds)) RowRef(layer, id) else null }
        }
    }

    private fun Rect.horizontalDistanceTo(x: Float): Float = maxOf(left - x, x - right, 0f)

    private fun LayoutCoordinates.windowBounds(): Rect? =
        if (isAttached) runCatching { boundsInWindow() }.getOrNull() else null
}
