package dev.sebesta.dastlauncher.core.gestures

import dev.sebesta.dastlauncher.core.model.ThumbSide

/**
 * Facts about the surface under the finger at touch-down.
 *
 * [canScrollUp] / [canScrollDown] are evaluated once at down: a list that can scroll that way owns the touch for
 * the whole gesture, even if it hits the end mid-drag.
 */
data class GestureTouchContext(
    val origin: TouchOrigin,
    val canScrollUp: Boolean = false,
    val canScrollDown: Boolean = false,
    val thumbSide: ThumbSide = ThumbSide.Right,
)
