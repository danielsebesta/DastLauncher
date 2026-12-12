package dev.sebesta.dastlauncher.core.gestures

/** Mid-gesture signals for haptics and UI follow-the-finger. Recognition itself waits for [GestureOutcome]. */
sealed interface GestureFeedback {
    data object None : GestureFeedback

    /** The finger crossed the 72 dp mark; fire a light haptic. */
    data class ThresholdArmed(val gesture: ConfigurableGesture) : GestureFeedback

    /** The finger dropped back under the mark after arming. */
    data class ThresholdDisarmed(val gesture: ConfigurableGesture) : GestureFeedback

    /** Long-press fired while the finger is still down. */
    data object LongPressRecognized : GestureFeedback
}
