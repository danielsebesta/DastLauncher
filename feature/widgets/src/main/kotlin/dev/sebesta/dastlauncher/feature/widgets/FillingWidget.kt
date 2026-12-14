package dev.sebesta.dastlauncher.feature.widgets

/**
 * A placed widget that should cover the screen.
 * [HomeWidgets.fillingWidget] is non-null while one does, and [HomeWidgets.exitFillScreen] clears the flag.
 */
data class FillingWidget(
    val uuid: String,
    val label: String,
)
