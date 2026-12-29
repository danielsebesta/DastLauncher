package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.util.lerp
import dev.sebesta.dastlauncher.core.designsystem.motion.motionDurationScale
import dev.sebesta.dastlauncher.core.model.ThumbSide
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Stable
class RailController(
    private val scope: CoroutineScope,
    private val haptics: RailHaptics,
    layout: RailLayout,
    var config: RailConfig,
    initialStrength: Float = 0f,
) {
    interface Listener {
        fun onSelected(entry: Int)

        fun onReleased(entry: Int, launchHighlighted: Boolean)

        fun onCancelled()

        fun onChoosingChanged(choosing: Boolean)
    }

    private var home by mutableStateOf(layout)
    private val touch = RailTouch(scope)
    private val travelled by derivedStateOf { if (touch.travel == 0f) home else home.movedBy(touch.travel) }

    var layout: RailLayout
        get() = travelled
        set(value) {
            home = value
        }

    fun layoutAt(x: Float, y: Float): RailLayout? = when {
        home.strip.contains(x, y) -> home
        home.reachesFromOtherSide(x, y, otherSideReach) -> home.mirrored()
        else -> null
    }

    var otherSideReach: Float = 0f

    var listener: Listener? = null
    var reducedMotion: Boolean = false
    var motionSpec: AnimationSpec<Float> = spring()
    var settleSpec: AnimationSpec<Float> = spring()
    var followSpec: AnimationSpec<Float> = spring()
    var wave: WaveShape = WaveShape.None

    private var state: RailState = RailState.Idle
    private val tickGate = TickGate()
    private val waveFrame = RailWaveFrame()
    private var edgeDistance by mutableFloatStateOf(0f)
    private var fingerY by mutableFloatStateOf(0f)
    private var strengthJob: Job? = null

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
            val x = if (layout.thumbSide == ThumbSide.Right) {
                layout.safeRight - edgeDistance
            } else {
                layout.safeLeft + edgeDistance
            }
            return Offset(x, fingerY)
        }

    private val liveSpec: AnimationSpec<Float>? get() = motionSpec.takeUnless { reducedMotion }

    val emphasis: Float get() = if (hasBubble.value) 0f else (1f - strength.value).coerceIn(0f, 1f)

    fun frame(): RailWaveFrame = waveFrame.also {
        it.update(layout, wave, fingerY, edgeDistance, strength.value)
    }

    fun bubbleX(): Float {
        val peak = wave.peak(layout.safeWidth, edgeDistance)
        val pulled = bubble.path.centre(peak, edgeDistance, diameter, bubble.dodge.value, layout.safeWidth)
        val hidden = bubble.path.ahead(wave.restInset, diameter * RailTokens.BUBBLE_HIDDEN_SCALE)
        val distance = lerp(hidden, pulled, strength.value.coerceIn(0f, 1f))
        return if (layout.thumbSide == ThumbSide.Right) layout.safeRight - distance else layout.safeLeft + distance
    }

    fun bubbleY(minY: Float, maxY: Float, scale: Float = 1f): Float {
        val radius = diameter * scale.coerceAtLeast(1f) / 2f
        val wanted = layout.geometry.onRail(fingerY)
        return wanted.coerceIn(minY + radius, (maxY - radius).coerceAtLeast(minY + radius))
    }

    fun place(edgeDistance: Float, y: Float) {
        this.edgeDistance = edgeDistance
        fingerY = y
    }

    fun onDown(x: Float, y: Float) {
        tickGate.reset()
        bubble.start()
        touch.begin(layoutAt(x, y), home)
        place(touch.wavePull(home, x, wave.restInset), y)
        apply(RailInput.Down(y, touch.inward(home, x)))
        hasBubble.value = true
        animateStrength(to = 1f, spec = settleSpec)
    }

    fun onMove(x: Float, y: Float) {
        if ((state as? RailState.Scrubbing)?.choosing == false) touch.push(home, y)
        place(touch.wavePull(home, x, wave.restInset), y)
        apply(RailInput.Move(y - touch.travel, touch.inward(home, x)))
        if (state is RailState.Scrubbing && wave.isActive) {
            val underBubble = wave.maxPeak(layout.safeWidth) - diameter
            bubble.follow(edgeDistance, underBubble, diameter, liveSpec, config.ticksEnabled)
        }
    }

    fun onEnd(input: RailInput) {
        apply(input)
        tickGate.reset()
        bubble.end(liveSpec)
        hasBubble.value = false
        animateStrength(to = 0f, spec = settleSpec)
        touch.end(settleSpec.takeUnless { reducedMotion })
    }

    private fun apply(input: RailInput) {
        val transition = RailStateMachine.reduce(state, input, config)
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
