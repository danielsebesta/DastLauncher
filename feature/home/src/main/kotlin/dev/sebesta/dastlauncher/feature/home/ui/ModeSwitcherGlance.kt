package dev.sebesta.dastlauncher.feature.home.ui

import dev.sebesta.dastlauncher.feature.glance.GlanceModeEnd
import dev.sebesta.dastlauncher.feature.home.ModeSwitcherState

internal fun ModeSwitcherState.glanceModeEnd(): GlanceModeEnd? {
    val name = activeModeName ?: return null
    return activeEndsAt?.let { GlanceModeEnd(name, it) }
}
