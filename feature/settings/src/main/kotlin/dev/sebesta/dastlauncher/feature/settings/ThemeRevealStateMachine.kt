package dev.sebesta.dastlauncher.feature.settings

class ThemeRevealStateMachine {
    var phase = ThemeRevealPhase.Idle
        private set

    fun start(reducedMotion: Boolean): Boolean {
        if (reducedMotion) return false
        phase = ThemeRevealPhase.Sweeping
        return true
    }

    fun sweepFinished() {
        if (phase == ThemeRevealPhase.Sweeping) phase = ThemeRevealPhase.Fading
    }

    fun fadeFinished() {
        if (phase == ThemeRevealPhase.Fading) phase = ThemeRevealPhase.Idle
    }
}
