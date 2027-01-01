package dev.sebesta.dastlauncher.feature.usagebreaker.logic

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.ceil
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

class BreakerCountdown(
    val duration: Duration = DEFAULT_DURATION,
) {
    init {
        require(duration > Duration.ZERO) { "The pause must last longer than nothing." }
    }

    val breathing = Breathing(duration)

    var elapsed: Duration by mutableStateOf(Duration.ZERO)
        private set

    val remaining: Duration
        get() = (duration - elapsed).coerceAtLeast(Duration.ZERO)

    val isFinished: Boolean
        get() = remaining == Duration.ZERO

    val progress: Float
        get() = (elapsed / duration).toFloat().coerceIn(0f, 1f)

    val remainingSeconds: Int
        get() = ceil(remaining.inWholeMilliseconds.toDouble() / MILLISECONDS_PER_SECOND).toInt()

    fun tick(by: Duration) {
        require(by >= Duration.ZERO) { "Time does not run backwards." }
        elapsed = (elapsed + by).coerceAtMost(duration)
    }

    companion object {
        val DEFAULT_DURATION: Duration = 5.seconds

        private const val MILLISECONDS_PER_SECOND = 1000.0
    }
}
