package dev.sebesta.dastlauncher.feature.settings.hiddenapps

import dev.sebesta.dastlauncher.core.model.HiddenLevel

internal sealed interface HiddenAppsEvent {
    data class LevelChosen(val item: HiddenAppItem, val level: HiddenLevel) : HiddenAppsEvent

    data class UndoRequested(val notice: HiddenAppsNotice) : HiddenAppsEvent

    data object NoticeShown : HiddenAppsEvent
}
