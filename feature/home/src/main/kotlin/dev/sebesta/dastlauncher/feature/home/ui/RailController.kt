package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import dev.sebesta.dastlauncher.core.designsystem.motion.motionDurationScale
import dev.sebesta.dastlauncher.feature.home.rail.RailConfig
import dev.sebesta.dastlauncher.feature.home.rail.RailEffect
import dev.sebesta.dastlauncher.feature.home.rail.RailInput
import dev.sebesta.dastlauncher.feature.home.rail.RailLayout
import dev.sebesta.dastlauncher.feature.home.rail.RailState
import dev.sebesta.dastlauncher.feature.home.rail.RailStateMachine
import dev.sebesta.dastlauncher.feature.home.rail.RailWaveFrame
import dev.sebesta.dastlauncher.feature.home.rail.TickGate
import dev.sebesta.dastlauncher.feature.home.rail.WaveShape
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Runs the rail's scrub gesture and holds what the rail draws. Per-move values live in snapshot state that is read
 * only while drawing, so scrubbing never recomposes home.
 */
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

    val selectedEntry = mutableIntStateOf(NO_ENTRY)
    val fingerY = mutableFloatStateOf(0f)
    val edgeDistance = mutableFloatStateOf(0f)
    val choosing = mutableStateOf(false)

    /** True while the finger is scrubbing or a preview places a bubble on the rail. */
    val hasBubble = mutableStateOf(initialStrength > 0f)

    /**
     * The wave's reveal: 0 at rest, 1 while the finger is down. The only animated value of a scrub; the glyphs and the
     * bubble follow the finger in the same frame (see [frame]).
     */
    val strength = Animatable(initialStrength)

    /** The bubble's measured diameter, 0 until it has been laid out; it caps the wave so the bubble fits. */
    val bubbleDiameter = mutableFloatStateOf(0f)

    /**
     * The wave for this frame, from the finger's position and the reveal. Read it only while drawing or in a graphics
     * layer: it reads the per-move state, and reading that in composition would recompose home on every move.
     */
    fun frame(fallbackBubbleDiameter: Float): RailWaveFrame {
        val measured = bubbleDiameter.floatValue
        return RailWaveFrame(
            layout = layout,
            shape = wave,
            fingerY = fingerY.floatValue,
            edgeDistance = edgeDistance.floatValue,
            strength = strength.value,
            bubbleDiameter = if (measured > 0f) measured else fallbackBubbleDiameter,
        )
    }

    fun onDown(x: Float, y: Float) {
        tickGate.reset()
        track(x, y)
        apply(RailInput.Down(y, layout.inwardBeyondStrip(x)))
        hasBubble.value = true
        animateStrength(to = 1f)
    }

    fun onMove(x: Float, y: Float) {
        track(x, y)
        apply(RailInput.Move(y, layout.inwardBeyondStrip(x)))
    }

    fun onUp() {
        apply(RailInput.Up)
        tickGate.reset()
        hasBubble.value = false
        animateStrength(to = 0f)
    }

    fun onCancel() {
        apply(RailInput.Cancel)
        tickGate.reset()
        hasBubble.value = false
        animateStrength(to = 0f)
    }

    private fun track(x: Float, y: Float) {
        fingerY.floatValue = y
        edgeDistance.floatValue = layout.edgeDistance(x)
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
