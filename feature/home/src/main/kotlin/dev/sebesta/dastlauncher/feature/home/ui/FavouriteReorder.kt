package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.gestures.ScrollableState
import dev.sebesta.dastlauncher.core.ui.rail.RailHaptics
import dev.sebesta.dastlauncher.core.ui.rail.TickStrength

internal class FavouriteReorder(
    private val bounds: RowBoundsRegistry,
    private val haptics: RailHaptics,
    private val drag: FavouriteDragState,
    listState: ScrollableState,
    private val keys: () -> List<String>,
    private val onMoved: (movedKey: String, anchorKey: String) -> Unit,
) {
    private var offsetY = 0f

    val autoScroll = ReorderAutoScroll(listState) { scrolled ->
        offsetY += scrolled
        follow()
    }

    fun begin(key: String) {
        val stored = keys()
        val ownHeight = heightOf(key) ?: return
        val heights = drag.order(stored).map { heightOf(it) ?: ownHeight }
        if (!drag.begin(key, stored, heights)) return
        offsetY = 0f
        haptics.tick(TickStrength.Letter)
    }

    fun move(key: String, deltaY: Float) {
        if (drag.draggedKey != key) return
        offsetY += deltaY
        follow()
        autoScroll.follow { centreOf(key) }
    }

    fun end(key: String) {
        if (drag.draggedKey != key) return
        autoScroll.stop()
        drag.commit()?.let { (moved, anchor) -> onMoved(moved, anchor) }
    }

    fun cancel(key: String) {
        if (drag.draggedKey == key) reset()
    }

    fun reset() {
        autoScroll.stop()
        drag.cancel()
    }

    private fun follow() {
        repeat(drag.dragTo(offsetY)) { haptics.tick(TickStrength.Letter) }
    }

    private fun heightOf(key: String): Float? = bounds.boundsOf(RowLayer.Favourites, key)?.height

    private fun centreOf(key: String): Float? =
        bounds.boundsOf(RowLayer.Favourites, key)
            ?.takeIf { drag.draggedKey == key }
            ?.center?.y
}
