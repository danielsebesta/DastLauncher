package dev.sebesta.dastlauncher.core.designsystem.motion

import androidx.compose.ui.MotionDurationScale
import kotlin.coroutines.CoroutineContext
import kotlin.math.roundToInt
import kotlin.time.Duration

fun scaledMotionDuration(
    duration: Duration,
    scaleFactor: Float,
    reducedMotion: Boolean = false,
): Duration = when {
    reducedMotion || scaleFactor <= 0f -> Duration.ZERO
    else -> duration * scaleFactor.toDouble()
}

fun scaledMotionDurationMillis(
    durationMillis: Int,
    scaleFactor: Float,
    reducedMotion: Boolean = false,
): Int = when {
    reducedMotion || scaleFactor <= 0f -> 0
    else -> (durationMillis * scaleFactor).roundToInt().coerceAtLeast(0)
}

fun CoroutineContext.motionDurationScale(): Float = this[MotionDurationScale]?.scaleFactor ?: 1f
