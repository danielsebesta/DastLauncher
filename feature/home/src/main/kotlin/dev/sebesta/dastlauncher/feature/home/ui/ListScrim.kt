package dev.sebesta.dastlauncher.feature.home.ui

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.gestures.stopScroll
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

private const val ON_SCRIM_FROM = 0.5f

@Stable
internal class ListScrim {
    val fraction = Animatable(0f)

    var backProgress by mutableFloatStateOf(0f)

    var opening by mutableStateOf(false)

    private var leftAt by mutableFloatStateOf(1f)

    val visible: Float get() = fraction.value * (1f - backProgress.coerceIn(0f, 1f))

    val listAlpha: Float get() = if (opening) leftAt * (1f - backProgress.coerceIn(0f, 1f)) else visible

    suspend fun close() = fraction.snapTo(0f)

    suspend fun leaveAsPreviewed() {
        val shown = listAlpha
        fraction.snapTo(visible)
        leftAt = shown
        backProgress = 0f
    }

    fun settle() {
        leftAt = 1f
    }

    val coversWallpaper: Boolean by derivedStateOf { visible > ON_SCRIM_FROM }

    val carriesText: Boolean by derivedStateOf { (opening && listAlpha == 1f) || coversWallpaper }
}

@Composable
internal fun rememberListScrim(column: HomeColumnState, reducedMotion: Boolean): ListScrim {
    val scrim = remember { ListScrim() }
    ListScrimEffect(column, scrim, reducedMotion)
    return scrim
}

@Composable
private fun ListScrimEffect(column: HomeColumnState, scrim: ListScrim, reducedMotion: Boolean) {
    val open = column.coversHome
    val active = column.azTransition.active
    val closing = column.azTransition.showingAz
    val spec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    SideEffect { scrim.opening = open || closing }
    LaunchedEffect(open, active, closing, reducedMotion) {
        if (!closing) scrim.settle()
        val target = if (open && !active) 1f else 0f
        if (reducedMotion || coroutineContext.motionDurationScale() <= 0f) {
            scrim.fraction.snapTo(target)
        } else {
            scrim.fraction.animateTo(target, spec)
        }
    }
}

@Composable
internal fun ListBackHandler(column: HomeColumnState, scrim: ListScrim) {
    var previewing by remember { mutableStateOf(false) }
    PredictiveBackHandler(enabled = previewing || column.listOpen || !column.atRest) { progress ->
        previewing = true
        try {
            if (column.listState.isScrollInProgress) column.listState.stopScroll(MutatePriority.PreventUserInput)
            progress.collect { event ->
                if (column.listOpen && !column.reducedMotion) scrim.backProgress = event.progress
            }
            if (column.listOpen) scrim.leaveAsPreviewed()
            column.returnToRest(animated = !column.reducedMotion)
        } finally {
            scrim.backProgress = 0f
            previewing = false
        }
    }
}
