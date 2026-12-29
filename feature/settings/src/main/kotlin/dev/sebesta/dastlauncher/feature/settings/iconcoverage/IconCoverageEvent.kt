package dev.sebesta.dastlauncher.feature.settings.iconcoverage

import dev.sebesta.dastlauncher.data.icons.picker.IconPickerItem

internal sealed interface IconCoverageEvent {
    data class AppChosen(val app: UncoveredApp) : IconCoverageEvent

    data class QueryChanged(val query: String) : IconCoverageEvent

    data class ReplacementChosen(val app: UncoveredApp, val icon: IconPickerItem.PackDrawable) : IconCoverageEvent

    data object PickerDismissed : IconCoverageEvent

    data class UndoRequested(val notice: IconCoverageNotice) : IconCoverageEvent

    data object NoticeShown : IconCoverageEvent
}
