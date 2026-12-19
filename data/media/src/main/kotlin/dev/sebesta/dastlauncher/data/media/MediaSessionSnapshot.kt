package dev.sebesta.dastlauncher.data.media

import dev.sebesta.dastlauncher.core.model.ProfileKind
import java.time.Instant

internal data class MediaSessionSnapshot(
    val packageName: String,
    val key: String,
    val profileKind: ProfileKind,
    val listOrder: Int,
    val playbackState: MediaPlaybackState,
    val transportActions: MediaTransportActions,
    val track: MediaTrackIdentity,
    val durationMs: Long,
    val locallyHidden: Boolean = false,
    val hiddenTrack: MediaTrackIdentity? = null,
    val pausedAt: Instant? = null,
) {
    override fun toString(): String =
        "MediaSessionSnapshot(profileKind=$profileKind, playbackState=$playbackState, listOrder=$listOrder, " +
            "track=$track)"
}
