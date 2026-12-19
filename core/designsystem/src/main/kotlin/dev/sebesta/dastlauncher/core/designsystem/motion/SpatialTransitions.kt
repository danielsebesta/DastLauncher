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

const val SPATIAL_HIDDEN_SCALE = 0.96f

const val SPATIAL_PHASE_SCALE = 0.98f

const val SPATIAL_OVERLAY_SCALE = 0.92f

fun spatialFadeIn(
    effects: FiniteAnimationSpec<Float>,
    spatial: FiniteAnimationSpec<Float>,
    initialScale: Float = SPATIAL_HIDDEN_SCALE,
    transformOrigin: TransformOrigin = TransformOrigin.Center,
): EnterTransition = fadeIn(effects) + scaleIn(spatial, initialScale = initialScale, transformOrigin = transformOrigin)

fun spatialFadeOut(
    effects: FiniteAnimationSpec<Float>,
    spatial: FiniteAnimationSpec<Float>,
    targetScale: Float = SPATIAL_HIDDEN_SCALE,
    transformOrigin: TransformOrigin = TransformOrigin.Center,
): ExitTransition = fadeOut(effects) + scaleOut(spatial, targetScale = targetScale, transformOrigin = transformOrigin)

fun spatialSlideInHorizontally(
    effects: FiniteAnimationSpec<Float>,
    spatial: FiniteAnimationSpec<IntOffset>,
    initialOffsetX: (fullWidth: Int) -> Int,
): EnterTransition = fadeIn(effects) + slideInHorizontally(spatial, initialOffsetX)

fun spatialSlideOutHorizontally(
    effects: FiniteAnimationSpec<Float>,
    spatial: FiniteAnimationSpec<IntOffset>,
    targetOffsetX: (fullWidth: Int) -> Int,
): ExitTransition = fadeOut(effects) + slideOutHorizontally(spatial, targetOffsetX)

fun spatialSlideInVertically(
    effects: FiniteAnimationSpec<Float>,
    spatial: FiniteAnimationSpec<IntOffset>,
    initialOffsetY: (fullHeight: Int) -> Int,
): EnterTransition = fadeIn(effects) + slideInVertically(spatial, initialOffsetY)

fun spatialSlideOutVertically(
    effects: FiniteAnimationSpec<Float>,
    spatial: FiniteAnimationSpec<IntOffset>,
    targetOffsetY: (fullHeight: Int) -> Int,
): ExitTransition = fadeOut(effects) + slideOutVertically(spatial, targetOffsetY)

fun thumbEdgeOrigin(thumbSideIsRight: Boolean, pivotFractionY: Float = 0.5f): TransformOrigin =
    TransformOrigin(pivotFractionX = if (thumbSideIsRight) 1f else 0f, pivotFractionY = pivotFractionY)

fun thumbCornerOrigin(thumbSideIsRight: Boolean): TransformOrigin =
    thumbEdgeOrigin(thumbSideIsRight = thumbSideIsRight, pivotFractionY = 1f)

fun topStartOrigin(isRtl: Boolean): TransformOrigin =
    TransformOrigin(pivotFractionX = if (isRtl) 1f else 0f, pivotFractionY = 0f)
