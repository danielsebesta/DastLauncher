package dev.sebesta.dastlauncher.feature.usagebreaker.logic

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.ceil
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

enum class BreathPhase {
    Inhale,
    Exhale,
}

class BreakerCountdown(
    val duration: Duration = DEFAULT_DURATION,
) {
    init {
        require(duration > Duration.ZERO) { "The pause must last longer than nothing." }
    }

    var elapsed: Duration by mutableStateOf(Duration.ZERO)
        private set

    val remaining: Duration
        get() = (duration - elapsed).coerceAtLeast(Duration.ZERO)

    val isFinished: Boolean
        get() = remaining == Duration.ZERO

    val canOpenAnyway: Boolean
        get() = isFinished

    val progress: Float
        get() = (elapsed / duration).toFloat().coerceIn(0f, 1f)

    val remainingSeconds: Int
        get() = ceil(remaining.inWholeMilliseconds.toDouble() / MILLISECONDS_PER_SECOND).toInt()

    val breathPhase: BreathPhase
        get() = if ((elapsed / BREATH_HALF_CYCLE).toInt() % PHASES_PER_CYCLE == 0) {
            BreathPhase.Inhale
        } else {
            BreathPhase.Exhale
        }

    fun tick(by: Duration) {
        require(by >= Duration.ZERO) { "Time does not run backwards." }
        elapsed = (elapsed + by).coerceAtMost(duration)
    }

    fun reset() {
        elapsed = Duration.ZERO
    }

    fun breathScale(reducedMotion: Boolean): Float {
        if (reducedMotion) return STILL_SCALE
        val withinHalf = (elapsed - BREATH_HALF_CYCLE * (elapsed / BREATH_HALF_CYCLE).toInt()) / BREATH_HALF_CYCLE
        val grown = (BREATH_MIN_SCALE + (BREATH_MAX_SCALE - BREATH_MIN_SCALE) * withinHalf.toFloat())
        return if (breathPhase == BreathPhase.Inhale) grown else BREATH_MAX_SCALE + BREATH_MIN_SCALE - grown
    }

    companion object {
        val DEFAULT_DURATION: Duration = 5.seconds

        val BREATH_HALF_CYCLE: Duration = 2.seconds

        val TICK_INTERVAL: Duration = 100.milliseconds

        private const val PHASES_PER_CYCLE = 2
        private const val MILLISECONDS_PER_SECOND = 1000.0
        private const val STILL_SCALE = 1f
        private const val BREATH_MIN_SCALE = 1f
        private const val BREATH_MAX_SCALE = 1.15f
    }
}
