package dev.sebesta.dastlauncher.data.media

/** Enabled transport controls for the visible card. Omitted actions are not shown. */
data class MediaTransportButtons(
    val previousEnabled: Boolean,
    val playPauseEnabled: Boolean,
    val isPlaying: Boolean,
    val nextEnabled: Boolean,
    val stopIncluded: Boolean,
    val stopEnabled: Boolean,
)
