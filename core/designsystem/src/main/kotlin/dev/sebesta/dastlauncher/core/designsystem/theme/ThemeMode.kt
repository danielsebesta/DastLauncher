package dev.sebesta.dastlauncher.core.designsystem.theme

/** The theme the user chose (design brief, section 11). The default is [System]. */
enum class ThemeMode {
    /** Follows the platform's night mode, and goes dark while battery saver is on. */
    System,

    Light,

    Dark,

    /** Dark with `#000000` as the lowest surfaces, for OLED screens. */
    PureBlack,
}
