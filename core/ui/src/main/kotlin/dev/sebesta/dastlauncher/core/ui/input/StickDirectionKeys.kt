package dev.sebesta.dastlauncher.core.ui.input

import android.view.KeyEvent
import kotlin.math.abs

/**
 * Turns a gamepad's left stick and hat axes into the D-pad key presses the rest of the launcher already understands
 * (accessibility-input spec, rule 4), because the platform delivers a stick only as motion events and Compose's focus
 * search listens to keys. The owner feeds it every joystick motion event and injects the key codes it returns.
 *
 * A direction is the axis that is further from the centre, once it is past [deadZone]. Pushing into a direction
 * presses its key at once; holding it presses again after [firstRepeatMillis] and then every [repeatMillis], as far
 * as motion events keep arriving. Returning to the centre, or changing direction, starts over.
 */
class StickDirectionKeys(
    private val deadZone: Float = DEAD_ZONE,
    private val firstRepeatMillis: Long = FIRST_REPEAT_MILLIS,
    private val repeatMillis: Long = REPEAT_MILLIS,
) {
    private var held: Int? = null
    private var nextPressAt = 0L

    /** The D-pad key codes to press for the stick at [x], [y] (each from -1 to 1, down and right positive). */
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

    /** Forgets a held direction, for a stick that left the screen's reach: the device disconnected, focus moved. */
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
