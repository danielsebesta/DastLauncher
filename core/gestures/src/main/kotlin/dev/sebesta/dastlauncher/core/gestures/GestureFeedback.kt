package dev.sebesta.dastlauncher.core.gestures

sealed interface GestureFeedback {
    data object None : GestureFeedback

    data class ThresholdArmed(val gesture: ConfigurableGesture) : GestureFeedback

    data class ThresholdDisarmed(val gesture: ConfigurableGesture) : GestureFeedback

    data object LongPressRecognized : GestureFeedback
}
