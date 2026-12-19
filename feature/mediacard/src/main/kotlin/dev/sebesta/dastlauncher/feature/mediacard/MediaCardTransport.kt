package dev.sebesta.dastlauncher.feature.mediacard

data class MediaCardTransport(
    val showPrevious: Boolean,
    val previousEnabled: Boolean,
    val playPauseEnabled: Boolean,
    val isPlaying: Boolean,
    val showNext: Boolean,
    val nextEnabled: Boolean,
    val showStop: Boolean,
    val stopEnabled: Boolean,
)
