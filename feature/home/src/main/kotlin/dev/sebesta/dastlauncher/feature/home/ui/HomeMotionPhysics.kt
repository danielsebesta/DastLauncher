package dev.sebesta.dastlauncher.feature.home.ui

import dev.sebesta.dastlauncher.core.designsystem.motion.rubberBandKick
import kotlin.math.exp

internal fun overscrollOffsetPx(dragPx: Float, maxTravelPx: Float, resistancePx: Float): Float {
    if (!dragPx.isFinite() || !maxTravelPx.isFinite() || !resistancePx.isFinite()) return 0f
    if (dragPx <= 0f || maxTravelPx <= 0f || resistancePx <= 0f) return 0f
    return maxTravelPx * (1f - exp(-dragPx / resistancePx))
}

internal fun overscrollReleaseVelocity(
    velocityPxPerSecond: Float,
    offsetPx: Float,
    maxTravelPx: Float,
    resistancePx: Float,
): Float = rubberBandKick(velocityPxPerSecond * (maxTravelPx - offsetPx) / resistancePx, maxTravelPx)

internal fun overscrollHeaderExtraPx(offsetPx: Float, maxTravelPx: Float, maxExtraPx: Float): Float {
    if (!offsetPx.isFinite() || !maxTravelPx.isFinite() || !maxExtraPx.isFinite()) return 0f
    if (offsetPx <= 0f || maxTravelPx <= 0f || maxExtraPx <= 0f) return 0f
    return maxExtraPx * (offsetPx / maxTravelPx).coerceIn(0f, 1f)
}

internal fun searchDragProgress(travelUpPx: Float, travelPx: Float): Float {
    if (!travelUpPx.isFinite() || !travelPx.isFinite() || travelPx <= 0f) return 0f
    return (travelUpPx / travelPx).coerceIn(0f, 1f)
}

internal fun shouldCommitSearch(
    progress: Float,
    velocityUpPxPerSecond: Float,
    commitThreshold: Float,
    flickVelocityPxPerSecond: Float,
    flickMinProgress: Float,
): Boolean {
    val safeProgress = if (progress.isFinite()) progress.coerceIn(0f, 1f) else 0f
    if (safeProgress >= commitThreshold) return true
    val velocity = if (velocityUpPxPerSecond.isFinite()) velocityUpPxPerSecond else 0f
    return velocity >= flickVelocityPxPerSecond && safeProgress >= flickMinProgress
}

internal fun searchReleaseVelocity(
    commit: Boolean,
    velocityUpPxPerSecond: Float,
    flickVelocityPxPerSecond: Float,
): Float = if (commit) {
    velocityUpPxPerSecond.coerceAtLeast(-flickVelocityPxPerSecond)
} else {
    velocityUpPxPerSecond.coerceAtMost(flickVelocityPxPerSecond)
}

internal fun searchHomeTranslationPx(progress: Float, liftPx: Float): Float =
    -liftPx * safeProgress(progress)

internal fun searchHomeScale(progress: Float, scaleFrom: Float): Float =
    1f + (scaleFrom - 1f) * safeProgress(progress)

internal fun searchHomeAlpha(progress: Float, alphaTo: Float): Float =
    1f + (alphaTo - 1f) * safeProgress(progress)

private fun safeProgress(progress: Float): Float =
    if (progress.isFinite()) progress.coerceIn(0f, 1f) else 0f
