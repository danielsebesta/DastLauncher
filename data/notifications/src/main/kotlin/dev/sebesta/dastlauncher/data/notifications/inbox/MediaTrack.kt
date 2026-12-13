package dev.sebesta.dastlauncher.data.notifications.inbox

/** Track metadata the caller already read. [artwork] is resolved before it is stored. */
internal data class MediaTrack(
    val title: String,
    val artist: String = "",
    val trackKey: String = "",
    val artwork: ArtworkOffer = ArtworkOffer(),
) {
    /** Notifications spec rule 36: a track title and an artist are content, so only how long they are is printed. */
    override fun toString(): String =
        "MediaTrack(titleChars=${title.length}, artistChars=${artist.length}, artwork=$artwork)"
}
