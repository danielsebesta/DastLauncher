package dev.sebesta.dastlauncher.feature.usagebreaker

import androidx.compose.runtime.Stable
import dev.sebesta.dastlauncher.feature.usagebreaker.logic.BreakerCountdown
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

@Stable
interface BreathMotion {
    fun openness(layer: Int): Float

    fun turn(): Float

    fun progress(): Float

    data class Still(private val openness: Float, private val progress: Float = 1f) : BreathMotion {
        override fun openness(layer: Int): Float = openness

        override fun turn(): Float = 0f

        override fun progress(): Float = progress
    }
}

internal class CountdownMotion(
    private val countdown: BreakerCountdown,
    private val reducedMotion: Boolean,
) : BreathMotion {
    override fun openness(layer: Int): Float = if (reducedMotion) {
        STILL_OPENNESS
    } else {
        countdown.breathing.opennessAt((countdown.elapsed - LAYER_LAG * layer).coerceAtLeast(Duration.ZERO))
    }

    override fun turn(): Float = if (reducedMotion) 0f else countdown.progress

    override fun progress(): Float = countdown.progress

    private companion object {
        const val STILL_OPENNESS = 0.6f
        val LAYER_LAG = 140.milliseconds
    }
}
