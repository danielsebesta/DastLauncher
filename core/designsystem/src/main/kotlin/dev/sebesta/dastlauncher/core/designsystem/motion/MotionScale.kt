package dev.sebesta.dastlauncher.core.designsystem.motion

import androidx.compose.ui.MotionDurationScale
import kotlin.coroutines.CoroutineContext
import kotlin.math.roundToInt
import kotlin.time.Duration

/**
 * Scales [duration] by the system's [MotionDurationScale.scaleFactor] (driven by
 * `Settings.Global.ANIMATOR_DURATION_SCALE` in Compose's recomposer context).
 *
 * Returns [Duration.ZERO] when [reducedMotion] is true or [scaleFactor] is `<= 0f`, half at `0.5f`, and full at `1f`.
 */
fun scaledMotionDuration(
    duration: Duration,
    scaleFactor: Float,
    reducedMotion: Boolean = false,
): Duration = when {
    reducedMotion || scaleFactor <= 0f -> Duration.ZERO
    else -> duration * scaleFactor.toDouble()
}

/**
 * Integer-millisecond counterpart of [scaledMotionDuration] for timing APIs that take milliseconds.
 */
fun scaledMotionDurationMillis(
    durationMillis: Int,
    scaleFactor: Float,
    reducedMotion: Boolean = false,
): Int = when {
    reducedMotion || scaleFactor <= 0f -> 0
    else -> (durationMillis * scaleFactor).roundToInt().coerceAtLeast(0)
}

/**
 * Reads [MotionDurationScale.scaleFactor] from this coroutine context, defaulting to `1f` when absent.
 *
 * Compose's `WindowRecomposer` populates [MotionDurationScale] from `Settings.Global.ANIMATOR_DURATION_SCALE`, so
 * `spring` and `tween` specs scale automatically and snap when the system scale is `0`.
 */
fun CoroutineContext.motionDurationScale(): Float = this[MotionDurationScale]?.scaleFactor ?: 1f
