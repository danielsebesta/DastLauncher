package dev.sebesta.dastlauncher.feature.usagebreaker.logic

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

class Breathing(private val duration: Duration) {
    private val breaths = (duration / COMFORTABLE_BREATH).roundToInt().coerceAtLeast(1)

    val breath: Duration = duration / breaths

    fun phaseAt(elapsed: Duration): BreathPhase =
        if (withinBreath(elapsed) < EXHALE_START) BreathPhase.Inhale else BreathPhase.Exhale

    fun opennessAt(elapsed: Duration): Float {
        if (elapsed <= Duration.ZERO || elapsed >= duration) return 0f
        val within = withinBreath(elapsed)
        return when {
            within < INHALE_END -> eased(within / INHALE_END)
            within < EXHALE_START -> 1f
            else -> 1f - eased((within - EXHALE_START) / (1f - EXHALE_START))
        }
    }

    fun taps(): List<BreathTap> = List(breaths) { index -> tapsOfBreath(breath * index) }.flatten()

    private fun tapsOfBreath(start: Duration): List<BreathTap> = buildList {
        var at = Duration.ZERO
        while (at < breath * INHALE_END.toDouble()) {
            val depth = (at / breath).toFloat() / INHALE_END
            add(BreathTap(start + at, tapStrength(depth)))
            at += between(INHALE_SLOW_TAP, INHALE_FAST_TAP, depth)
        }
        at = breath * EXHALE_START.toDouble()
        while (at < breath * EXHALE_TAPS_END.toDouble()) {
            val depth = ((at / breath).toFloat() - EXHALE_START) / (EXHALE_TAPS_END - EXHALE_START)
            add(BreathTap(start + at, TapStrength.Soft))
            at += between(EXHALE_FAST_TAP, EXHALE_SLOW_TAP, depth)
        }
    }

    private fun withinBreath(elapsed: Duration): Float {
        val passed = elapsed.coerceIn(Duration.ZERO, duration) / breath
        return if (passed >= breaths) 1f else (passed % 1.0).toFloat()
    }

    private fun tapStrength(depth: Float): TapStrength = when {
        depth < FIRM_FROM -> TapStrength.Soft
        depth < FULL_FROM -> TapStrength.Firm
        else -> TapStrength.Full
    }

    private fun between(from: Duration, to: Duration, fraction: Float): Duration =
        from + (to - from) * fraction.toDouble()

    private fun eased(fraction: Float): Float = ((1 - cos(fraction * PI)) / 2).toFloat()

    private companion object {
        val COMFORTABLE_BREATH = 5.seconds
        const val INHALE_END = 0.44f
        const val EXHALE_START = 0.5f
        const val EXHALE_TAPS_END = 0.85f
        const val FIRM_FROM = 0.45f
        const val FULL_FROM = 0.88f
        val INHALE_SLOW_TAP = 0.2.seconds
        val INHALE_FAST_TAP = 0.06.seconds
        val EXHALE_FAST_TAP = 0.12.seconds
        val EXHALE_SLOW_TAP = 0.36.seconds
    }
}
