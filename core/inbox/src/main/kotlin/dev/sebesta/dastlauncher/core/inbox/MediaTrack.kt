package dev.sebesta.dastlauncher.core.inbox

/** Track metadata the caller already read. [artwork] is resolved before it is stored. */
data class MediaTrack(
    val title: String,
    val artist: String = "",
    val trackKey: String = "",
    val artwork: ArtworkOffer = ArtworkOffer(),
)
