package dev.sebesta.dastlauncher.data.notifications.inbox

/** Local artwork only. A missing URI and [inline] false means there is nothing to draw. */
internal data class MediaArtwork(
    val contentUri: String? = null,
    val inline: Boolean = false,
) {
    /** Notifications spec rule 36: an art URI is never printed, only whether there is one. */
    override fun toString(): String = "MediaArtwork(hasContentUri=${contentUri != null}, inline=$inline)"
}
