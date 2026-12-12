package dev.sebesta.dastlauncher.core.inbox

/**
 * Artwork the system already exposed.
 * An http or https [uri] is discarded and never fetched; a content URI or inline bitmap may be kept.
 */
data class ArtworkOffer(
    val uri: String? = null,
    val inlineBitmap: Boolean = false,
)
