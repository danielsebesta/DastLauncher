package dev.sebesta.dastlauncher.core.gestures

import dev.sebesta.dastlauncher.core.model.ThumbSide

data class GestureTouchContext(
    val origin: TouchOrigin,
    val canScrollUp: Boolean = false,
    val canScrollDown: Boolean = false,
    val thumbSide: ThumbSide = ThumbSide.Right,
)
