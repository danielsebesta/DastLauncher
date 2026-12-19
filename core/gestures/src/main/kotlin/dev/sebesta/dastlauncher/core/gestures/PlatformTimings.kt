package dev.sebesta.dastlauncher.core.gestures

data class PlatformTimings(
    val touchSlopDp: Float,
    val longPressTimeoutMs: Long,
    val doubleTapTimeoutMs: Long,
    val doubleTapSlopDp: Float,
)
