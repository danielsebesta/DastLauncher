package dev.sebesta.dastlauncher.data.search

/** Whether an item can be opened now. Suspended and paused items rank behind available ones among equals. */
enum class Availability {
    Available,
    Suspended,
    Paused,
}
