package dev.sebesta.dastlauncher.feature.mediacard

/**
 * Playback position on the card.
 *
 * @param positionMs current position in milliseconds
 * @param durationMs total length from metadata; when zero, no bar is shown
 * @param seekable whether the user may scrub; only display is wired in the UI for now
 */
data class MediaCardProgress(
    val positionMs: Long,
    val durationMs: Long,
    val seekable: Boolean,
) {
    val fraction: Float
        get() =
            if (durationMs <= 0L) {
                0f
            } else {
                (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
            }
}
