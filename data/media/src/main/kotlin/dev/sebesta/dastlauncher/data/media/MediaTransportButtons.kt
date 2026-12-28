package dev.sebesta.dastlauncher.data.media

data class MediaTransportButtons(
    val previousEnabled: Boolean,
    val playPauseEnabled: Boolean,
    val isPlaying: Boolean,
    val nextEnabled: Boolean,
    val stopIncluded: Boolean,
    val stopEnabled: Boolean,
    val seekEnabled: Boolean = false,
)
