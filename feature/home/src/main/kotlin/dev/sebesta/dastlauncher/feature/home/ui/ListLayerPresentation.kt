package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.data.AppSection
import dev.sebesta.dastlauncher.feature.home.list.ListLayerState
import dev.sebesta.dastlauncher.feature.home.list.isScrubbing
import dev.sebesta.dastlauncher.feature.home.list.visibleSection

/** How the list layer shows itself: how visible it is, which section it shows and whether the others are masked. */
internal class ListLayerPresentation(
    val section: Int?,
    val masked: Boolean,
    val alpha: State<Float>,
    val mask: Animatable<Float, AnimationVector1D>,
    val listState: LazyListState,
)

@Composable
internal fun rememberListLayerPresentation(state: HomeUiState.Ready, reducedMotion: Boolean): ListLayerPresentation {
    val effectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val layer = state.layer
    val section = layer.visibleSection
    val masked = layer.isScrubbing && section != null && state.preferences.maskWhileScrubbing
    val alpha = animateFloatAsState(
        targetValue = if (section != null) 1f else 0f,
        animationSpec = if (reducedMotion) snap() else effectsSpec,
        label = "listLayerAlpha",
    )
    val mask = remember { Animatable(0f) }
    val listState = rememberLazyListState()

    LaunchedEffect(masked, reducedMotion) {
        when {
            masked -> mask.snapTo(1f)
            reducedMotion -> mask.snapTo(0f)
            else -> mask.animateTo(0f, effectsSpec)
        }
    }
    ScrollToSection(layer, state.sections, listState)
    return ListLayerPresentation(section, masked, alpha, mask, listState)
}

/** Brings a newly selected section to the landing line once per layer change, and never while it is unchanged. */
@Composable
private fun ScrollToSection(layer: ListLayerState, sections: List<AppSection>, listState: LazyListState) {
    val starts = remember(sections) { sectionStartIndexes(sections) }
    val applied = remember { AppliedLayer() }
    SideEffect {
        val target = layer.visibleSection?.let { starts.getOrNull(it) }
        if (target == null) {
            applied.layer = null
        } else if (applied.layer != layer) {
            applied.layer = layer
            listState.requestScrollToItem(target)
        }
    }
}

private class AppliedLayer {
    var layer: ListLayerState? = null
}
