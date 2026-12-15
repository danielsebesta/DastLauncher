package dev.sebesta.dastlauncher.feature.home.dastbutton

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.data.settings.DastButtonSettings
import dev.sebesta.dastlauncher.feature.home.gesture.findBoundApp

/**
 * What the Dast Button does on this device now, or null while it is turned off. A tap the device cannot run (no
 * flash unit, no app for the intent, the lock service off, the bound app gone) falls back to Search, so the button
 * never does nothing; a swipe up the device cannot run is dropped. A torch that is only busy is kept: the tap then
 * says why it could not switch.
 */
internal fun resolveDastButton(
    settings: DastButtonSettings,
    capabilities: DastButtonCapabilities,
    torch: TorchState,
    entries: List<AppEntry>,
): DastButtonState? {
    if (!settings.enabled) return null
    val tapApp = appOf(settings.tap, entries)
    val swipeApp = appOf(settings.swipeUp, entries)
    val tap = settings.tap.takeIf { runnable(it, capabilities, tapApp) } ?: DastButtonAction.Search
    val swipeUp = settings.swipeUp.takeIf { runnable(it, capabilities, swipeApp) } ?: DastButtonAction.Nothing
    // The chooser offers what this device can run, then the apps the two slots already name.
    val chosenApps = listOfNotNull(
        settings.tap.takeIf { tap == it && tapApp != null },
        settings.swipeUp.takeIf { swipeUp == it && swipeApp != null },
    ).distinct()
    return DastButtonState(
        tap = tap,
        swipeUp = swipeUp,
        torchOn = torch.on,
        tapApp = tapApp.takeIf { tap == settings.tap },
        swipeApp = swipeApp.takeIf { swipeUp == settings.swipeUp },
        choices = DastButtonAction.Fixed.filter(capabilities::supports) + chosenApps,
        showLogo = settings.useLogo,
    )
}

/** The installed app an app or shortcut action names; null for every other action, or when the app is gone. */
internal fun appOf(action: DastButtonAction, entries: List<AppEntry>): AppEntry? = when (action) {
    is DastButtonAction.OpenApp -> findBoundApp(entries, action.target)
    is DastButtonAction.Shortcut -> findBoundApp(entries, action.app)
    else -> null
}

private fun runnable(action: DastButtonAction, capabilities: DastButtonCapabilities, app: AppEntry?): Boolean =
    when (action) {
        is DastButtonAction.OpenApp, is DastButtonAction.Shortcut -> app != null
        else -> capabilities.supports(action)
    }
