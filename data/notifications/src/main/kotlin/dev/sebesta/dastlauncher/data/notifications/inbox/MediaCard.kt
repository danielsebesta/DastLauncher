package dev.sebesta.dastlauncher.data.notifications.inbox
import dev.sebesta.dastlauncher.data.notifications.model.ProfileRef

/** The media card Home may show. Remote artwork URLs are never present. */
internal data class MediaCard(
    val sessionId: String,
    val packageName: String,
    val profile: ProfileRef,
    val phase: PlaybackPhase,
    val title: String,
    val artist: String,
    val artwork: MediaArtwork,
) {
    /** Notifications spec rule 36: the track, its artist and the app stay out; the rest of the card is flags. */
    override fun toString(): String =
        "MediaCard(profile=${profile.kind}, phase=$phase, titleChars=${title.length}, " +
            "artistChars=${artist.length}, artwork=$artwork)"
}
