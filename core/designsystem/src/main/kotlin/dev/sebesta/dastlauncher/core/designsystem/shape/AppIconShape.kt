package dev.sebesta.dastlauncher.core.designsystem.shape

enum class AppIconShape(val key: String, val isExpressive: Boolean = false) {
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
        fun fromKey(key: String?): AppIconShape = entries.firstOrNull { it.key == key } ?: System
    }
}
