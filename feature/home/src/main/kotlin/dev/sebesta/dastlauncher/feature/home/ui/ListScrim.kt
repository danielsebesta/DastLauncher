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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.motion.motionDurationScale
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import kotlinx.coroutines.CancellationException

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
    val visible: Float get() = scrimVisibleDuringBack(fraction.value, backProgress)

    /** Past half way, content on the scrim takes the surface roles instead of the on-wallpaper ones. */
    val coversWallpaper: Boolean by derivedStateOf { visible > ON_SCRIM_FROM }
}

/**
 * Remembers and animates [ListScrim] against [open].
 *
 * `Animatable.animateTo` with `MaterialTheme.motionScheme.defaultEffectsSpec()` scales with
 * `Settings.Global.ANIMATOR_DURATION_SCALE` via Compose's `MotionDurationScale`, and snaps immediately when the scale
 * is `0` or [reducedMotion] is true.
 */
@Composable
internal fun rememberListScrim(open: Boolean, reducedMotion: Boolean): ListScrim {
    val scrim = remember { ListScrim() }
    val spec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    LaunchedEffect(open, reducedMotion) {
        val target = if (open) 1f else 0f
        if (reducedMotion || coroutineContext.motionDurationScale() <= 0f) {
            scrim.fraction.snapTo(target)
        } else {
            scrim.fraction.animateTo(target, spec)
        }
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
 * gesture. While the gesture is in progress the scrim and the column follow it toward rest; with reduced motion the
 * commit is instant and there is no mid-gesture preview. On older APIs without progressive events the Flow completes
 * at once and [HomeColumnState.returnToRest] runs, matching the previous BackHandler commit.
 */
@Composable
internal fun ListBackHandler(column: HomeColumnState, scrim: ListScrim) {
    // Stays true for the whole gesture so scrolling the column toward rest cannot disable this handler mid-swipe.
    var previewing by remember { mutableStateOf(false) }
    PredictiveBackHandler(enabled = previewing || column.listOpen || !column.atRest) { progress ->
        previewing = true
        val startIndex = column.listState.firstVisibleItemIndex
        val startOffset = column.listState.firstVisibleItemScrollOffset
        val previewColumn = !column.atRest || startIndex > 0 || startOffset > 0
        try {
            progress.collect { event ->
                if (column.reducedMotion) return@collect
                if (column.listOpen) scrim.backProgress = event.progress
                if (previewColumn) {
                    val preview = columnBackPreviewScroll(event.progress, startIndex, startOffset)
                    column.listState.requestScrollToItem(preview.index, preview.offset)
                }
            }
            if (column.listOpen) {
                scrim.fraction.snapTo(scrim.visible)
                scrim.backProgress = 0f
            }
            column.returnToRest(animated = !column.reducedMotion)
        } catch (cancelled: CancellationException) {
            if (previewColumn && !column.reducedMotion) {
                column.listState.requestScrollToItem(startIndex, startOffset)
            }
            throw cancelled
        } finally {
            scrim.backProgress = 0f
            previewing = false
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
