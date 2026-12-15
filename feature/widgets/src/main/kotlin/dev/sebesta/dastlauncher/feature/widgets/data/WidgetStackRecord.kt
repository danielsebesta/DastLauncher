package dev.sebesta.dastlauncher.feature.widgets.data

import dev.sebesta.dastlauncher.data.widgets.WidgetSurface

/**
 * A committed widget stack on one surface: [memberUuids] are placement uuids in page order and
 * [selectedPage] is the page the stack opens on. Membership lives on the placements; this row only
 * remembers where the stack sits and which page was last shown.
 */
data class WidgetStackRecord(
    val id: String,
    val surface: WidgetSurface,
    val sortOrder: Int,
    val selectedPage: Int,
    val memberUuids: List<String>,
) {
    val size: Int get() = memberUuids.size
}
