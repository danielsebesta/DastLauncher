package dev.sebesta.dastlauncher.data.media

import dev.sebesta.dastlauncher.core.media.MediaPlaybackState
import dev.sebesta.dastlauncher.core.media.MediaSessionSnapshot
import dev.sebesta.dastlauncher.core.media.MediaTrackIdentity
import dev.sebesta.dastlauncher.core.media.MediaTransportActions
import dev.sebesta.dastlauncher.core.model.ProfileKind
import java.time.Instant

/** One active session plus the in-memory state the card rules need (spec 2.6, 2.8). */
internal data class SessionState(
    val key: String,
    val controller: SessionController,
    val listOrder: Int,
    val profileKind: ProfileKind,
    val playbackState: MediaPlaybackState,
    val transportActions: MediaTransportActions,
    val track: MediaTrackIdentity,
    val title: String,
    val artist: String,
    val durationMs: Long,
    val positionMs: Long,
    val seekable: Boolean,
    val artwork: android.graphics.Bitmap?,
    /** Entered [MediaPlaybackState.Paused] at this instant; null in every other state. */
    val pausedAt: Instant?,
    val locallyHidden: Boolean = false,
    val hiddenTrack: MediaTrackIdentity? = null,
) {
    fun toSnapshot() = MediaSessionSnapshot(
        packageName = controller.packageName,
        key = key,
        profileKind = profileKind,
        listOrder = listOrder,
        playbackState = playbackState,
        transportActions = transportActions,
        track = track,
        durationMs = durationMs,
        locallyHidden = locallyHidden,
        hiddenTrack = hiddenTrack,
        pausedAt = pausedAt,
    )
}
