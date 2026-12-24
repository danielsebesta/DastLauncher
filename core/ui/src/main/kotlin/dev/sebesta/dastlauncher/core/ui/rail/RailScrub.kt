package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.CancellationException

fun Modifier.railScrub(controller: RailController): Modifier = pointerInput(controller) {
    awaitEachGesture {
        val down = awaitFirstDown()
        down.consume()
        val strip = controller.layout.strip
        controller.onDown(strip.left + down.position.x, strip.top + down.position.y)
        try {
            var change: PointerInputChange?
            do {
                change = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                if (change?.pressed == true) {
                    change.consume()
                    controller.onMove(strip.left + change.position.x, strip.top + change.position.y)
                }
            } while (change?.pressed == true)
            val takenAway = change == null || change.isConsumed
            controller.onEnd(if (takenAway) RailInput.Cancel else RailInput.Up)
        } catch (cancelled: CancellationException) {
            controller.onEnd(RailInput.Cancel)
            throw cancelled
        }
    }
}
