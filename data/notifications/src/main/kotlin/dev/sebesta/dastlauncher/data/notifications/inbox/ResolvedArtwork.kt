package dev.sebesta.dastlauncher.data.notifications.inbox

/** Local art kept in memory. Remote addresses are never copied onto this type. */
internal data class ResolvedArtwork(
    val contentUri: String?,
    val inline: Boolean,
) {
    override fun toString(): String = "ResolvedArtwork(hasContentUri=${contentUri != null}, inline=$inline)"
}

/** Keeps inline art and content URIs. http and https URIs are dropped so nothing tries to fetch them. */
internal fun ArtworkOffer.retainingLocalOnly(): ResolvedArtwork {
    val candidate = uri?.trim().orEmpty()
    val localUri = if (candidate.isRemoteArtworkUrl()) {
        null
    } else {
        candidate.takeIf { it.lowercase().startsWith("content://") }
    }
    return ResolvedArtwork(contentUri = localUri, inline = inlineBitmap)
}

internal fun String?.isRemoteArtworkUrl(): Boolean {
    val scheme = this?.trim()?.substringBefore(':')?.lowercase() ?: return false
    return scheme == "http" || scheme == "https"
}
