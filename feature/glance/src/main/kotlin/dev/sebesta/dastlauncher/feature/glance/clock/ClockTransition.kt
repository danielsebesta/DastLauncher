package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

internal data class ClockTransition(
    val text: String,
    val leaving: String?,
    val progress: Animatable<Float, AnimationVector1D>,
)

@Composable
internal fun rememberClockTransition(
    text: String,
    reducedMotion: Boolean,
    effectsSpec: FiniteAnimationSpec<Float>,
): ClockTransition {
    var leaving by remember { mutableStateOf<String?>(null) }
    var target by remember { mutableStateOf(text) }
    val progress = remember { Animatable(1f) }
    LaunchedEffect(text, reducedMotion) {
        if (reducedMotion) {
            leaving = null
            target = text
            progress.snapTo(1f)
            return@LaunchedEffect
        }
        if (text == target) return@LaunchedEffect
        leaving = target
        target = text
        if (progress.value >= 1f) progress.snapTo(0f)
        progress.animateTo(1f, effectsSpec)
        leaving = null
    }
    return ClockTransition(target, leaving, progress)
}
