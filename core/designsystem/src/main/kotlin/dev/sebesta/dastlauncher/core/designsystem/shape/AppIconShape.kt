package dev.sebesta.dastlauncher.core.designsystem.shape

enum class AppIconShape(val key: String) {
    System("system"),
    Circle("circle"),
    Squircle("squircle"),
    RoundedSquare("rounded_square"),
    Square("square"),
    Teardrop("teardrop"),
    Cookie4("cookie4"),
    Cookie7("cookie7"),
    Clover4("clover4"),
    Arch("arch"),
    SoftBurst("soft_burst"),
    Pebble("pebble"),
    ;

    companion object {
        fun fromKey(key: String?): AppIconShape = entries.firstOrNull { it.key == key } ?: System
    }
}
