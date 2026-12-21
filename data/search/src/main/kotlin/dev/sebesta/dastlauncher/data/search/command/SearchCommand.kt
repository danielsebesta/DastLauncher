package dev.sebesta.dastlauncher.data.search.command

enum class SearchCommand(val id: String, val aliases: Set<String> = emptySet()) {
    OpenSettings(id = "settings", aliases = setOf("setting", "preferences")),

    ToggleRail(id = "rail"),
}
