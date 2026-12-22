package dev.sebesta.dastlauncher.feature.settings.onboarding.ui.demo

import androidx.compose.animation.core.FastOutSlowInEasing

internal class GestureScene(private val lesson: GestureLesson, private val time: Float) {
    val fingerAlpha: Float get() = span(0.04f, 0.14f) * (1f - span(fingerLeaves, fingerLeaves + 0.08f))

    val press: Float
        get() = when (lesson) {
            GestureLesson.Tap -> span(0.18f, 0.24f) * (1f - span(0.3f, 0.36f))

            GestureLesson.Hold -> span(0.16f, 0.46f) * (1f - span(0.56f, 0.62f))

            GestureLesson.Swipe, GestureLesson.Reorder -> span(0.12f, 0.18f) *
                (1f - span(fingerLeaves, fingerLeaves + 0.06f))
        }

    val swipe: Float
        get() = if (lesson == GestureLesson.Swipe) span(0.2f, 0.42f) * (1f - span(0.46f, 0.56f)) else 0f

    val window: Float
        get() = if (lesson == GestureLesson.Tap) span(0.34f, 0.52f) * (1f - span(0.86f, 0.98f)) else 0f

    val popup: Float
        get() = if (lesson == GestureLesson.Swipe) span(0.4f, 0.54f) * (1f - span(0.9f, 0.98f)) else 0f

    val sheet: Float
        get() = if (lesson == GestureLesson.Hold) span(0.44f, 0.62f) * (1f - span(0.88f, 0.98f)) else 0f

    val handles: Float
        get() = if (lesson == GestureLesson.Reorder) span(0.02f, 0.12f) * (1f - span(0.9f, 0.98f)) else 0f

    val lifted: Float get() = if (lesson == GestureLesson.Reorder) span(0.3f, 0.6f) * (1f - span(0.92f, 1f)) else 0f

    private val fingerLeaves: Float
        get() = when (lesson) {
            GestureLesson.Tap -> 0.34f
            GestureLesson.Swipe -> 0.46f
            GestureLesson.Hold -> 0.58f
            GestureLesson.Reorder -> 0.7f
        }

    private fun span(from: Float, to: Float): Float =
        FastOutSlowInEasing.transform(((time - from) / (to - from)).coerceIn(0f, 1f))
}
