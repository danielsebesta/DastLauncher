package dev.sebesta.dastlauncher.data.media

import dev.sebesta.dastlauncher.core.model.ProfileKind
import java.time.Instant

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
