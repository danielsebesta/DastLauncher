package dev.sebesta.dastlauncher.core.designsystem.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

@Composable
fun Modifier.confirmationMotion(confirmed: Boolean, animateInitial: Boolean = false): Modifier {
    if (DastTheme.reducedMotion) return this
    val scale = remember { Animatable(if (confirmed && !animateInitial) 1f else INITIAL_SCALE) }
    val motion = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    LaunchedEffect(confirmed) {
        if (confirmed) scale.animateTo(1f, motion) else scale.snapTo(INITIAL_SCALE)
    }
    if (!confirmed) return this
    return graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}

private const val INITIAL_SCALE = 0.72f
