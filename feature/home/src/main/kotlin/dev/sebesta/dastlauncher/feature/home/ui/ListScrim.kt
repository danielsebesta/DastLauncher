package dev.sebesta.dastlauncher.feature.home.ui

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme

private const val ON_SCRIM_FROM = 0.5f

/**
 * The solid Material You scrim under the open A–Z list (design brief section 5, layer 3). It fades in over the
 * effects spec when the list opens, follows a predictive back gesture down, and fades out when the list closes.
 */
@Stable
internal class ListScrim {
    val fraction = Animatable(0f)

    /** How far a predictive back gesture has gone, from 0 to 1. */
    var backProgress by mutableFloatStateOf(0f)

    /** How much of the scrim shows now, from 0 to 1. */
    val visible: Float get() = fraction.value * (1f - backProgress)

    /** Past half way, content on the scrim takes the surface roles instead of the on-wallpaper ones. */
    val coversWallpaper: Boolean by derivedStateOf { visible > ON_SCRIM_FROM }
}

@Composable
internal fun rememberListScrim(open: Boolean, reducedMotion: Boolean): ListScrim {
    val scrim = remember { ListScrim() }
    val spec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    LaunchedEffect(open, reducedMotion) {
        val target = if (open) 1f else 0f
        if (reducedMotion) scrim.fraction.snapTo(target) else scrim.fraction.animateTo(target, spec)
    }
    return scrim
}

/** Draws the scrim over the whole window, behind the list. */
@Composable
internal fun ListScrimLayer(scrim: ListScrim, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.surfaceContainerLow
    Box(
        modifier.fillMaxSize().drawBehind {
            val alpha = scrim.visible * HomeTokens.LIST_SCRIM_ALPHA
            if (alpha > 0f) drawRect(color, alpha = alpha)
        },
    )
}

/**
 * Back and predictive back close the open list and return a scrolled column to rest; at rest home takes no back
 * gesture. While the gesture is in progress the scrim follows it down.
 */
@Composable
internal fun ListBackHandler(column: HomeColumnState, scrim: ListScrim) {
    PredictiveBackHandler(enabled = column.listOpen || !column.atRest) { progress ->
        try {
            progress.collect { event -> if (column.listOpen) scrim.backProgress = event.progress }
            scrim.fraction.snapTo(scrim.visible)
            scrim.backProgress = 0f
            column.returnToRest()
        } finally {
            scrim.backProgress = 0f
        }
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun ListScrimLayerPreview() {
    DastLauncherTheme {
        val scrim = remember { ListScrim() }
        LaunchedEffect(scrim) { scrim.fraction.snapTo(1f) }
        ListScrimLayer(scrim)
    }
}
