package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.geometry.Offset
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.ui.rail.RailController
import dev.sebesta.dastlauncher.core.ui.rail.RailInput
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.arbiter.ArbiterEffect
import dev.sebesta.dastlauncher.feature.home.gesture.toHomeEvent
import dev.sebesta.dastlauncher.feature.home.rail.RailDoubleTapConfig
import dev.sebesta.dastlauncher.feature.home.rail.RailDoubleTapEffect
import dev.sebesta.dastlauncher.feature.home.rail.RailDoubleTapInput
import dev.sebesta.dastlauncher.feature.home.rail.RailDoubleTapMachine
import dev.sebesta.dastlauncher.feature.home.rail.RailDoubleTapState
import dev.sebesta.dastlauncher.feature.home.rail.RailFirstTap
import kotlin.math.hypot

internal class RailDoubleTapHost(
    private val controller: RailController,
    private val column: HomeColumnState,
    private val onHighlight: (Offset) -> Unit,
    private val onEvent: () -> (HomeEvent) -> Unit,
) {
    var config: RailDoubleTapConfig = RailDoubleTapConfig()
    private var state: RailDoubleTapState = RailDoubleTapState.Idle()
    private var preTapSnapshot: ColumnSnapshot? = null

    fun handle(effect: ArbiterEffect, timeMs: Long): Boolean {
        val input = when (effect) {
            is ArbiterEffect.RailDown -> RailDoubleTapInput.Down(effect.x, effect.y, timeMs)
            is ArbiterEffect.RailMove -> RailDoubleTapInput.Move(effect.x, effect.y, timeMs)
            ArbiterEffect.RailUp -> RailDoubleTapInput.Up(timeMs)
            ArbiterEffect.RailCancel -> RailDoubleTapInput.Cancel
            else -> return false
        }
        val transition = RailDoubleTapMachine.reduce(state, input, config)
        state = transition.state
        transition.effects.forEach(::applyEffect)
        return true
    }

    private fun applyEffect(effect: RailDoubleTapEffect) {
        when (effect) {
            RailDoubleTapEffect.CapturePreTapState -> preTapSnapshot = column.snapshot

            is RailDoubleTapEffect.ForwardDown -> {
                column.onRailTouched()
                controller.onDown(effect.x, effect.y)
            }

            is RailDoubleTapEffect.ForwardMove -> {
                controller.onMove(effect.x, effect.y)
                if (controller.choosing.value) onHighlight(Offset(effect.x, effect.y))
            }

            RailDoubleTapEffect.ForwardUp -> controller.onEnd(RailInput.Up)

            RailDoubleTapEffect.ForwardCancel -> controller.onEnd(RailInput.Cancel)

            RailDoubleTapEffect.RestorePreTapState -> preTapSnapshot?.let(column::restoreSnapshot)

            RailDoubleTapEffect.DoubleTapCommitted -> GestureAction.LockScreen.toHomeEvent()?.let(onEvent())
        }
    }
}

internal class EmptySpaceDoubleTapTracker {
    var action: GestureAction = GestureAction.Nothing
    var slop: Float = 0f
    var timeoutMs: Long = RailDoubleTapConfig.DEFAULT_DOUBLE_TAP_TIMEOUT_MS
    private var pendingFirstTap: RailFirstTap? = null

    fun clear() {
        pendingFirstTap = null
    }

    fun onTap(x: Float, y: Float, timeMs: Long, inSystemRegion: Boolean): HomeEvent? {
        if (inSystemRegion || action == GestureAction.Nothing) {
            pendingFirstTap = null
            return null
        }
        val first = pendingFirstTap
        val isDouble = first != null &&
            timeMs - first.upTimeMs <= timeoutMs &&
            hypot(x - first.x, y - first.y) <= slop
        return if (isDouble) {
            pendingFirstTap = null
            action.toHomeEvent()
        } else {
            pendingFirstTap = RailFirstTap(x, y, timeMs)
            null
        }
    }
}
