package dev.sebesta.dastlauncher.data.media

import dev.sebesta.dastlauncher.core.model.ProfileKind
import java.time.Instant

internal class SessionReader(
    private val clock: () -> Instant,
    private val hiddenPlayers: HiddenPlayers,
) {
    fun read(
        previous: SessionState?,
        controller: SessionController,
        listOrder: Int,
        profileKind: ProfileKind,
        details: TrackDetails = TrackDetails.from(controller.metadata()),
    ): SessionState {
        val playback = controller.playbackState()
        val state = SessionFields.playbackStateOf(playback)
        val lastHiding = previous?.hiding ?: hiddenPlayers.takeHiding(controller.packageName) ?: CardHiding.Shown
        val pausedAt =
            if (state == MediaPlaybackState.Paused) {
                previous?.pausedAt ?: clock()
            } else {
                null
            }
        return SessionState(
            key = controller.key,
            controller = controller,
            listOrder = listOrder,
            profileKind = profileKind,
            playbackState = state,
            transportActions = SessionFields.actionsOf(playback),
            track = details.track,
            title = details.title,
            artist = details.artist,
            durationMs = details.durationMs,
            positionMs = SessionFields.positionMsOf(playback, state),
            artwork = details.artwork,
            pausedAt = pausedAt,
            hiding = lastHiding.after(state, details.track),
        )
    }
}
