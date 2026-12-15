package dev.sebesta.dastlauncher.feature.home.dastbutton

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.data.settings.DastButtonSettings
import dev.sebesta.dastlauncher.data.settings.DastButtonSlot
import dev.sebesta.dastlauncher.data.settings.with

/**
 * What the Dast Button's long-press quick pick lists for one [slot]: the actions that slot can take on this device,
 * and the one in use now.
 *
 * @param choices the actions in picker order. The swipe up also offers [DastButtonAction.Nothing]; a tap that does
 *   nothing is turned off in Settings instead, so the tap never lists it.
 * @param current the action the slot runs now, after the device had its say.
 */
internal data class DastQuickPick(
    val slot: DastButtonSlot,
    val choices: List<DastButtonAction>,
    val current: DastButtonAction,
)

/** The quick pick of [slot] for the button as home draws it. */
internal fun DastButtonState.quickPick(slot: DastButtonSlot): DastQuickPick = when (slot) {
    DastButtonSlot.Tap -> DastQuickPick(slot, choices, tap)
    DastButtonSlot.SwipeUp -> DastQuickPick(slot, choices + DastButtonAction.Nothing, swipeUp)
}

/** The installed app a listed app or shortcut action names; null for every other action. */
internal fun DastButtonState.appNamedBy(action: DastButtonAction): AppEntry? = when (action) {
    tap -> tapApp
    swipeUp -> swipeApp
    else -> null
}

/** [action] stored in [slot], or null when the slot cannot take it: a tap that does nothing is no button. */
internal fun DastButtonSettings.picked(slot: DastButtonSlot, action: DastButtonAction): DastButtonSettings? =
    if (slot == DastButtonSlot.Tap && action == DastButtonAction.Nothing) null else with(slot, action)
