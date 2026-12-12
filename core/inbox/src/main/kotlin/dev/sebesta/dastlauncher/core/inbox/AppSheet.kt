package dev.sebesta.dastlauncher.core.inbox

/** App-sheet notifications, newest first, with silent ones below the others. */
data class AppSheet(
    val packageName: String,
    val profile: ProfileRef,
    val primary: List<SheetEntry>,
    val silent: List<SheetEntry>,
)
