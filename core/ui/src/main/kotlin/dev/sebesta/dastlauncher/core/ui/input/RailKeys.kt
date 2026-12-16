package dev.sebesta.dastlauncher.core.ui.input

import androidx.compose.ui.input.key.Key

/**
 * How a key moves an alphabet rail that has focus (accessibility-input spec, rule 7), shared by home's rail and the
 * widget picker's: Up and Down one entry, Page Up and Page Down [PAGE_STEP], Home and End to the ends, and the
 * gamepad's L1 and R1 one entry back and on.
 */
object RailKeys {
    const val PAGE_STEP = 5

    /** The entry [key] moves a rail at [current] to, kept inside 0 to [last], or null when it is no rail key. */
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
