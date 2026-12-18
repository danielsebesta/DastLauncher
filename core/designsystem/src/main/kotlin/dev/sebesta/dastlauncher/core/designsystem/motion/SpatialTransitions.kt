package dev.sebesta.dastlauncher.core.designsystem.motion

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.IntOffset

/*
 * The spatial half every fade in the launcher carries (smooth-animation audit, 2026-12-17): a fade on its own reads
 * as a cut at 120 Hz, so entering and leaving content also scales or travels a short way on the theme's spatial
 * spring, anchored where it came from instead of always at its centre.
 *
 * Callers pass both specs from `MaterialTheme.motionScheme` — the effects spec for the fade, the spatial spec for
 * the movement — so the standard scheme keeps settings and sheets calm, the expressive scheme springs where the
 * plan allows it, and reduced motion snaps both halves in the same frame. Nothing here takes a duration or an
 * easing of its own, so no transition can turn linear by accident.
 *
 * The movement is a graphics-layer transform only: layout, touch targets, semantics and text size never change,
 * so TalkBack order and 200 % font rendering are exactly what they were at rest.
 */

/** How small calm content starts: a breath, not a pop. Expressive moments pass their own deeper scale. */
const val SPATIAL_HIDDEN_SCALE = 0.96f

/** A full-screen phase change scales less, so the edges of the screen never visibly pull away from the bezel. */
const val SPATIAL_PHASE_SCALE = 0.98f

/** An overlay that owns the screen (the usage-breaker pause) may come from further, like a dialog. */
const val SPATIAL_OVERLAY_SCALE = 0.92f

/** Fade in while growing from [initialScale] around [transformOrigin], the place the content belongs to. */
fun spatialFadeIn(
    effects: FiniteAnimationSpec<Float>,
    spatial: FiniteAnimationSpec<Float>,
    initialScale: Float = SPATIAL_HIDDEN_SCALE,
    transformOrigin: TransformOrigin = TransformOrigin.Center,
): EnterTransition = fadeIn(effects) + scaleIn(spatial, initialScale = initialScale, transformOrigin = transformOrigin)

/** Fade out while shrinking to [targetScale] around [transformOrigin], back towards where the content came from. */
fun spatialFadeOut(
    effects: FiniteAnimationSpec<Float>,
    spatial: FiniteAnimationSpec<Float>,
    targetScale: Float = SPATIAL_HIDDEN_SCALE,
    transformOrigin: TransformOrigin = TransformOrigin.Center,
): ExitTransition = fadeOut(effects) + scaleOut(spatial, targetScale = targetScale, transformOrigin = transformOrigin)

/**
 * Fade in while travelling horizontally from [initialOffsetX] of the content's own width. The sign is physical:
 * positive starts displaced towards the right edge, so a pane anchored to the right thumb edge passes a positive
 * share and one anchored to the left passes a negative share, whatever the layout direction.
 */
fun spatialSlideInHorizontally(
    effects: FiniteAnimationSpec<Float>,
    spatial: FiniteAnimationSpec<IntOffset>,
    initialOffsetX: (fullWidth: Int) -> Int,
): EnterTransition = fadeIn(effects) + slideInHorizontally(spatial, initialOffsetX)

/** Fade out while travelling horizontally to [targetOffsetX] of the content's own width; see the enter twin. */
fun spatialSlideOutHorizontally(
    effects: FiniteAnimationSpec<Float>,
    spatial: FiniteAnimationSpec<IntOffset>,
    targetOffsetX: (fullWidth: Int) -> Int,
): ExitTransition = fadeOut(effects) + slideOutHorizontally(spatial, targetOffsetX)

/** Fade in while travelling vertically from [initialOffsetY] of the content's own height. */
fun spatialSlideInVertically(
    effects: FiniteAnimationSpec<Float>,
    spatial: FiniteAnimationSpec<IntOffset>,
    initialOffsetY: (fullHeight: Int) -> Int,
): EnterTransition = fadeIn(effects) + slideInVertically(spatial, initialOffsetY)

/** Fade out while travelling vertically to [targetOffsetY] of the content's own height. */
fun spatialSlideOutVertically(
    effects: FiniteAnimationSpec<Float>,
    spatial: FiniteAnimationSpec<IntOffset>,
    targetOffsetY: (fullHeight: Int) -> Int,
): ExitTransition = fadeOut(effects) + slideOutVertically(spatial, targetOffsetY)

/**
 * The origin on the thumb edge at [pivotFractionY] of the height: content that lives against the right edge grows
 * from its right side, content against the left edge from its left side. [thumbSideIsRight] is physical, matching
 * the home surface, which pins its own layout direction so the thumb edge never flips with RTL text.
 */
fun thumbEdgeOrigin(thumbSideIsRight: Boolean, pivotFractionY: Float = 0.5f): TransformOrigin =
    TransformOrigin(pivotFractionX = if (thumbSideIsRight) 1f else 0f, pivotFractionY = pivotFractionY)

/** The origin in the bottom thumb corner, where the Dast Button sits. */
fun thumbCornerOrigin(thumbSideIsRight: Boolean): TransformOrigin =
    thumbEdgeOrigin(thumbSideIsRight = thumbSideIsRight, pivotFractionY = 1f)

/**
 * The origin at the top of the start edge, where start-aligned text begins: the left in LTR, the right in RTL.
 * Glance content grows from the line above it instead of from its own centre.
 */
fun topStartOrigin(isRtl: Boolean): TransformOrigin =
    TransformOrigin(pivotFractionX = if (isRtl) 1f else 0f, pivotFractionY = 0f)
