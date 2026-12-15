package dev.sebesta.dastlauncher.feature.settings

/**
 * The theme-apply reveal's phase machine (parity C14): Apply moves it Idle -> Sweeping -> Fading ->
 * Idle. Under reduced motion [start] refuses and the machine stays Idle — the new theme just appears.
 * Callbacks that arrive out of order or after the run are ignored, so a cancelled animation cannot
 * strand the machine mid-phase; [start] may be called again at any time to replay.
 */
class ThemeRevealStateMachine {
    var phase = ThemeRevealPhase.Idle
        private set

    /** Begins a reveal; false when reduced motion skips it entirely. */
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
