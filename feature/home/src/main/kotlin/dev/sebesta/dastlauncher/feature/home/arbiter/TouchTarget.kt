package dev.sebesta.dastlauncher.feature.home.arbiter

/** What lies under a finger when it lands (home and rail spec rule 39). It is fixed for the whole gesture. */
internal sealed interface TouchTarget {
    data object Rail : TouchTarget

    /** The Dast Button; it runs its own tap, long-press and swipe up (design brief section 3, parity L7). */
    data object ActionButton : TouchTarget

    /**
     * A row of the column. [favourite] says it sits in the favourites block, where a long-press can be
     * held into a drag that reorders the block instead of opening the sheet at once (rule 43a). [suggestion] says it
     * is one of the suggested rows at the end of that block, where a sideways swipe either way dismisses the
     * suggestion, so the row claims both directions whatever the gesture bindings say (parity H5).
     */
    data class Row(
        val key: String,
        val favourite: Boolean = false,
        val suggestion: Boolean = false,
    ) : TouchTarget

    /** The widget in the column. Its own views handle taps and drags; only a long-press is the arbiter's. */
    data object Widget : TouchTarget

    /**
     * A card in the column with gestures of its own: the media card. Its taps, long-press and sideways drags are
     * its own; vertical movement is home's, as on a gap.
     */
    data object Card : TouchTarget

    /**
     * An open widget editor: the resize outline and its grips. Every touch on it is the editor's from the moment it
     * lands, vertical drags included, so dragging a grip never scrolls the column or pulls down the shade.
     */
    data object Editor : TouchTarget

    /** Bare wallpaper in the header zone, above the column. */
    data object Other : TouchTarget

    /**
     * The glance header (clock, date or slot). The arbiter does not claim long-presses here so the header can open
     * its quick-settings sheet (glance-header rule 11); empty space beside it stays [Other].
     */
    data object Header : TouchTarget

    /** A gap in the column: inside its area, but not on a row. */
    data object Gap : TouchTarget
}
