package dev.sebesta.dastlauncher.feature.widgets.ui

/** Accessibility-only move actions exposed on a hosted widget alongside "Widget options". */
internal data class HostedWidgetMoveActions(
    val moveUpLabel: String = "",
    val onMoveUp: (() -> Unit)? = null,
    val moveDownLabel: String = "",
    val onMoveDown: (() -> Unit)? = null,
)
