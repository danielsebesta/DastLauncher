package dev.sebesta.dastlauncher.feature.home.arbiter

/** What lies under a finger when it lands (home and rail spec rule 39). It is fixed for the whole gesture. */
internal sealed interface TouchTarget {
    data object Rail : TouchTarget

    /** The action button; it runs its own tap, long-press and swipe up (design brief section 3). */
    data object ActionButton : TouchTarget

    /** The optional corner quick-action button (parity X5); it opens its sheet itself. */
    data object CornerActionButton : TouchTarget

    /**
     * A row of the column. [favourite] says it sits in the favourites block, where a long-press can be
     * held into a drag that reorders the block instead of opening the sheet at once (rule 43a).
     */
    data class Row(val key: String, val favourite: Boolean = false) : TouchTarget

    /** The widget in the column. Its own views handle taps and drags; only a long-press is the arbiter's. */
    data object Widget : TouchTarget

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
