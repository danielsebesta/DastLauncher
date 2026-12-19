package dev.sebesta.dastlauncher.feature.home.dastbutton

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.data.settings.DastButtonSettings
import dev.sebesta.dastlauncher.feature.home.gesture.findBoundApp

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
