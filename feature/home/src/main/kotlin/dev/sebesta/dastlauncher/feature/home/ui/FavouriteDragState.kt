package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.sebesta.dastlauncher.feature.home.reorder.FavouriteDragMachine

/**
 * The favourites drag as the column sees it: a local preview order and the dragged row's offset, while
 * [FavouriteDragMachine] decides the target slot. Only [commit] writes through, as the one
 * `HomeEvent.Reorder` the gesture ends with; [cancel] leaves the block exactly as it was.
 */
@Stable
internal class FavouriteDragState {
    /** The row being dragged, by its arbiter key; null while no drag is armed. */
    var draggedKey by mutableStateOf<String?>(null)
        private set

    /** The favourites in preview order by key, while a drag is armed; null at rest. */
    var previewKeys by mutableStateOf<List<String>?>(null)
        private set

    private var translationY by mutableFloatStateOf(0f)

    /** [dragging] as snapshot state, so a row can derive its own dragged-ness instead of polling the machine. */
    private var draggingState by mutableStateOf(false)
    private var machine: FavouriteDragMachine? = null
    private var originalKeys: List<String> = emptyList()
    private var baseKeys: List<String> = emptyList()

    /** A dropped order the store has not echoed yet: shown in place of [Settling.from] until it does. */
    private var settling by mutableStateOf<Settling?>(null)

    /** True while a favourite row is armed or being dragged; the column shows the preview order then. */
    val armed: Boolean get() = draggedKey != null

    /** True once the finger has moved far enough to count as a drag rather than a hold. */
    val dragging: Boolean get() = draggingState

    /** The order to show for the block the state calls [keys]: the drag's preview, a drop still settling, or it. */
    fun order(keys: List<String>): List<String> = previewKeys ?: settling?.takeIf { it.from == keys }?.to ?: keys

    /** Forgets a dropped order once the state has moved on, so it can never be shown over a later block. */
    fun sync(keys: List<String>) {
        if (settling?.from?.equals(keys) == false) settling = null
    }

    fun arm(key: String, stateKeys: List<String>, heights: List<Float>, armThreshold: Float): Boolean {
        val keys = order(stateKeys)
        val fromIndex = keys.indexOf(key)
        if (fromIndex < 0 || keys.size != heights.size) return false
        machine = FavouriteDragMachine(keys.size, fromIndex, heights, armThreshold)
        draggingState = false
        originalKeys = keys
        baseKeys = stateKeys
        draggedKey = key
        previewKeys = keys
        translationY = 0f
        return true
    }

    /** Feed the finger's total displacement. True only on the move that turns the hold into a drag. */
    fun dragTo(totalDisplacementY: Float): Boolean {
        val active = machine ?: return false
        val wasDragging = active.dragging
        val target = active.onDrag(totalDisplacementY)
        draggingState = active.dragging
        translationY = active.draggedTranslationY()
        previewKeys = previewOf(target)
        return active.dragging && !wasDragging
    }

    /** How far row [key] is drawn from its slot while dragging; every other row draws in its slot. */
    fun translationOf(key: String): Float = if (key == draggedKey && dragging) translationY else 0f

    fun isDragged(key: String): Boolean = key == draggedKey && dragging

    /**
     * The one write-through move for this drag, as the keys of the moved row and of the row whose place it takes,
     * or null; the drag is over either way. The dropped order stays on screen until the state catches up.
     */
    fun commit(): Pair<String, String>? {
        val move = machine?.commit()?.let { (from, to) ->
            settling = Settling(baseKeys, previewOf(to))
            originalKeys[from] to originalKeys[to]
        }
        clear()
        return move
    }

    /** End the drag without writing anything: the preview order falls away and the block stands. */
    fun cancel() {
        machine?.cancel()
        clear()
    }

    /** Forget an armed drag that ended as a plain long-press, so nothing previews afterwards. */
    fun clearArmed(key: String) {
        if (draggedKey == key) clear()
    }

    private fun clear() {
        machine = null
        draggingState = false
        draggedKey = null
        previewKeys = null
        translationY = 0f
    }

    private fun previewOf(target: Int): List<String> {
        val active = machine ?: return originalKeys
        return originalKeys.toMutableList().apply { add(target, removeAt(active.fromIndex)) }
    }

    private data class Settling(val from: List<String>, val to: List<String>)
}
