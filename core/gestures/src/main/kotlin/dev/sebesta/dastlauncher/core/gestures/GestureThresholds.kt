package dev.sebesta.dastlauncher.core.gestures

/** Fixed recognition distances and speeds from the gestures spec. Platform timings come from the caller. */
object GestureThresholds {
    const val VERTICAL_DISTANCE_DP = 72f
    const val VERTICAL_FLING_DISTANCE_DP = 24f
    const val VERTICAL_FLING_SPEED_DP_PER_S = 1000f
    const val ROW_DISTANCE_DP = 72f
    const val AXIS_DOMINANCE_RATIO = 2f
    const val ROW_AXIS_DOMINANCE_RATIO = 1.5f
    const val HOME_BINDING_DEBOUNCE_MS = 500L
}
