package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.changedToUp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Stable
class RowTouch internal constructor(private val scope: CoroutineScope) {
    var isShown: Boolean by mutableStateOf(false)
        private set

    private var isDown = false
    private var pending: Job? = null

    internal suspend fun AwaitPointerEventScope.follow() {
        val event = awaitPointerEvent(PointerEventPass.Main)
        when {
            event.isClaimed -> cancel()
            event.changes.singleOrNull()?.changedToDown() == true -> press()
            isDown && event.changes.any { it.changedToUp() } -> lift()
        }
        val settled = awaitPointerEvent(PointerEventPass.Final)
        if (settled.type == PointerEventType.Move && settled.isClaimed) cancel()
    }

    private fun press() {
        isDown = true
        pending?.cancel()
        pending = scope.launch {
            delay(SCROLL_GRACE_MS)
            isShown = true
        }
    }

    private fun lift() {
        isDown = false
        isShown = true
        pending?.cancel()
        pending = scope.launch {
            delay(SHOWN_AFTER_LIFT_MS)
            isShown = false
        }
    }

    private fun cancel() {
        if (!isDown) return
        isDown = false
        isShown = false
        pending?.cancel()
    }

    private val PointerEvent.isClaimed: Boolean
        get() = changes.any { it.isConsumed }

    private companion object {
        const val SCROLL_GRACE_MS = 16L
        const val SHOWN_AFTER_LIFT_MS = 150L
    }
}

@Composable
fun rememberRowTouch(): RowTouch {
    val scope = rememberCoroutineScope()
    return remember(scope) { RowTouch(scope) }
}
