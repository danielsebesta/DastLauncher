package dev.sebesta.dastlauncher.data.media

internal data class CardHiding(
    val hidden: Boolean,
    val track: MediaTrackIdentity? = null,
    val pausedSinceHidden: Boolean = false,
    val sessionEnded: Boolean = false,
) {
    fun inNewSession(): CardHiding = if (hidden) copy(sessionEnded = true) else this

    fun after(playbackState: MediaPlaybackState, current: MediaTrackIdentity): CardHiding {
        if (!hidden) return Shown
        val anotherTrack = track != null && current.isAnotherThan(track)
        val startedAgain = sessionEnded && pausedSinceHidden
        if (playbackState == MediaPlaybackState.Playing && (anotherTrack || startedAgain)) return Shown
        return copy(
            track = if (anotherTrack) track else current.filledFrom(track),
            pausedSinceHidden = pausedSinceHidden || !playbackState.isActive,
        )
    }

    companion object {
        val Shown = CardHiding(hidden = false)

        val UntilPlayedAgain = CardHiding(hidden = true, pausedSinceHidden = true, sessionEnded = true)

        fun byUser(track: MediaTrackIdentity, playbackState: MediaPlaybackState): CardHiding =
            CardHiding(hidden = true, track = track, pausedSinceHidden = !playbackState.isActive)

        private val MediaPlaybackState.isActive: Boolean
            get() = this == MediaPlaybackState.Playing || this == MediaPlaybackState.Buffering
    }
}
