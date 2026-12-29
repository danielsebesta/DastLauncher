package dev.sebesta.dastlauncher.data.media

internal data class MediaTransportActions(
    val supportsSkipToPrevious: Boolean = false,
    val supportsSkipToNext: Boolean = false,
    val supportsPlay: Boolean = false,
    val supportsPause: Boolean = false,
    val supportsPlayPause: Boolean = false,
    val supportsStop: Boolean = false,
    val supportsSeek: Boolean = false,
) {
    fun canSkipToPrevious(): Boolean = supportsSkipToPrevious

    fun canSkipToNext(): Boolean = supportsSkipToNext

    fun canPlay(): Boolean = supportsPlay || supportsPlayPause

    fun canPause(): Boolean = supportsPause || supportsPlayPause

    fun canStop(): Boolean = supportsStop

    fun shouldOfferStop(): Boolean = !canSkipToPrevious() && !canSkipToNext()
}
