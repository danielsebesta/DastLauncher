package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import dev.sebesta.dastlauncher.core.designsystem.motion.motionDurationScale
import dev.sebesta.dastlauncher.feature.home.rail.RailBubbleDodge
import dev.sebesta.dastlauncher.feature.home.rail.RailConfig
import dev.sebesta.dastlauncher.feature.home.rail.RailEffect
import dev.sebesta.dastlauncher.feature.home.rail.RailInput
import dev.sebesta.dastlauncher.feature.home.rail.RailLayout
import dev.sebesta.dastlauncher.feature.home.rail.RailState
import dev.sebesta.dastlauncher.feature.home.rail.RailStateMachine
import dev.sebesta.dastlauncher.feature.home.rail.RailWaveFrame
import dev.sebesta.dastlauncher.feature.home.rail.TickGate
import dev.sebesta.dastlauncher.feature.home.rail.TickStrength
import dev.sebesta.dastlauncher.feature.home.rail.WaveShape
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Stable
internal class RailController(
    private val scope: CoroutineScope,
    private val haptics: RailHaptics,
    var layout: RailLayout,
    var config: RailConfig,
    initialStrength: Float = 0f,
) {
    interface Listener {
        fun onSelected(entry: Int)

        fun onReleased(entry: Int, launchHighlighted: Boolean)

        fun onCancelled()

        fun onChoosingChanged(choosing: Boolean)
    }

    var listener: Listener? = null
    var reducedMotion: Boolean = false
    var motionSpec: AnimationSpec<Float> = spring()
    var wave: WaveShape = WaveShape.None

    private var state: RailState = RailState.Idle
    private val tickGate = TickGate()
    private val bubbleDodge = RailBubbleDodge()
    private var dodgeJob: Job? = null

    val selectedEntry = mutableIntStateOf(NO_ENTRY)
    val fingerY = mutableFloatStateOf(0f)
    val edgeDistance = mutableFloatStateOf(0f)
    val choosing = mutableStateOf(false)

    val hasBubble = mutableStateOf(initialStrength > 0f)

    val strength = Animatable(initialStrength)

    val dodge = Animatable(0f)

    val bubbleDiameter = mutableFloatStateOf(0f)
    var fallbackBubbleDiameter: Float = 0f

    fun frame(fallbackBubbleDiameter: Float): RailWaveFrame {
        val measured = bubbleDiameter.floatValue
        return RailWaveFrame(
            layout = layout,
            shape = wave,
            fingerY = fingerY.floatValue,
            edgeDistance = edgeDistance.floatValue,
            strength = strength.value,
            bubbleDiameter = if (measured > 0f) measured else fallbackBubbleDiameter,
            dodge = dodge.value,
        )
    }

    fun onDown(x: Float, y: Float) {
        tickGate.reset()
        bubbleDodge.reset()
        setDodgeTarget(0f, instant = true)
        track(x, y)
        apply(RailInput.Down(y, layout.inwardBeyondStrip(x)))
        hasBubble.value = true
        animateStrength(to = 1f)
    }

    fun onMove(x: Float, y: Float) {
        track(x, y)
        apply(RailInput.Move(y, layout.inwardBeyondStrip(x)))
        updateDodge()
    }

    fun onUp() {
        apply(RailInput.Up)
        tickGate.reset()
        bubbleDodge.reset()
        setDodgeTarget(0f)
        hasBubble.value = false
        animateStrength(to = 0f)
    }

    fun onCancel() {
        apply(RailInput.Cancel)
        tickGate.reset()
        bubbleDodge.reset()
        setDodgeTarget(0f)
        hasBubble.value = false
        animateStrength(to = 0f)
    }

    private fun track(x: Float, y: Float) {
        fingerY.floatValue = y
        edgeDistance.floatValue = layout.edgeDistance(x)
    }

    private fun updateDodge() {
        if (state !is RailState.Scrubbing || !wave.isActive) return
        val diameter = bubbleDiameter.floatValue.takeIf { it > 0f } ?: fallbackBubbleDiameter
        if (!(diameter > 0f) || !diameter.isFinite()) return
        val peakEdgeDistance = wave.peakEdgeDistance(layout, diameter)
        val gap = wave.gap + wave.glyphHalfWidth
        val changed = bubbleDodge.update(edgeDistance.floatValue, peakEdgeDistance, gap, diameter)
        if (!changed) return
        setDodgeTarget(if (bubbleDodge.dodging) 1f else 0f)
        if (config.ticksEnabled) haptics.tick(TickStrength.Letter)
    }

    private fun setDodgeTarget(target: Float, instant: Boolean = false) {
        dodgeJob?.cancel()
        dodgeJob = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            if (instant || reducedMotion || coroutineContext.motionDurationScale() <= 0f) {
                dodge.snapTo(target)
            } else {
                dodge.animateTo(target, motionSpec)
            }
        }
    }

    private fun apply(input: RailInput) {
        val transition = RailStateMachine.reduce(state, input, config)
        state = transition.state
        transition.effects.forEach(::handle)
    }

    private fun handle(effect: RailEffect) {
        when (effect) {
            is RailEffect.Selected -> {
                selectedEntry.intValue = effect.index
                listener?.onSelected(effect.index)
            }

            is RailEffect.Tick -> if (tickGate.accept(selectedEntry.intValue)) haptics.tick(effect.strength)

            is RailEffect.ChoosingChanged -> {
                choosing.value = effect.choosing
                listener?.onChoosingChanged(effect.choosing)
            }

            is RailEffect.Released -> {
                choosing.value = false
                listener?.onReleased(effect.index, effect.launchHighlighted)
            }

            RailEffect.Cancelled -> {
                choosing.value = false
                listener?.onCancelled()
            }
        }
    }

    private fun animateStrength(to: Float) {
        scope.launch {
            if (reducedMotion || coroutineContext.motionDurationScale() <= 0f) {
                strength.snapTo(to)
            } else {
                strength.animateTo(to, motionSpec)
            }
        }
    }

    companion object {
        const val NO_ENTRY = -1
    }
}
