package dev.sebesta.dastlauncher.core.gestures

internal class ActivePointer(
    val startX: Float,
    val startY: Float,
    val startTimeMs: Long,
    val context: GestureTouchContext,
    var lastX: Float,
    var lastY: Float,
    var lastTimeMs: Long,
    var pastSlop: Boolean = false,
    var axis: GestureAxis = GestureAxis.Undecided,
    var thresholdArmed: Boolean = false,
    var everArmed: Boolean = false,
    var armedGesture: ConfigurableGesture? = null,
    var longPressFired: Boolean = false,
    var consumed: Boolean = false,
)
