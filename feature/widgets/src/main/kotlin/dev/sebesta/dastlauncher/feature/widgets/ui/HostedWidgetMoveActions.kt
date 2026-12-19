package dev.sebesta.dastlauncher.feature.widgets.ui

internal data class HostedWidgetMoveActions(
    val moveUpLabel: String = "",
    val onMoveUp: (() -> Unit)? = null,
    val moveDownLabel: String = "",
    val onMoveDown: (() -> Unit)? = null,
)
