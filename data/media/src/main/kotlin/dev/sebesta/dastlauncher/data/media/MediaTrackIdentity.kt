package dev.sebesta.dastlauncher.data.media

data class MediaTrackIdentity(
    val mediaId: String?,
    val title: String?,
    val artist: String?,
) {
    override fun toString(): String =
        "MediaTrackIdentity(hasMediaId=${mediaId != null}, titleChars=${title?.length}, artistChars=${artist?.length})"
}
