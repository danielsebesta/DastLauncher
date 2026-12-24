package dev.sebesta.dastlauncher.core.ui.rail

import kotlin.math.ceil
import kotlin.math.min

internal class RailDots private constructor(
    private val dotted: BooleanArray,
    val letterPitch: Float,
    val symbolPitch: Float,
) {
    fun isDot(index: Int): Boolean = dotted.getOrElse(index) { false }

    companion object {
        fun of(kinds: List<RailEntryKind>, pitch: Float, tightestPitch: Float, letterPitch: Float): RailDots {
            val step = if (pitch < tightestPitch) ceil(letterPitch / pitch).toInt() else 1
            val letters = kinds.indices.filter { kinds[it].isLetter }
            val dotted = BooleanArray(kinds.size)
            if (step <= 1 || letters.size <= 2) return RailDots(dotted, pitch, pitch)
            letters.forEachIndexed { position, index ->
                val fromEnd = letters.lastIndex - position
                val isEnd = position == 0 || fromEnd == 0
                dotted[index] = !isEnd && (position % step != 0 || fromEnd < step)
            }
            return RailDots(dotted, min(step.toFloat(), LETTER_ROOM) * pitch, SYMBOL_ROOM * pitch)
        }

        private const val LETTER_ROOM = 1.3f
        private const val SYMBOL_ROOM = 0.8f
    }
}

private val RailEntryKind.isLetter: Boolean
    get() = this == RailEntryKind.Section || this == RailEntryKind.Symbols
