package dev.sebesta.dastlauncher.core.designsystem.shape

/**
 * The shapes an app icon can take. [System] is the default. The classic shapes come first, then the expressive ones,
 * in the order the icon shape setting lists them.
 *
 * @property key the stable name the setting stores. It never changes once released, whatever the entry is called.
 * @property isExpressive whether the shape is one of the Material 3 Expressive set rather than a classic one.
 */
enum class AppIconShape(val key: String, val isExpressive: Boolean = false) {
    /** The device's own icon mask, so icons match the rest of the phone (icon packs spec rule 32). */
    System("system"),
    Circle("circle"),
    Squircle("squircle"),
    RoundedSquare("rounded_square"),
    Square("square"),
    Teardrop("teardrop"),
    Cookie4("cookie4", isExpressive = true),
    Cookie7("cookie7", isExpressive = true),
    Clover4("clover4", isExpressive = true),
    Arch("arch", isExpressive = true),
    SoftBurst("soft_burst", isExpressive = true),
    Pebble("pebble", isExpressive = true),
    ;

    companion object {
        /** The shape stored under [key]; [System] when nothing is stored or the key is not one this version knows. */
        fun fromKey(key: String?): AppIconShape = entries.firstOrNull { it.key == key } ?: System
    }
}
