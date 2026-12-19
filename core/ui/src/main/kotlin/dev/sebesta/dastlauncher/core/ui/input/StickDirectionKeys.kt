package dev.sebesta.dastlauncher.core.ui.input

import android.view.KeyEvent
import kotlin.math.abs

class StickDirectionKeys(
    private val deadZone: Float = DEAD_ZONE,
    private val firstRepeatMillis: Long = FIRST_REPEAT_MILLIS,
    private val repeatMillis: Long = REPEAT_MILLIS,
) {
    private var held: Int? = null
    private var nextPressAt = 0L

    fun update(x: Float, y: Float, nowMillis: Long): List<Int> {
        val direction = directionOf(x, y)
        if (direction == null) {
            held = null
            return emptyList()
        }
        if (direction != held) {
            held = direction
            nextPressAt = nowMillis + firstRepeatMillis
            return listOf(direction)
        }
        if (nowMillis < nextPressAt) return emptyList()
        nextPressAt = nowMillis + repeatMillis
        return listOf(direction)
    }

    fun reset() {
        held = null
    }

    private fun directionOf(x: Float, y: Float): Int? {
        val horizontal = abs(x) > abs(y)
        val strength = if (horizontal) abs(x) else abs(y)
        if (strength < deadZone) return null
        return when {
            horizontal && x > 0f -> KeyEvent.KEYCODE_DPAD_RIGHT
            horizontal -> KeyEvent.KEYCODE_DPAD_LEFT
            y > 0f -> KeyEvent.KEYCODE_DPAD_DOWN
            else -> KeyEvent.KEYCODE_DPAD_UP
        }
    }

    private companion object {
        const val DEAD_ZONE = 0.6f
        const val FIRST_REPEAT_MILLIS = 400L
        const val REPEAT_MILLIS = 120L
    }
}
