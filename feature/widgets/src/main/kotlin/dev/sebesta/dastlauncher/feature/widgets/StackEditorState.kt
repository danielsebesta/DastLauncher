package dev.sebesta.dastlauncher.feature.widgets

import dev.sebesta.dastlauncher.data.widgets.WidgetStackLimits
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetStackRecord

internal data class StackEditorState(
    val pages: List<WidgetPlacement>,
    val others: List<WidgetPlacement>,
) {
    val isStack: Boolean get() = pages.size > 1

    val hasRoom: Boolean get() = pages.size < WidgetStackLimits.MAX_WIDGETS

    companion object {
        fun of(
            anchorUuid: String,
            widgets: List<WidgetPlacement>,
            stacks: List<WidgetStackRecord>,
        ): StackEditorState? {
            val byUuid = widgets.associateBy { it.uuid }
            val anchor = byUuid[anchorUuid] ?: return null
            val pages = stacks.firstOrNull { anchorUuid in it.memberUuids }
                ?.memberUuids
                ?.mapNotNull(byUuid::get)
                ?: listOf(anchor)
            val stacked = stacks.flatMapTo(HashSet()) { it.memberUuids }
            val others = widgets.filter {
                it.uuid != anchorUuid && it.uuid !in stacked && !it.fillsScreen && !it.replacesClock
            }
            return StackEditorState(pages, others)
        }
    }
}
