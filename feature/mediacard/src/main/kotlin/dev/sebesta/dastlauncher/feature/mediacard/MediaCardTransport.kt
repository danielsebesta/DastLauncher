package dev.sebesta.dastlauncher.feature.mediacard

/** Enabled transport controls for the visible card. Omitted actions are not shown (spec 2.6 rule 27). */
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
