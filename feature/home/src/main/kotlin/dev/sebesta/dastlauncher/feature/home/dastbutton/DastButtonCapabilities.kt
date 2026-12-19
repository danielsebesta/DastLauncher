package dev.sebesta.dastlauncher.feature.home.dastbutton

import dev.sebesta.dastlauncher.data.settings.DastButtonAction

internal data class DastButtonCapabilities(val missing: Set<DastButtonAction> = emptySet()) {
    fun supports(action: DastButtonAction): Boolean = action !in missing
}
