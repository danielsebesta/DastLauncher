package dev.sebesta.dastlauncher.feature.home.ui

import android.view.ViewConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChangedIgnoreConsumed
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import dev.sebesta.dastlauncher.feature.home.arbiter.ArbiterConfig
import dev.sebesta.dastlauncher.feature.home.arbiter.ArbiterEffect
import dev.sebesta.dastlauncher.feature.home.arbiter.ArbiterInput
import dev.sebesta.dastlauncher.feature.home.arbiter.ArbiterState
import dev.sebesta.dastlauncher.feature.home.arbiter.TouchArbiter
import dev.sebesta.dastlauncher.feature.home.arbiter.TouchTarget
import dev.sebesta.dastlauncher.feature.home.arbiter.pointer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.min

private val TAP_TIMEOUT_MILLIS = ViewConfiguration.getTapTimeout().toLong()

@Composable
internal fun Modifier.homeTouchArbiter(
    config: ArbiterConfig,
    longPressMillis: Long,
    classify: (Offset) -> TouchTarget,
    onEffect: (ArbiterEffect) -> Unit,
    onTouchEnd: () -> Unit = {},
    onPointerTime: (Long) -> Unit = {},
    enabled: Boolean = true,
    onSwipeRelease: (velocityY: Float) -> Unit = {},
    onSwipeCancel: () -> Unit = {},
): Modifier {
    val currentConfig by rememberUpdatedState(config)
    val currentClassify by rememberUpdatedState(classify)
    val currentOnEffect by rememberUpdatedState(onEffect)
    val currentOnTouchEnd by rememberUpdatedState(onTouchEnd)
    val currentOnPointerTime by rememberUpdatedState(onPointerTime)
    val currentOnSwipeRelease by rememberUpdatedState(onSwipeRelease)
    val currentOnSwipeCancel by rememberUpdatedState(onSwipeCancel)
    val holder = remember { ArbiterHolder() }
    if (!enabled) return this

    return pointerInput(longPressMillis) {
        fun feed(input: ArbiterInput) {
            holder.state.announceSwipeEnd(input, currentOnSwipeRelease, currentOnSwipeCancel)
            val transition = TouchArbiter.reduce(holder.state, input, currentConfig)
            holder.enter(transition.state)
            transition.effects.forEach(currentOnEffect)
        }

        try {
            coroutineScope {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        holder.startEvent()
                        for (change in event.changes) {
                            holder.follow(change)
                            when {
                                change.changedToDownIgnoreConsumed() -> {
                                    currentOnPointerTime(change.uptimeMillis)
                                    if (holder.state == ArbiterState.Idle) {
                                        feed(change.toDown(currentClassify(change.position)))
                                        holder.time(launch { timeHeldTouch(longPressMillis, ::feed) })
                                    }
                                }

                                change.changedToUpIgnoreConsumed() -> {
                                    holder.stopTimingOf(change)
                                    currentOnPointerTime(change.uptimeMillis)
                                    if (change.takenBySystem()) {
                                        feed(ArbiterInput.Cancel)
                                    } else {
                                        holder.lift(change).forEach(::feed)
                                    }
                                    currentOnTouchEnd()
                                }

                                change.positionChangedIgnoreConsumed() -> {
                                    currentOnPointerTime(change.uptimeMillis)
                                    feed(change.toMove())
                                }
                            }
                        }
                        if (holder.ownsEvent) event.changes.forEach { it.consume() }
                    }
                }
            }
        } catch (cancelled: CancellationException) {
            holder.time(null)
            feed(ArbiterInput.Cancel)
            currentOnTouchEnd()
            throw cancelled
        }
    }
}

private fun ArbiterState.announceSwipeEnd(input: ArbiterInput, onRelease: (Float) -> Unit, onCancel: () -> Unit) {
    if (this !is ArbiterState.EmptySpaceSwipe) return
    when {
        input is ArbiterInput.Cancel -> onCancel()
        input is ArbiterInput.Up && input.pointer == pointer -> onRelease(input.velocityY)
    }
}

private suspend fun timeHeldTouch(longPressMillis: Long, feed: (ArbiterInput) -> Unit) {
    val hold = min(TAP_TIMEOUT_MILLIS, longPressMillis)
    delay(hold)
    feed(ArbiterInput.HoldElapsed)
    delay(longPressMillis - hold)
    feed(ArbiterInput.LongPressElapsed)
}

private fun PointerInputChange.toDown(target: TouchTarget) =
    ArbiterInput.Down(id.value, position.x, position.y, target)

private fun PointerInputChange.takenBySystem(): Boolean = isConsumed

private fun PointerInputChange.toMove() = ArbiterInput.Move(id.value, position.x, position.y)

private class ArbiterHolder {
    var state: ArbiterState = ArbiterState.Idle
        private set
    var ownsEvent = false
        private set
    private val tracker = VelocityTracker()
    private var held: Job? = null

    fun startEvent() {
        ownsEvent = state.consumesTouches
    }

    fun enter(next: ArbiterState) {
        state = next
        ownsEvent = ownsEvent || next.consumesTouches
    }

    fun time(job: Job?) {
        held?.cancel()
        held = job
    }

    fun stopTimingOf(change: PointerInputChange) {
        if (change.id.value == state.pointer) time(null)
    }

    fun follow(change: PointerInputChange) {
        val starts = state == ArbiterState.Idle && change.changedToDownIgnoreConsumed()
        if (starts || change.id.value == state.pointer) tracker.addPointerInputChange(change)
    }

    fun lift(change: PointerInputChange): List<ArbiterInput> = listOfNotNull(
        change.toMove().takeIf { change.positionChangedIgnoreConsumed() },
        ArbiterInput.Up(change.id.value, tracker.calculateVelocity().y),
    )
}
