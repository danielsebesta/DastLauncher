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
    val artwork: android.graphics.Bitmap?,
    val pausedAt: Instant?,
    val locallyHidden: Boolean = false,
    val hiddenTrack: MediaTrackIdentity? = null,
    val pausedSinceHidden: Boolean = false,
) {
    fun hiddenByUser(): SessionState = copy(
        locallyHidden = true,
        hiddenTrack = track,
        pausedSinceHidden = playbackState != MediaPlaybackState.Playing &&
            playbackState != MediaPlaybackState.Buffering,
    )

    fun shownAgain(): SessionState = copy(locallyHidden = false, hiddenTrack = null, pausedSinceHidden = false)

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
        pausedAt = pausedAt,
    )
}
