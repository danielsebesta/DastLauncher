package dev.sebesta.dastlauncher.feature.home.ui

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.motion.motionDurationScale
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.OnWallpaperColors
import kotlinx.coroutines.CancellationException

private const val ON_SCRIM_FROM = 0.5f

@Stable
internal class ListScrim {
    val fraction = Animatable(0f)

    var backProgress by mutableFloatStateOf(0f)

    var opening by mutableStateOf(false)

    val scrubVeil = Animatable(0f)

    val visible: Float get() = scrimVisibleDuringBack(fraction.value, backProgress)

    val listAlpha: Float get() = if (opening && backProgress == 0f) 1f else visible

    val solid: Float get() = visible * (1f - scrubVeil.value)

    val light: Float get() = visible * scrubVeil.value

    val coversWallpaper: Boolean by derivedStateOf { solid > ON_SCRIM_FROM }
}

@Composable
internal fun LightenWhileScrubbing(scrim: ListScrim, scrubbing: Boolean, reducedMotion: Boolean) {
    val spec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    LaunchedEffect(scrubbing, reducedMotion) {
        val target = if (scrubbing) 1f else 0f
        val nothingShownYet = scrubbing && scrim.visible < ON_SCRIM_FROM
        if (reducedMotion || nothingShownYet || coroutineContext.motionDurationScale() <= 0f) {
            scrim.scrubVeil.snapTo(target)
        } else {
            scrim.scrubVeil.animateTo(target, spec)
        }
    }
}

@Composable
internal fun rememberListScrim(open: Boolean, reducedMotion: Boolean): ListScrim {
    val scrim = remember { ListScrim() }
    val spec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    SideEffect { scrim.opening = open }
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

@Composable
internal fun ListScrimLayer(scrim: ListScrim, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.surfaceContainerLow
    val scrubColor = DastTheme.onWallpaperColors.scrubScrim()
    Box(
        modifier.fillMaxSize().drawBehind {
            val solid = scrim.solid * HomeTokens.LIST_SCRIM_ALPHA
            if (solid > 0f) drawRect(color, alpha = solid)
            val light = scrim.light
            if (light > 0f) drawRect(scrubColor, alpha = light)
        },
    )
}

private fun OnWallpaperColors.scrubScrim(): Color =
    scrim.copy(alpha = scrim.alpha.coerceAtLeast(HomeTokens.SCRUB_SCRIM_MIN_ALPHA))

@Composable
internal fun ListBackHandler(column: HomeColumnState, scrim: ListScrim) {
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
