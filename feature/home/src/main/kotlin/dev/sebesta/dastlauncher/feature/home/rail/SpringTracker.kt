package dev.sebesta.dastlauncher.feature.home.rail

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

internal class SpringTracker {
    var value: Float = 0f
        private set
    var velocity: Float = 0f
        private set

    fun snapTo(target: Float) {
        value = target
        velocity = 0f
    }

    fun advance(target: Float, seconds: Float, dampingRatio: Float, stiffness: Float): Boolean {
        val frequency = sqrt(stiffness)
        val damping = dampingRatio.coerceIn(0f, MAX_DAMPING)
        val decay = damping * frequency
        val swing = frequency * sqrt(1f - damping * damping)
        val from = value - target
        val sine = (velocity + decay * from) / swing
        val fade = exp(-decay * seconds)
        val cosAt = cos(swing * seconds)
        val sinAt = sin(swing * seconds)
        val distance = fade * (from * cosAt + sine * sinAt)
        velocity = fade * swing * (sine * cosAt - from * sinAt) - decay * distance
        value = target + distance
        val settled = abs(distance) < SETTLED_DISTANCE && abs(velocity) < SETTLED_VELOCITY
        if (settled) snapTo(target)
        return settled
    }

    private companion object {
        const val MAX_DAMPING = 0.999f
        const val SETTLED_DISTANCE = 0.25f
        const val SETTLED_VELOCITY = 8f
    }
}
