package dev.sebesta.dastlauncher.core.designsystem.motion

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween

suspend fun playDemo(millis: Int, onProgress: (Float) -> Unit) =
    animate(0f, 1f, animationSpec = tween(millis, easing = LinearEasing)) { progress, _ -> onProgress(progress) }
