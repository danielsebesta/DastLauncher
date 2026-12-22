package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.util.lerp
import dev.sebesta.dastlauncher.core.designsystem.motion.motionDurationScale
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.rail.RailConfig
import dev.sebesta.dastlauncher.feature.home.rail.RailEffect
import dev.sebesta.dastlauncher.feature.home.rail.RailInput
import dev.sebesta.dastlauncher.feature.home.rail.RailLayout
import dev.sebesta.dastlauncher.feature.home.rail.RailShift
import dev.sebesta.dastlauncher.feature.home.rail.RailState
import dev.sebesta.dastlauncher.feature.home.rail.RailStateMachine
import dev.sebesta.dastlauncher.feature.home.rail.RailUnfold
import dev.sebesta.dastlauncher.feature.home.rail.RailWaveFrame
import dev.sebesta.dastlauncher.feature.home.rail.TickGate
import dev.sebesta.dastlauncher.feature.home.rail.WaveShape
import kotlinx.coroutines.CoroutineScope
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
    var settleSpec: AnimationSpec<Float> = spring()
    var followSpec: AnimationSpec<Float> = spring()
    var wave: WaveShape = WaveShape.None

    private var state: RailState = RailState.Idle
    private val tickGate = TickGate()
    private val waveFrame = RailWaveFrame()
    private val unfold = RailUnfold()
    private val follower = FingerFollower(scope)
    private var strengthJob: Job? = null

    private var railShift by mutableFloatStateOf(0f)

    val selectedEntry = mutableIntStateOf(NO_ENTRY)
    val choosing = mutableStateOf(false)

    val hasBubble = mutableStateOf(initialStrength > 0f)

    val strength = Animatable(initialStrength)

    val bubble = RailBubbleMotion(scope, haptics)

    val bubbleDiameter = mutableFloatStateOf(0f)
    var fallbackBubbleDiameter: Float = 0f

    private val diameter: Float
        get() = bubbleDiameter.floatValue.takeIf { it > 0f } ?: fallbackBubbleDiameter

    val finger: Offset
        get() {
            val distance = follower.edgeDistance
            val x = if (layout.thumbSide == ThumbSide.Right) layout.safeRight - distance else layout.safeLeft + distance
            return Offset(x, follower.y)
        }

    private val liveSpec: AnimationSpec<Float>? get() = motionSpec.takeUnless { reducedMotion }

    fun frame(): RailWaveFrame = waveFrame.also {
        it.update(layout, unfold.geometry(layout), wave, follower.y - railShift, follower.edgeDistance, strength.value)
    }

    fun railDrop(): Float = railShift * strength.value.coerceIn(0f, 1f)

    fun bubbleX(): Float {
        val edgeDistance = follower.edgeDistance
        val peak = wave.peak(layout.safeWidth, edgeDistance)
        val pulled = bubble.path.centre(peak, edgeDistance, diameter, bubble.hop.value, layout.safeWidth)
        val distance = lerp(wave.restInset, pulled, strength.value.coerceIn(0f, 1f))
        return if (layout.thumbSide == ThumbSide.Right) layout.safeRight - distance else layout.safeLeft + distance
    }

    fun bubbleY(minY: Float, maxY: Float, scale: Float = 1f): Float {
        val radius = diameter * scale.coerceAtLeast(1f) / 2f
        val wanted =
            unfold.geometry(layout).onRail(follower.y - railShift) + railShift - bubble.path.lift(bubble.hop.value)
        return wanted.coerceIn(minY + radius, (maxY - radius).coerceAtLeast(minY + radius))
    }

    fun place(edgeDistance: Float, y: Float) {
        unfold.start(y)
        follower.snapTo(edgeDistance, y)
    }

    fun onDown(x: Float, y: Float) {
        tickGate.reset()
        bubble.start()
        place(layout.edgeDistance(x), y)
        railShift = RailShift.following(y, shift = 0f, unfold.geometry(layout))
        apply(RailInput.Down(y - railShift, layout.inwardBeyondStrip(x)))
        hasBubble.value = true
        animateStrength(to = 1f, spec = settleSpec)
    }

    fun onMove(x: Float, y: Float) {
        val edgeDistance = layout.edgeDistance(x)
        follower.follow(edgeDistance, y, followSpec, instant = reducedMotion)
        railShift = RailShift.following(y, railShift, unfold.geometry(layout))
        apply(RailInput.Move(y - railShift, layout.inwardBeyondStrip(x)))
        if (wave.isActive) bubble.follow(edgeDistance, wave.peak(layout.safeWidth, edgeDistance), liveSpec)
    }

    fun onEnd(input: RailInput) {
        apply(input)
        tickGate.reset()
        bubble.end()
        hasBubble.value = false
        animateStrength(to = 0f, spec = settleSpec)
    }

    private fun apply(input: RailInput) {
        val transition = RailStateMachine.reduce(state, input, config, unfold.geometry(layout))
        state = transition.state
        transition.effects.forEach(::handle)
    }

    private fun handle(effect: RailEffect) {
        when (effect) {
            is RailEffect.Selected -> {
                if (hasBubble.value &&
                    selectedEntry.intValue != effect.index
                ) {
                    bubble.popOnce(followSpec.takeUnless { reducedMotion })
                }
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

    private fun animateStrength(to: Float, spec: AnimationSpec<Float>) {
        strengthJob?.cancel()
        strengthJob = scope.launch {
            if (reducedMotion || coroutineContext.motionDurationScale() <= 0f) {
                strength.snapTo(to)
            } else {
                strength.animateTo(to, spec)
            }
        }
    }

    companion object {
        const val NO_ENTRY = -1
    }
}
