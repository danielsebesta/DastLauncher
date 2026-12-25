package dev.sebesta.dastlauncher.feature.apppopup.ui

import android.view.MotionEvent
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import dev.sebesta.dastlauncher.core.ui.swipe.RowSwipeRule
import kotlin.math.sign

internal suspend fun PointerInputScope.detectMemberSwipe(
    claims: (dx: Float) -> Boolean,
    start: (direction: Float) -> MemberSwipeGesture,
) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val sideways = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
            awaitSideways(down, claims)
        }
        if (sideways != null) follow(down, sideways, start(sign(sideways)))
    }
}

private suspend fun AwaitPointerEventScope.awaitSideways(
    down: PointerInputChange,
    claims: (dx: Float) -> Boolean,
): Float? {
    var decided: Float? = null
    var waiting = true
    while (waiting) {
        val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
        val moved = change?.let { it.position - down.position }
        when {
            change == null || !change.pressed || change.isConsumed || moved == null -> waiting = false

            moved.getDistance() <= viewConfiguration.touchSlop -> Unit

            else -> {
                waiting = false
                if (RowSwipeRule.isSideways(moved.x, moved.y) && claims(moved.x)) {
                    change.consume()
                    decided = moved.x
                }
            }
        }
    }
    return decided
}

private suspend fun AwaitPointerEventScope.follow(down: PointerInputChange, dx: Float, gesture: MemberSwipeGesture) {
    val direction = sign(dx)
    var finished = false
    try {
        gesture.moved(dx * direction)
        while (!finished) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull { it.id == down.id }
            change?.consume()
            if (change != null && change.pressed) {
                gesture.moved((change.position.x - down.position.x) * direction)
            } else {
                finished = true
                if (event.isCancel(down.id)) gesture.cancelled() else gesture.lifted()
            }
        }
    } finally {
        if (!finished) gesture.cancelled()
    }
}

private fun PointerEvent.isCancel(pointer: PointerId): Boolean {
    val event = motionEvent
    return event == null || event.actionMasked == MotionEvent.ACTION_CANCEL || changes.none { it.id == pointer }
}
