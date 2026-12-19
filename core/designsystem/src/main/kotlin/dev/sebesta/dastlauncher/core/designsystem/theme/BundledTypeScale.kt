package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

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

private class Step(val size: TextUnit, val lineHeight: TextUnit, val tracking: TextUnit)

private val Reading = Step(size = 15.sp, lineHeight = 22.sp, tracking = 0.sp)

private val TitleLarge = Step(size = 20.sp, lineHeight = 26.sp, tracking = 0.sp)

private val NoTracking = 0.sp
private val SmallTracking = 0.1.sp
private val LabelTracking = 0.2.sp

private fun TextStyle.tuned(step: Step): TextStyle =
    copy(fontSize = step.size, lineHeight = step.lineHeight, letterSpacing = step.tracking)

private fun TextStyle.tuned(tracking: TextUnit): TextStyle = copy(letterSpacing = tracking)
