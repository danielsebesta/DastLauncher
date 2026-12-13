package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.gestures.GestureBindings

/** The setting values that can make search or favourite rows unreachable. */
internal data class LockOutSettings(
    val showIcons: Boolean,
    val showLabels: Boolean,
    val glanceSearchButton: Boolean,
    val gestures: GestureBindings,
)
