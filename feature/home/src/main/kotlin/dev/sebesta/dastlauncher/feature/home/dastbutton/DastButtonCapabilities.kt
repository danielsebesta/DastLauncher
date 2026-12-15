package dev.sebesta.dastlauncher.feature.home.dastbutton

import dev.sebesta.dastlauncher.data.settings.DastButtonAction

/**
 * The Dast Button actions this device cannot run right now: no flash unit, no app for a system intent, or the lock
 * service turned off. Read again each time home starts, so turning the service on in the system shows at once.
 */
internal data class DastButtonCapabilities(val missing: Set<DastButtonAction> = emptySet()) {
    fun supports(action: DastButtonAction): Boolean = action !in missing
}
