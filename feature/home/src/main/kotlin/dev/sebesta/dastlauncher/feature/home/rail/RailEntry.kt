package dev.sebesta.dastlauncher.feature.home.rail

/** One slot of the rail: the home entry, or a section of the app list. */
internal data class RailEntry(
    val key: String,
    val label: String,
    val kind: RailEntryKind,
) {
    /** The ends of the rail tick harder than the letters between them (home and rail spec rule 30). */
    val tickStrength: TickStrength
        get() = if (kind == RailEntryKind.Section) TickStrength.Letter else TickStrength.Boundary
}
