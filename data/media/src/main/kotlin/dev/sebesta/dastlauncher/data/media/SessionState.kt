package dev.sebesta.dastlauncher.data.media

import android.graphics.Bitmap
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
    val artwork: Bitmap?,
    val pausedAt: Instant?,
    val hiding: CardHiding = CardHiding.Shown,
) {
    val locallyHidden: Boolean get() = hiding.hidden

    fun hiddenByUser(): SessionState = copy(hiding = CardHiding.byUser(track, playbackState))

    fun shownAgain(): SessionState = copy(hiding = CardHiding.Shown)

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
