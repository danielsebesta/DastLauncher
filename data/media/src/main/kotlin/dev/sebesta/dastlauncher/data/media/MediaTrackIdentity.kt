package dev.sebesta.dastlauncher.data.media

data class MediaTrackIdentity(
    val mediaId: String?,
    val title: String?,
    val artist: String?,
) {
    internal fun isAnotherThan(other: MediaTrackIdentity): Boolean =
        if (mediaId != null && other.mediaId != null) {
            mediaId != other.mediaId
        } else {
            differs(title, other.title) || differs(artist, other.artist)
        }

    internal fun filledFrom(earlier: MediaTrackIdentity?): MediaTrackIdentity = MediaTrackIdentity(
        mediaId = earlier?.mediaId ?: mediaId,
        title = earlier?.title ?: title,
        artist = earlier?.artist ?: artist,
    )

    private fun differs(one: String?, other: String?): Boolean = one != null && other != null && one != other

    override fun toString(): String =
        "MediaTrackIdentity(hasMediaId=${mediaId != null}, titleChars=${title?.length}, artistChars=${artist?.length})"
}
