package dev.sebesta.dastlauncher.core.ui.rail

data class RailEntry(
    val key: String,
    val label: String,
    val kind: RailEntryKind,
    val muted: Boolean = false,
) {
    val tickStrength: TickStrength
        get() = if (kind == RailEntryKind.Section) TickStrength.Letter else TickStrength.Boundary
}
