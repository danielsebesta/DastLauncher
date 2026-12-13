package dev.sebesta.dastlauncher.feature.widgets.data

/** A pending placement that became the slot's widget, and the placements it pushed out of that slot. */
data class WidgetCommit(val placed: WidgetPlacement, val replaced: List<WidgetPlacement>)
