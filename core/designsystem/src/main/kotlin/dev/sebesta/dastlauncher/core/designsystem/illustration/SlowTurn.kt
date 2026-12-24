package dev.sebesta.dastlauncher.core.designsystem.illustration

import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.runtime.Composable
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember

@Composable
internal fun rememberSlowTurn(moving: Boolean): FloatState {
    val degrees = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(moving) {
        if (!moving) return@LaunchedEffect
        var last = withInfiniteAnimationFrameMillis { it }
        while (true) {
            withInfiniteAnimationFrameMillis { now ->
                degrees.floatValue = (degrees.floatValue + (now - last) * FULL_TURN / TURN_MILLIS) % FULL_TURN
                last = now
            }
        }
    }
    return degrees
}

private const val FULL_TURN = 360f
private const val TURN_MILLIS = 60_000f
