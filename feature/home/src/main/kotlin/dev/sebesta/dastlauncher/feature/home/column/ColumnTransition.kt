package dev.sebesta.dastlauncher.feature.home.column

internal data class ColumnTransition(
    val position: ColumnPosition,
    val effects: List<ColumnEffect> = emptyList(),
)
