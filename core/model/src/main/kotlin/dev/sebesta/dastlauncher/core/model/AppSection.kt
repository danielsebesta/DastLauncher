package dev.sebesta.dastlauncher.core.model

data class AppSection(
    val label: String,
    val entries: List<AppEntry>,
) {
    companion object {
        const val OTHER = "#"
    }
}
