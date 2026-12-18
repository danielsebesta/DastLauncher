package dev.sebesta.dastlauncher.core.designsystem.haptics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

/**
 * The launcher's whole haptic language: four patterns, named for what happened, never for how strong the
 * buzz should be. Feature code asks for the meaning and the design system owns the feel, so a threshold
 * feels the same on the Dast Button, on a media swipe and on the rail, and no call site invents its own
 * [HapticFeedbackType] again.
 *
 * The set is deliberately small. A new moment maps onto one of these four first; a fifth pattern needs a
 * meaning none of them carries, not just a new screen.
 */
enum class DastHaptic {
    /** A gesture crossed the point where releasing it commits: a swipe armed, a threshold reached. */
    GestureThreshold,

    /** Something settled into a detent: the rail landed on a letter, a value snapped to a step. */
    Snap,

    /** An action the user asked for completed: a favourite added, a setting saved. */
    Success,

    /** An action the user asked for was refused or failed: the platform would not do it. */
    Error,
}

/** Plays [DastHaptic] patterns. Obtain it with [rememberDastHaptics]; tests may fake it with a lambda. */
fun interface DastHaptics {
    fun perform(haptic: DastHaptic)
}

/**
 * The haptics for this composition, silenced while [DastTheme.hapticsEnabled] is off. The platform's own
 * touch-haptics setting applies underneath either way, so this switch only ever removes DastLauncher's
 * ticks, never the system's.
 */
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

/**
 * The one place a pattern becomes a platform type. [DastHaptic.Snap] is the light segment tick, not the
 * long-press thump a threshold used to borrow; [DastHaptic.Success] and [DastHaptic.Error] are the
 * platform's confirm and reject, so they match what the rest of the system answers with.
 */
internal fun DastHaptic.toFeedbackType(): HapticFeedbackType = when (this) {
    DastHaptic.GestureThreshold -> HapticFeedbackType.GestureThresholdActivate
    DastHaptic.Snap -> HapticFeedbackType.SegmentTick
    DastHaptic.Success -> HapticFeedbackType.Confirm
    DastHaptic.Error -> HapticFeedbackType.Reject
}
