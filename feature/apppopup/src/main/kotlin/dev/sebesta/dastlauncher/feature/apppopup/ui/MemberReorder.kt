package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.sebesta.dastlauncher.feature.apppopup.FolderMember
import kotlin.math.abs

@Stable
internal class MemberReorder {
    private val heights = HashMap<String, Int>()
    private var before: List<String> = emptyList()
    private var drags = 0
    private var preview by mutableStateOf<List<String>?>(null)
    private var offset by mutableFloatStateOf(0f)

    var draggedId by mutableStateOf<String?>(null)
        private set

    fun orderOf(members: List<FolderMember>): List<FolderMember> {
        val byId = members.associateBy { it.id }
        return preview?.takeIf { it.size == members.size }?.mapNotNull(byId::get)?.takeIf { it.size == members.size }
            ?: members
    }

    fun sync(stored: List<String>) {
        val shown = preview ?: return
        if (draggedId == null && (shown == stored || shown.toSet() != stored.toSet())) preview = null
    }

    fun measured(id: String, height: Int) {
        heights[id] = height
    }

    fun offsetOf(id: String): Float = if (id == draggedId) offset else 0f

    fun begin(id: String, shown: List<String>) {
        before = shown
        preview = shown
        offset = 0f
        draggedId = id
        drags++
    }

    fun drag(amount: Float): Int {
        offset += amount
        var crossed = 0
        while (crossPlace()) crossed++
        return crossed
    }

    fun drop(): String? {
        val target = preview?.indexOf(draggedId) ?: return null
        val taken = before.getOrNull(target)?.takeIf { it != draggedId }
        if (taken == null) preview = null
        return taken
    }

    suspend fun settle(spec: AnimationSpec<Float>) {
        val settled = drags
        animate(offset, 0f, animationSpec = spec) { value, _ -> if (settled == drags) offset = value }
        if (settled == drags) draggedId = null
    }

    private fun crossPlace(): Boolean {
        val shown = preview.orEmpty()
        val from = shown.indexOf(draggedId)
        val to = if (offset < 0f) from - 1 else from + 1
        val height = shown.getOrNull(to)?.let(heights::get)
        if (height == null) offset = 0f
        if (height == null || abs(offset) <= height * CROSSED_SHARE) return false
        preview = shown.toMutableList().apply { add(to, removeAt(from)) }
        offset -= if (to > from) height else -height
        return true
    }
}

private const val CROSSED_SHARE = 0.6f
