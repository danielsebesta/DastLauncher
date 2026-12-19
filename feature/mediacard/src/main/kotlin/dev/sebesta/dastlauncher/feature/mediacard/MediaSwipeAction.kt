package dev.sebesta.dastlauncher.feature.mediacard

internal enum class MediaSwipeAction {
    None,
    Next,
    Previous,
}

internal fun mediaSwipeAction(offsetPx: Float, thresholdPx: Float): MediaSwipeAction = when {
    thresholdPx <= 0f -> MediaSwipeAction.None
    offsetPx <= -thresholdPx -> MediaSwipeAction.Next
    offsetPx >= thresholdPx -> MediaSwipeAction.Previous
    else -> MediaSwipeAction.None
}

internal fun mediaSwipeProgress(offsetPx: Float, thresholdPx: Float): Float =
    if (thresholdPx <= 0f) 0f else (offsetPx / thresholdPx).coerceIn(-1f, 1f)
