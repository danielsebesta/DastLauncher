package dev.sebesta.dastlauncher.data.media

/**
 * Whether work-profile and Private Space sessions may participate (spec 2.6 rule 26, 2.7). When work is paused or
 * Private Space is locked, the data layer clears those sessions; these flags mirror that gate for selection.
 */
internal data class MediaProfileAvailability(
    val workProfileAvailable: Boolean = true,
    val privateSpaceAvailable: Boolean = true,
)
