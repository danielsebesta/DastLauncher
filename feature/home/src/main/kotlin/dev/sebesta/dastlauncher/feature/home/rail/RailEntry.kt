package dev.sebesta.dastlauncher.feature.home.rail

internal data class RailEntry(
    val key: String,
    val label: String,
    val kind: RailEntryKind,
) {
    val tickStrength: TickStrength
        get() = if (kind == RailEntryKind.Section) TickStrength.Letter else TickStrength.Boundary
}
