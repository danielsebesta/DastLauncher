package dev.sebesta.dastlauncher.data.search.command

enum class SearchCommand(val id: String, val aliases: Set<String> = emptySet()) {
    OpenSettings(id = "settings", aliases = setOf("setting", "preferences")),

    ToggleRail(id = "rail"),

    NextThemeStyle(id = "theme", aliases = setOf("theme-style", "style")),
}
