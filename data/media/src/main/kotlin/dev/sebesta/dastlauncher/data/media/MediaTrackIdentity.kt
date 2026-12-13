package dev.sebesta.dastlauncher.data.media

/**
 * Stable identity for the current track on a session. The data layer updates this when metadata changes so hide/unhide
 * rules can detect a new track.
 */
data class MediaTrackIdentity(
    val mediaId: String?,
    val title: String?,
    val artist: String?,
) {
    /** Notifications spec rule 36: a track title and an artist are content, so only their lengths are printed. */
    override fun toString(): String =
        "MediaTrackIdentity(hasMediaId=${mediaId != null}, titleChars=${title?.length}, artistChars=${artist?.length})"
}
