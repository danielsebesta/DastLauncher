package dev.sebesta.dastlauncher.data.media

internal data class CardHiding(
    val hidden: Boolean,
    val track: MediaTrackIdentity?,
    val pausedSinceHidden: Boolean,
) {
    companion object {
        private val Shown = CardHiding(hidden = false, track = null, pausedSinceHidden = false)

        val UntilPlayedAgain = CardHiding(hidden = true, track = null, pausedSinceHidden = true)

        fun of(state: SessionState): CardHiding =
            CardHiding(state.locallyHidden, state.hiddenTrack, state.pausedSinceHidden)

        fun after(previous: CardHiding?, playbackState: MediaPlaybackState, track: MediaTrackIdentity): CardHiding {
            if (previous == null || !previous.hidden) return Shown
            val anotherTrack = previous.track != null && track.isAnotherThan(previous.track)
            val playsAgain = playbackState == MediaPlaybackState.Playing && (anotherTrack || previous.pausedSinceHidden)
            if (playsAgain) return Shown
            val active = playbackState == MediaPlaybackState.Playing || playbackState == MediaPlaybackState.Buffering
            return CardHiding(
                hidden = true,
                track = previous.track?.takeIf { anotherTrack } ?: track.filledFrom(previous.track),
                pausedSinceHidden = previous.pausedSinceHidden || !active,
            )
        }
    }
}
