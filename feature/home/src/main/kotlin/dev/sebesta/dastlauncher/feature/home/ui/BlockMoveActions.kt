package dev.sebesta.dastlauncher.feature.home.ui

internal class BlockMoveActions(
    val onDrag: (pixels: Float) -> Unit,
    val onDragEnd: () -> Unit,
    val onStep: (direction: Int) -> Unit,
    val onReset: () -> Unit,
    val onDone: () -> Unit,
)
