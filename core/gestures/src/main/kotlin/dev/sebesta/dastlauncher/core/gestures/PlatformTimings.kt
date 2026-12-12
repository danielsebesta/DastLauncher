package dev.sebesta.dastlauncher.core.gestures

/**
 * Touch constants from the platform, already converted to dp where needed.
 * Callers read them from `ViewConfiguration` (or a test double) so they follow density and user settings.
 */
data class PlatformTimings(
    val touchSlopDp: Float,
    val longPressTimeoutMs: Long,
    val doubleTapTimeoutMs: Long,
    val doubleTapSlopDp: Float,
)
