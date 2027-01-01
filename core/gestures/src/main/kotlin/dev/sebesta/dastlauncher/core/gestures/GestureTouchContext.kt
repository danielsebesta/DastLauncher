package dev.sebesta.dastlauncher.core.gestures

import dev.sebesta.dastlauncher.core.model.ThumbSide

data class GestureTouchContext(
    val origin: TouchOrigin,
    val thumbSide: ThumbSide = ThumbSide.Right,
)
