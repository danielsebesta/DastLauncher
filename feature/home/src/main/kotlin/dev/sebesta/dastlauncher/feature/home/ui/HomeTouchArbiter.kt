package dev.sebesta.dastlauncher.feature.home.ui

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
import dev.sebesta.dastlauncher.feature.home.arbiter.ArbiterConfig
import dev.sebesta.dastlauncher.feature.home.arbiter.ArbiterEffect
import dev.sebesta.dastlauncher.feature.home.arbiter.ArbiterInput
import dev.sebesta.dastlauncher.feature.home.arbiter.ArbiterState
import dev.sebesta.dastlauncher.feature.home.arbiter.TouchArbiter
import dev.sebesta.dastlauncher.feature.home.arbiter.TouchTarget
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Feeds every touch on home to the [TouchArbiter] before any child sees it, and hides the touch from the children
 * while the rail or a row owns it. The arbiter's state outlives a restart of the pointer input.
 */
@Composable
internal fun Modifier.homeTouchArbiter(
    config: ArbiterConfig,
    longPressMillis: Long,
    classify: (Offset) -> TouchTarget,
    onEffect: (ArbiterEffect) -> Unit,
    onTouchEnd: () -> Unit = {},
    onPointerTime: (Long) -> Unit = {},
): Modifier {
    val currentConfig by rememberUpdatedState(config)
    val currentClassify by rememberUpdatedState(classify)
    val currentOnEffect by rememberUpdatedState(onEffect)
    val currentOnTouchEnd by rememberUpdatedState(onTouchEnd)
    val currentOnPointerTime by rememberUpdatedState(onPointerTime)
    val holder = remember { ArbiterHolder() }

    return pointerInput(longPressMillis) {
        fun feed(input: ArbiterInput) {
            val transition = TouchArbiter.reduce(holder.state, input, currentConfig)
            holder.state = transition.state
            transition.effects.forEach(currentOnEffect)
        }

        var longPress: Job? = null
        try {
            coroutineScope {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        // Consume by the state before this batch as well as after it: an Up that ends a
                        // long-press (or swipe, or rail scrub) moves the arbiter back to Idle, and checking
                        // only the new state would let that Up reach the row underneath as a tap.
                        val consumedBefore = holder.state.consumesTouches
                        for (change in event.changes) {
                            when {
                                change.changedToDownIgnoreConsumed() -> {
                                    currentOnPointerTime(change.uptimeMillis)
                                    feed(change.toDown(currentClassify(change.position)))
                                    longPress?.cancel()
                                    longPress = launch {
                                        delay(longPressMillis)
                                        feed(ArbiterInput.LongPressElapsed)
                                    }
                                }

                                change.changedToUpIgnoreConsumed() -> {
                                    longPress?.cancel()
                                    currentOnPointerTime(change.uptimeMillis)
                                    feed(ArbiterInput.Up(change.id.value))
                                    currentOnTouchEnd()
                                }

                                change.positionChangedIgnoreConsumed() -> {
                                    currentOnPointerTime(change.uptimeMillis)
                                    feed(change.toMove())
                                }
                            }
                        }
                        if (consumedBefore || holder.state.consumesTouches) event.changes.forEach { it.consume() }
                    }
                }
            }
        } catch (cancelled: CancellationException) {
            longPress?.cancel()
            feed(ArbiterInput.Cancel)
            currentOnTouchEnd()
            throw cancelled
        }
    }
}

private fun PointerInputChange.toDown(target: TouchTarget) =
    ArbiterInput.Down(id.value, position.x, position.y, target)

private fun PointerInputChange.toMove() = ArbiterInput.Move(id.value, position.x, position.y)

private class ArbiterHolder {
    var state: ArbiterState = ArbiterState.Idle
}
