package dev.sebesta.dastlauncher.feature.glance.domain

/** Power connection the caller already read. [Full] means the battery is full and still on power. */
internal enum class PowerConnection {
    Unplugged,
    Charging,
    Full,
}
