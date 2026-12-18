package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector2D
import androidx.compose.animation.core.VectorConverter
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.component.LetterBubble
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.motion.RetainedAnimatedVisibility
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialFadeIn
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialFadeOut
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialSlideInHorizontally
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialSlideOutHorizontally
import dev.sebesta.dastlauncher.core.designsystem.motion.thumbEdgeOrigin
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.ProvideScrimContentColors
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeFolderEvent
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.arbiter.ArbiterConfig
import dev.sebesta.dastlauncher.feature.home.data.RowNotifications
import dev.sebesta.dastlauncher.feature.home.rail.BubbleLayout
import dev.sebesta.dastlauncher.feature.home.rail.RailEntry
import dev.sebesta.dastlauncher.feature.home.rail.RailEntryKind
import dev.sebesta.dastlauncher.feature.home.rail.RailLayout
import dev.sebesta.dastlauncher.feature.home.rail.WaveReach
import dev.sebesta.dastlauncher.feature.mediacard.MediaCard
import dev.sebesta.dastlauncher.feature.mediacard.MusicAppSuggestionCard
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.max
import kotlin.math.roundToInt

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

/** The bubble at the entry under the finger, in its own scope for the same reason as [CommittedRail]. */
@Composable
private fun SelectedEntryBubble(scene: HomeScene) {
    val controller = scene.gestures.controller
    RailLetterBubble(
        entry = scene.entries.getOrNull(controller.selectedEntry.intValue),
        layout = scene.metrics.layout,
        controller = controller,
        thumbSideIsRight = scene.state.preferences.thumbSide == ThumbSide.Right,
    )
}

@Composable
private fun rememberWaveReach(density: Density): WaveReach {
    val reducedEffects = DastTheme.reducedEffects
    return remember(density, reducedEffects) {
        WaveReach(
            base = with(density) { HomeTokens.WaveBase.toPx() },
            deadZone = with(density) { HomeTokens.WaveDeadZone.toPx() },
            cap = with(density) { HomeTokens.WaveCap.toPx() },
            share = waveShare(reducedEffects),
        )
    }
}

/**
 * The bubble that names the selected entry, kept inward of the wave and above the thumb (spec rule 28). The
 * design system draws it; home only places it, by the measured size of the bubble it actually draws, so the
 * placement clamps hold for the expressive bubble at every font scale.
 */
@Composable
private fun RailLetterBubble(
    entry: RailEntry?,
    layout: RailLayout,
    controller: RailController,
    thumbSideIsRight: Boolean,
) {
    val density = LocalDensity.current
    val gap = with(density) { HomeTokens.BubbleGap.toPx() }
    val lift = with(density) { HomeTokens.BubbleLift.toPx() }
    val reach = rememberWaveReach(density)
    val measured = remember { intArrayOf(0, 0) }
    val fallbackDiameter = with(density) { Sizes.LetterBubble.toPx() }
    val glyphColor = MaterialTheme.colorScheme.onPrimaryContainer
    val effects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val shownEntry = if (controller.hasBubble.value) entry else null
    val motion = remember(controller, layout, gap, lift, reach, fallbackDiameter) {
        BubbleMotion(controller, layout, gap, lift, reach, fallbackDiameter)
    }
    val bubbleOffset = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    AnimateBubbleOffset(motion, measured, bubbleOffset)

    RetainedAnimatedVisibility(
        value = shownEntry,
        // The bubble grows from the rail edge at the finger's height, where the scrub put it, not from its centre.
        enter = spatialFadeIn(
            effects,
            spatial,
            initialScale = BUBBLE_HIDDEN_SCALE,
            transformOrigin = thumbEdgeOrigin(thumbSideIsRight),
        ),
        exit = spatialFadeOut(
            effects,
            spatial,
            targetScale = BUBBLE_HIDDEN_SCALE,
            transformOrigin = thumbEdgeOrigin(thumbSideIsRight),
        ),
        modifier = Modifier.graphicsLayer {
            translationX = bubbleOffset.value.x
            translationY = bubbleOffset.value.y
        },
        label = "rail letter bubble",
    ) { currentEntry ->
        LetterBubble(
            letter = currentEntry.label,
            modifier = Modifier.onSizeChanged {
                measured[0] = it.width
                measured[1] = it.height
            },
            glyph = railEntryGlyph(currentEntry.kind, glyphColor),
        )
    }
}

private data class BubbleMotion(
    val controller: RailController,
    val layout: RailLayout,
    val gap: Float,
    val lift: Float,
    val reach: WaveReach,
    val fallbackDiameter: Float,
)

@Composable
private fun AnimateBubbleOffset(
    motion: BubbleMotion,
    measured: IntArray,
    bubbleOffset: Animatable<Offset, AnimationVector2D>,
) {
    val currentSpatialOffset by rememberUpdatedState(
        MaterialTheme.motionScheme.fastSpatialSpec<Offset>(),
    )

    LaunchedEffect(motion) {
        var wasShown = false
        snapshotFlow {
            Triple(
                motion.controller.hasBubble.value,
                motion.controller.fingerY.floatValue,
                motion.controller.edgeDistance.floatValue,
            )
        }.collectLatest { (shown, fingerY, edgeDistance) ->
            if (!shown) {
                wasShown = false
                return@collectLatest
            }
            val diameter = if (measured[0] == 0 && measured[1] == 0) {
                motion.fallbackDiameter
            } else {
                max(measured[0], measured[1]).toFloat()
            }
            val placement = BubbleLayout.place(
                fingerY = fingerY,
                diameter = diameter,
                gap = motion.gap,
                lift = motion.lift,
                waveReach = motion.reach.at(edgeDistance),
                layout = motion.layout,
            )
            val target = Offset(
                x = (placement.centerX - diameter / 2f).roundToInt().toFloat(),
                y = (placement.centerY - diameter / 2f).roundToInt().toFloat(),
            )
            if (wasShown) {
                bubbleOffset.animateTo(target, currentSpatialOffset)
            } else {
                bubbleOffset.snapTo(target)
                wasShown = true
            }
        }
    }
}

private const val TEACH_SLIDE_DIVISOR = 4
