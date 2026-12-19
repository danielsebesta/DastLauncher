package dev.sebesta.dastlauncher.core.ui.input

import androidx.compose.ui.input.key.Key

object RailKeys {
    const val PAGE_STEP = 5

    fun target(key: Key, current: Int, last: Int): Int? {
        val target = when (key) {
            Key.DirectionUp, Key.ButtonL1 -> current - 1
            Key.DirectionDown, Key.ButtonR1 -> current + 1
            Key.PageUp -> current - PAGE_STEP
            Key.PageDown -> current + PAGE_STEP
            Key.MoveHome -> 0
            Key.MoveEnd -> last
            else -> return null
        }
        return target.coerceIn(0, last.coerceAtLeast(0))
    }
}
