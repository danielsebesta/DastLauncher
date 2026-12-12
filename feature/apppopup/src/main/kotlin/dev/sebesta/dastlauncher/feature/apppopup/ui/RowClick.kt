package dev.sebesta.dastlauncher.feature.apppopup.ui

internal data class RowClick(
    val onClick: () -> Unit,
    val onLongClick: (() -> Unit)? = null,
    val onLongClickLabel: String? = null,
)
