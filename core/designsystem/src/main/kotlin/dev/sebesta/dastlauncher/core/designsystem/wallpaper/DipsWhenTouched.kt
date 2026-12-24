package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

@Composable
internal fun Modifier.dipsWhenTouched(touch: RowTouch): Modifier {
    if (DastTheme.reducedMotion) return this
    val scale = animateFloatAsState(
        targetValue = if (touch.isShown) TOUCHED_SCALE else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "dipsWhenTouched",
    )
    return graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}

private const val TOUCHED_SCALE = 0.92f
