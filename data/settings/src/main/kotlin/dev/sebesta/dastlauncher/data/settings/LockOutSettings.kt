package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.gestures.GestureBindings

internal data class LockOutSettings(
    val showIcons: Boolean,
    val showLabels: Boolean,
    val glanceSearchButton: Boolean,
    val gestures: GestureBindings,
)
