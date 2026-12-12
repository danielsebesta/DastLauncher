package dev.sebesta.dastlauncher.feature.mediacard

/** Drives expressive enter, track-change, and collapse motion on the Home media card (spec 2.6 rule 27). */
enum class MediaCardMotion {
    Stable,
    Appearing,
    ChangingTrack,
    Collapsing,
}
