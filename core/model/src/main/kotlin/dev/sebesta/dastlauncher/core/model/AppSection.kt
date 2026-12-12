package dev.sebesta.dastlauncher.core.model

/** One letter of the app list with its entries in display order. */
data class AppSection(
    val label: String,
    val entries: List<AppEntry>,
) {
    companion object {
        /** Names that start with a digit, emoji, symbol or punctuation, or that have no letter. Always last. */
        const val OTHER = "#"
    }
}
