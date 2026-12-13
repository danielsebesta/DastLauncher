package dev.sebesta.dastlauncher.data.media

/** Subset of `PlaybackState` transport flags exposed on the Home media card (spec 2.6 rule 27). */
internal data class MediaTransportActions(
    val supportsSkipToPrevious: Boolean = false,
    val supportsSkipToNext: Boolean = false,
    val supportsPlay: Boolean = false,
    val supportsPause: Boolean = false,
    val supportsPlayPause: Boolean = false,
    val supportsStop: Boolean = false,
) {
    fun canSkipToPrevious(): Boolean = supportsSkipToPrevious

    fun canSkipToNext(): Boolean = supportsSkipToNext

    fun canPlay(): Boolean = supportsPlay || supportsPlayPause

    fun canPause(): Boolean = supportsPause || supportsPlayPause

    fun canStop(): Boolean = supportsStop

    /** Stop is offered on the card only when neither skip action is available (spec 2.6 rule 27). */
    fun shouldOfferStop(): Boolean = !canSkipToPrevious() && !canSkipToNext()
}
