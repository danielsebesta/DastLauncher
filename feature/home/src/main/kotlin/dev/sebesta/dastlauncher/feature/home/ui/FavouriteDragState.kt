package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.sebesta.dastlauncher.feature.home.reorder.FavouriteDragMachine
import kotlin.math.abs

@Stable
internal class FavouriteDragState {
    var draggedKey by mutableStateOf<String?>(null)
        private set

    var previewKeys by mutableStateOf<List<String>?>(null)
        private set

    private var translationY by mutableFloatStateOf(0f)

    private var draggingState by mutableStateOf(false)
    private var machine: FavouriteDragMachine? = null
    private var originalKeys: List<String> = emptyList()
    private var baseKeys: List<String> = emptyList()

    private var settling by mutableStateOf<Settling?>(null)

    val landing = RowLanding()

    val armed: Boolean get() = draggedKey != null

    val dragging: Boolean get() = draggingState

    val rowsMove: Boolean get() = dragging || landing.row != null

    fun order(keys: List<String>): List<String> = previewKeys ?: settling?.takeIf { it.from == keys }?.to ?: keys

    fun sync(keys: List<String>) {
        if (settling?.from?.equals(keys) == false) settling = null
    }

    fun begin(key: String, stateKeys: List<String>, heights: List<Float>): Boolean {
        val keys = order(stateKeys)
        val fromIndex = keys.indexOf(key)
        if (fromIndex < 0 || keys.size != heights.size) return false
        machine = FavouriteDragMachine(keys.size, fromIndex, heights, armThreshold = 0f)
        draggingState = true
        originalKeys = keys
        baseKeys = stateKeys
        draggedKey = key
        previewKeys = keys
        landing.end()
        translationY = 0f
        return true
    }

    fun dragTo(totalDisplacementY: Float): Int {
        val active = machine ?: return 0
        val previousTarget = active.targetIndex
        val target = active.onDrag(totalDisplacementY)
        translationY = active.draggedTranslationY()
        previewKeys = previewOf(target)
        return abs(target - previousTarget)
    }

    fun translationOf(key: String): Float =
        if (key == draggedKey && dragging) translationY else landing.offsetOf(key)

    fun liftOf(key: String): Float = when {
        !isDragged(key) -> 0f
        dragging -> 1f
        else -> landing.lift
    }

    fun isDragged(key: String): Boolean = key == if (dragging) draggedKey else landing.row?.key

    fun commit(): Pair<String, String>? {
        val move = machine?.commit()?.let { (from, to) ->
            settling = Settling(baseKeys, previewOf(to))
            originalKeys[from] to originalKeys[to]
        }
        release(landingDistance = translationY)
        return move
    }

    fun cancel() {
        val displacement = machine?.displacementY ?: 0f
        machine?.cancel()
        release(landingDistance = displacement)
    }

    private fun release(landingDistance: Float) {
        draggedKey?.let { landing.begin(it, landingDistance) }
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
