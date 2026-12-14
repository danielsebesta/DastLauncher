package dev.sebesta.dastlauncher.feature.home.ui

/** What the move bar asks for. A step is -1 up or 1 down, the non-gesture way to what a drag does. */
internal class BlockMoveActions(
    val onDrag: (pixels: Float) -> Unit,
    val onDragEnd: () -> Unit,
    val onStep: (direction: Int) -> Unit,
    val onReset: () -> Unit,
    val onDone: () -> Unit,
)
