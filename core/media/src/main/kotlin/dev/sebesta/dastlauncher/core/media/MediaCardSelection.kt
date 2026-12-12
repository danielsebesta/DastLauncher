package dev.sebesta.dastlauncher.core.media

/** Result of choosing which media card Home should show (spec 2.6). */
data class MediaCardSelection(
    val visibleSession: MediaSessionSnapshot?,
    val transport: MediaTransportButtons?,
    /**
     * Zero-based index among qualifying sessions in list order when two or more qualify; otherwise null.
     */
    val switcherIndex: Int?,
    /** [MediaSessionSnapshot.key] of every qualifying session in list order, for the player switcher. */
    val qualifyingKeys: List<String> = emptyList(),
)
