package dev.sebesta.dastlauncher.core.designsystem.haptics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

enum class DastHaptic {
    GestureThreshold,

    LongPress,

    Snap,

    Breath,

    Success,

    Error,
}

fun interface DastHaptics {
    fun perform(haptic: DastHaptic)
}

@Composable
fun rememberDastHaptics(): DastHaptics {
    val feedback = LocalHapticFeedback.current
    val enabled = DastTheme.hapticsEnabled
    return remember(feedback, enabled) {
        dastHaptics(enabled) { type -> feedback.performHapticFeedback(type) }
    }
}

internal fun dastHaptics(enabled: Boolean, perform: (HapticFeedbackType) -> Unit): DastHaptics =
    DastHaptics { haptic -> if (enabled) perform(haptic.toFeedbackType()) }

internal fun DastHaptic.toFeedbackType(): HapticFeedbackType = when (this) {
    DastHaptic.GestureThreshold -> HapticFeedbackType.GestureThresholdActivate
    DastHaptic.LongPress -> HapticFeedbackType.LongPress
    DastHaptic.Snap -> HapticFeedbackType.SegmentTick
    DastHaptic.Breath -> HapticFeedbackType.SegmentFrequentTick
    DastHaptic.Success -> HapticFeedbackType.Confirm
    DastHaptic.Error -> HapticFeedbackType.Reject
}
