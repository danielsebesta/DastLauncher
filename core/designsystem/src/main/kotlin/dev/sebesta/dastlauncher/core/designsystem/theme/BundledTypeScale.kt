package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * The Material 3 scale retuned for the bundled faces. Material's sizes and tracking are calibrated for Roboto; Allo
 * (Inter metrics) and Plus Jakarta Sans are wider and have a taller x-height, so at the same size and with Roboto's
 * positive tracking the 16 sp tier read about a tenth larger than Material intends, as if the system font scale were
 * raised. The reading tier steps down to 15 sp with tracking neutralised, the 22 sp title to 20 sp, and small labels
 * keep a touch of tracking for legibility. Display and headline styles, the clock's and the titles', are untouched.
 *
 * The platform font keeps the stock scale; this is applied before the launcher's own text size, which still multiplies
 * every size and line height.
 */
internal fun Typography.forBundledFont(): Typography = copy(
    titleLarge = titleLarge.tuned(TitleLarge),
    titleLargeEmphasized = titleLargeEmphasized.tuned(TitleLarge),
    titleMedium = titleMedium.tuned(Reading),
    titleMediumEmphasized = titleMediumEmphasized.tuned(Reading),
    titleSmall = titleSmall.tuned(tracking = NoTracking),
    titleSmallEmphasized = titleSmallEmphasized.tuned(tracking = NoTracking),
    bodyLarge = bodyLarge.tuned(Reading),
    bodyLargeEmphasized = bodyLargeEmphasized.tuned(Reading),
    bodyMedium = bodyMedium.tuned(tracking = NoTracking),
    bodyMediumEmphasized = bodyMediumEmphasized.tuned(tracking = NoTracking),
    bodySmall = bodySmall.tuned(tracking = SmallTracking),
    bodySmallEmphasized = bodySmallEmphasized.tuned(tracking = SmallTracking),
    labelLarge = labelLarge.tuned(tracking = NoTracking),
    labelLargeEmphasized = labelLargeEmphasized.tuned(tracking = NoTracking),
    labelMedium = labelMedium.tuned(tracking = LabelTracking),
    labelMediumEmphasized = labelMediumEmphasized.tuned(tracking = LabelTracking),
    labelSmall = labelSmall.tuned(tracking = LabelTracking),
    labelSmallEmphasized = labelSmallEmphasized.tuned(tracking = LabelTracking),
)

/** A step of the retuned scale: its size, line height and tracking. */
private class Step(val size: TextUnit, val lineHeight: TextUnit, val tracking: TextUnit)

/** App labels, the date, settings rows and body copy: Material's 16 sp tier. */
private val Reading = Step(size = 15.sp, lineHeight = 22.sp, tracking = 0.sp)

private val TitleLarge = Step(size = 20.sp, lineHeight = 26.sp, tracking = 0.sp)

private val NoTracking = 0.sp
private val SmallTracking = 0.1.sp
private val LabelTracking = 0.2.sp

private fun TextStyle.tuned(step: Step): TextStyle =
    copy(fontSize = step.size, lineHeight = step.lineHeight, letterSpacing = step.tracking)

private fun TextStyle.tuned(tracking: TextUnit): TextStyle = copy(letterSpacing = tracking)
