package dev.sebesta.dastlauncher.feature.mediacard

/** What a horizontal swipe on the media card means once it is released. */
internal enum class MediaSwipeAction {
    None,
    Next,
    Previous,
}

/**
 * Swipe left skips to the next track and swipe right goes back, matching the direction the track list moves.
 * A swipe that ends below [thresholdPx] (or is cancelled, which the caller reports as a zero offset) does
 * nothing, so a tentative drag never skips by accident.
 */
internal fun mediaSwipeAction(offsetPx: Float, thresholdPx: Float): MediaSwipeAction = when {
    thresholdPx <= 0f -> MediaSwipeAction.None
    offsetPx <= -thresholdPx -> MediaSwipeAction.Next
    offsetPx >= thresholdPx -> MediaSwipeAction.Previous
    else -> MediaSwipeAction.None
}

/** How far the card follows the finger, as a share of the swipe threshold, capped for the skip hint. */
internal fun mediaSwipeProgress(offsetPx: Float, thresholdPx: Float): Float =
    if (thresholdPx <= 0f) 0f else (offsetPx / thresholdPx).coerceIn(-1f, 1f)
