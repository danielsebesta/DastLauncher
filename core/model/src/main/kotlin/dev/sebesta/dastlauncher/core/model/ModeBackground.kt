package dev.sebesta.dastlauncher.core.model

enum class ModeBackground {
    Wallpaper,
    Black,
    Surface,
    Slate,
    Moss,
    Clay,
    ;

    companion object {
        fun fromStored(value: String?) = entries.firstOrNull { it.name == value } ?: Wallpaper
    }
}
