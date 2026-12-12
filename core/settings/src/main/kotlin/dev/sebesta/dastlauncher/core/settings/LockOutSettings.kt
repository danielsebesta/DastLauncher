package dev.sebesta.dastlauncher.core.settings

/** The setting values that can make search or favourite rows unreachable. */
data class LockOutSettings(
    val showIcons: Boolean,
    val showLabels: Boolean,
    val glanceSearchButton: Boolean,
    val gestures: GestureBindings,
)
