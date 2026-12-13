package dev.sebesta.dastlauncher.data.notifications.inbox

/**
 * Artwork the system already exposed.
 * An http or https [uri] is discarded and never fetched; a content URI or inline bitmap may be kept.
 */
internal data class ArtworkOffer(
    val uri: String? = null,
    val inlineBitmap: Boolean = false,
) {
    /** Notifications spec rule 36: an artwork URI is never printed, only whether the system offered one. */
    override fun toString(): String = "ArtworkOffer(hasUri=${uri != null}, inlineBitmap=$inlineBitmap)"
}
