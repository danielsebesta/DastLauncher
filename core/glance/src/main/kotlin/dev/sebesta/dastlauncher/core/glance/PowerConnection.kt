package dev.sebesta.dastlauncher.core.glance

/** Power connection the caller already read. [Full] means the battery is full and still on power. */
enum class PowerConnection {
    Unplugged,
    Charging,
    Full,
}
