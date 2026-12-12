package dev.sebesta.dastlauncher.data.icons

/** How the layers of an adaptive icon are cut. A single-layer icon is never cut. */
enum class IconMask {
    /** The layers fill the whole square and the design system clips them to the user's chosen shape. */
    None,

    /** The layers are clipped to the device's own icon mask, which is the "System" shape. */
    System,
}
