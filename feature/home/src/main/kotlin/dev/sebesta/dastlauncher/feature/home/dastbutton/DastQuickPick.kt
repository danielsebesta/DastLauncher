package dev.sebesta.dastlauncher.feature.home.dastbutton

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.data.settings.DastButtonSettings
import dev.sebesta.dastlauncher.data.settings.DastButtonSlot
import dev.sebesta.dastlauncher.data.settings.with

internal data class DastQuickPick(
    val slot: DastButtonSlot,
    val choices: List<DastButtonAction>,
    val current: DastButtonAction,
)

internal fun DastButtonState.quickPick(slot: DastButtonSlot): DastQuickPick = when (slot) {
    DastButtonSlot.Tap -> DastQuickPick(slot, choices, tap)
    DastButtonSlot.SwipeUp -> DastQuickPick(slot, choices + DastButtonAction.Nothing, swipeUp)
}

internal fun DastButtonState.appNamedBy(action: DastButtonAction): AppEntry? = when (action) {
    tap -> tapApp
    swipeUp -> swipeApp
    else -> null
}

internal fun DastButtonSettings.picked(slot: DastButtonSlot, action: DastButtonAction): DastButtonSettings? =
    if (slot == DastButtonSlot.Tap && action == DastButtonAction.Nothing) null else with(slot, action)
