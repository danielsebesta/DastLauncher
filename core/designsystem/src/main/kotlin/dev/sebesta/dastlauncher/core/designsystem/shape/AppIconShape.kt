package dev.sebesta.dastlauncher.core.designsystem.shape

/** The shapes an app icon can take. [System] is the default; the user picks another one in M7. */
enum class AppIconShape {
    /** The device's own icon mask, so icons match the rest of the phone (icon packs spec rule 32). */
    System,
    Circle,
    RoundedSquare,
    Cookie4,
    Cookie7,
    Clover4,
    Sunny,
}
