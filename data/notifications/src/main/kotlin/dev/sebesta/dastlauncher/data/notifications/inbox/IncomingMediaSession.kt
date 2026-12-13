package dev.sebesta.dastlauncher.data.notifications.inbox
import dev.sebesta.dastlauncher.data.notifications.model.ProfileRef

/**
 * One media session the caller already read.
 * [listOrder] is the position in the system list; lower comes first when playback state ties.
 */
internal data class IncomingMediaSession(
    val id: String,
    val packageName: String,
    val profile: ProfileRef,
    val phase: PlaybackPhase,
    val listOrder: Int,
    val track: MediaTrack,
) {
    /** Notifications spec rule 36: the session id, the package and the track stay out of the text form. */
    override fun toString(): String =
        "IncomingMediaSession(profile=${profile.kind}, phase=$phase, listOrder=$listOrder, track=$track)"
}
