package dev.sebesta.dastlauncher.core.inbox

/** Local artwork only. A missing URI and [inline] false means there is nothing to draw. */
data class MediaArtwork(
    val contentUri: String? = null,
    val inline: Boolean = false,
)
