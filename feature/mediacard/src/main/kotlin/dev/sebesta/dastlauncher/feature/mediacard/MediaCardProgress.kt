package dev.sebesta.dastlauncher.feature.mediacard

data class MediaCardProgress(
    val positionMs: Long,
    val durationMs: Long,
    val seekable: Boolean = false,
) {
    val fraction: Float
        get() =
            if (durationMs <= 0L) {
                0f
            } else {
                (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
            }
}
