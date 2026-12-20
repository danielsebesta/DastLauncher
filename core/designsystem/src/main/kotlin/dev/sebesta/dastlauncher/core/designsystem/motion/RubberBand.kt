package dev.sebesta.dastlauncher.core.designsystem.motion

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sign

fun rubberBand(pull: Float, limit: Float): Float {
    if (limit <= 0f || pull == 0f) return 0f
    return sign(pull) * limit * (1f - exp(-abs(pull) / limit))
}
