package dev.sebesta.dastlauncher.data.media

import dev.sebesta.dastlauncher.core.model.ProfileKind
import java.time.Instant

/** One active media session as seen by the launcher, without Android framework types. */
internal data class MediaSessionSnapshot(
    val packageName: String,
    /** Stable identity the data layer uses to route commands and hide state back to the session. */
    val key: String,
    val profileKind: ProfileKind,
    /** Index in `MediaSessionManager.getActiveSessions` (spec 2.6 rule 26). */
    val listOrder: Int,
    val playbackState: MediaPlaybackState,
    val transportActions: MediaTransportActions,
    val track: MediaTrackIdentity,
    val durationMs: Long,
    /**
     * User hid the card locally; playback is unaffected.
     * The card stays hidden until playback is playing or buffering on a track other than [hiddenTrack],
     * or another session is the one shown.
     */
    val locallyHidden: Boolean = false,
    /** Track that was playing when the user hid the card. Null means any track stays hidden. */
    val hiddenTrack: MediaTrackIdentity? = null,
    /** When [playbackState] is [MediaPlaybackState.Paused], moment it entered paused for the 15-minute window. */
    val pausedAt: Instant? = null,
) {
    /** Notifications spec rule 36: the app's package stays out, and the track prints its own redaction. */
    override fun toString(): String =
        "MediaSessionSnapshot(profileKind=$profileKind, playbackState=$playbackState, listOrder=$listOrder, " +
            "track=$track)"
}
