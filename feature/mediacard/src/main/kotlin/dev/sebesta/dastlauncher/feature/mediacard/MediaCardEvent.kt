package dev.sebesta.dastlauncher.feature.mediacard

/** User actions on the Home media card (spec 2.6). */
sealed interface MediaCardEvent {
    data object Previous : MediaCardEvent

    data object PlayPause : MediaCardEvent

    data object Next : MediaCardEvent

    data object Stop : MediaCardEvent

    /** Moves the track to [positionMs], from a tap or a drag along a seekable progress line. */
    data class SeekTo(val positionMs: Long) : MediaCardEvent

    data object OpenSession : MediaCardEvent

    /** The swipe: pauses and stops the music and takes the card away. */
    data object Dismiss : MediaCardEvent

    /** Local hide without pausing playback (spec 2.6 rule 28). */
    data object Hide : MediaCardEvent

    /** Brings a card hidden with [Hide] back without starting or stopping playback. */
    data object Show : MediaCardEvent

    /** Step to the next active session when [MediaCardState.sessionSwitcherLabel] is shown. */
    data object StepSession : MediaCardEvent
}
