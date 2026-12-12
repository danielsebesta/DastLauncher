package dev.sebesta.dastlauncher.data.library

/** A custom label. An entry with no row uses the system label, or the shortcut's own label. */
data class CustomLabel(
    val target: LibraryTarget,
    val label: String,
)
