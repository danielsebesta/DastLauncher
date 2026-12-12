package dev.sebesta.dastlauncher.feature.home.arbiter

import dev.sebesta.dastlauncher.feature.home.data.ThumbSide

/** Distances are in pixels. */
internal data class ArbiterConfig(
    val slop: Float,
    val swipeArmDistance: Float,
    val thumbSide: ThumbSide,
    val horizontalBias: Float = DEFAULT_HORIZONTAL_BIAS,
) {
    companion object {
        const val DEFAULT_HORIZONTAL_BIAS = 1.5f
    }
}
