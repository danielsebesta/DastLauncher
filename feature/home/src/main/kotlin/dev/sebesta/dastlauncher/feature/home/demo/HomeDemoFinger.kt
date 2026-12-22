package dev.sebesta.dastlauncher.feature.home.demo

import androidx.compose.ui.geometry.Offset
import kotlin.math.PI
import kotlin.math.cos

internal object HomeDemoFinger {
    private const val FROM_ENTRY = 2f
    private const val PULL_SHARE = 0.42f

    fun entryAt(progress: Float, entries: Int): Float {
        val last = (entries - 2).coerceAtLeast(1).toFloat()
        val from = FROM_ENTRY.coerceAtMost(last)
        return from + (last - from) * there(progress)
    }

    fun position(progress: Float, width: Float, strip: Float, entryY: (Float) -> Float, entries: Int): Offset {
        val pull = width * PULL_SHARE * there(progress)
        return Offset(x = width - strip / 2f - pull, y = entryY(entryAt(progress, entries)))
    }

    private fun there(progress: Float): Float = (1f - cos(2f * PI.toFloat() * progress.coerceIn(0f, 1f))) / 2f
}
