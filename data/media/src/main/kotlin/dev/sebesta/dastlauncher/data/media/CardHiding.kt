package dev.sebesta.dastlauncher.data.media

internal data class CardHiding(
    val hidden: Boolean,
    val track: MediaTrackIdentity?,
    val pausedSinceHidden: Boolean,
) {
    companion object {
        private val Shown = CardHiding(hidden = false, track = null, pausedSinceHidden = false)

        fun after(previous: SessionState?, playbackState: MediaPlaybackState, track: MediaTrackIdentity): CardHiding {
            if (previous == null || !previous.locallyHidden) return Shown
            val playing = playbackState == MediaPlaybackState.Playing || playbackState == MediaPlaybackState.Buffering
            val resumed = playing && (track != previous.hiddenTrack || previous.pausedSinceHidden)
            if (resumed) return Shown
            return CardHiding(
                hidden = true,
                track = previous.hiddenTrack,
                pausedSinceHidden = previous.pausedSinceHidden || !playing,
            )
        }
    }
}
