package dev.sebesta.dastlauncher.feature.glance.domain

/** Battery setting. Smart shows charging, low, or saver; Always shows the battery whenever nothing outranks it. */
internal enum class BatteryMode {
    Smart,
    Always,
    Off,
}
