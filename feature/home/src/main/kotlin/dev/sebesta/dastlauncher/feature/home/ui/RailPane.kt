package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.util.lerp
import dev.sebesta.dastlauncher.core.designsystem.component.LetterBubble
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialSlideInHorizontally
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialSlideOutHorizontally
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.rail.RailEntry
import dev.sebesta.dastlauncher.feature.home.rail.RailWaveFrame
import kotlin.math.max

private const val BUBBLE_HIDDEN_SCALE = 0.8f

/** The rail and its bubble: one of the expressive moments, so they take the expressive motion scheme. */
@Composable
internal fun RailPane(scene: HomeScene, showTeachHint: Boolean, onEvent: (HomeEvent) -> Unit) {
    ExpressiveMotion {
        CommittedRail(scene)
        SelectedEntryBubble(scene)
        val effects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
        val spatial = MaterialTheme.motionScheme.fastSpatialSpec<IntOffset>()
        // The coach mark travels in from the rail edge it teaches and back out the same way. The home surface
        // pins its layout direction, so the thumb side is the physical side here in RTL too.
        val teachTravel = if (scene.state.preferences.thumbSide == ThumbSide.Right) 1 else -1
        // The first-run coach mark sits over the glyphs it teaches (parity O4); it takes no touches.
        AnimatedVisibility(
            visible = showTeachHint,
            enter = spatialSlideInHorizontally(effects, spatial) { fullWidth ->
                teachTravel * fullWidth /
                    TEACH_SLIDE_DIVISOR
            },
            exit = spatialSlideOutHorizontally(effects, spatial) { fullWidth ->
                teachTravel * fullWidth /
                    TEACH_SLIDE_DIVISOR
            },
            label = "rail teach hint",
        ) {
            RailTeachHint(
                layout = scene.metrics.layout,
                onFinish = { onEvent(HomeEvent.RailTeachDismissed) },
            )
        }
    }
}

/**
 * The rail at the entry the column shows. Its own scope, so a letter step while the column scrolls or the rail scrubs
 * recomposes the rail alone, not the whole surface.
 */
@Composable
private fun CommittedRail(scene: HomeScene) {
    AlphabetRail(
        entries = scene.entries,
        layout = scene.metrics.layout,
        controller = scene.gestures.controller,
        committedEntry = scene.column.shownEntry,
        onJump = scene.column::jumpTo,
        restVisibility = if (scene.state.preferences.showAlphabetOnHome) {
            { 1f }
        } else {
            { scene.scrim.visible }
        },
    )
}

/**
 * The bubble at the entry under the finger, in its own scope for the same reason as [CommittedRail]: it recomposes
 * only when the selected entry changes, never while the finger moves.
 */
@Composable
private fun SelectedEntryBubble(scene: HomeScene) {
    val controller = scene.gestures.controller
    val entry = scene.entries.getOrNull(controller.selectedEntry.intValue) ?: return
    RailLetterBubble(
        entry = entry,
        controller = controller,
        thumbSideIsRight = scene.state.preferences.thumbSide == ThumbSide.Right,
    )
}

/**
 * The compact bubble that names the selected entry, level with its glyph and a clear gap beside it, toward the middle
 * (spec rule 28). Its place, size and opacity are read in the graphics layer from the same [RailWaveFrame] the rail
 * draws, so it follows the finger in the same frame with no spring of its own; it appears and goes with the wave's
 * reveal. It stays inside the window less its system bars.
 */
@Composable
private fun RailLetterBubble(entry: RailEntry, controller: RailController, thumbSideIsRight: Boolean) {
    val density = LocalDensity.current
    val fallbackDiameter = with(density) { Sizes.LetterBubbleCompact.toPx() }
    val windowHeight = LocalWindowInfo.current.containerSize.height.toFloat()
    val topBar = WindowInsets.statusBars.getTop(density).toFloat()
    val bottomBar = WindowInsets.navigationBars.getBottom(density).toFloat()
    val glyphColor = MaterialTheme.colorScheme.onPrimaryContainer
    val origin = TransformOrigin(if (thumbSideIsRight) 1f else 0f, BUBBLE_ORIGIN_Y)
    LetterBubble(
        letter = entry.label,
        compact = true,
        glyph = railEntryGlyph(entry.kind, glyphColor),
        modifier = Modifier
            .onSizeChanged { controller.bubbleDiameter.floatValue = max(it.width, it.height).toFloat() }
            .graphicsLayer {
                val reveal = controller.strength.value.coerceIn(0f, 1f)
                alpha = reveal
                if (reveal <= 0f) return@graphicsLayer
                val measured = controller.bubbleDiameter.floatValue
                val diameter = if (measured > 0f) measured else fallbackDiameter
                val placement = controller.frame(fallbackDiameter).bubble(
                    index = controller.selectedEntry.intValue,
                    diameter = diameter,
                    minY = topBar,
                    maxY = windowHeight - bottomBar,
                )
                translationX = placement.centerX - size.width / 2f
                translationY = placement.centerY - size.height / 2f
                val scale = lerp(BUBBLE_HIDDEN_SCALE, 1f, reveal)
                scaleX = scale
                scaleY = scale
                transformOrigin = origin
            },
    )
}

private const val BUBBLE_ORIGIN_Y = 0.5f

private const val TEACH_SLIDE_DIVISOR = 4
