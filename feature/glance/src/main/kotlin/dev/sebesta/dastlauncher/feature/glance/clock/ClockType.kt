package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import dev.sebesta.dastlauncher.core.designsystem.theme.glanceBoldClockTextStyle

internal enum class ClockSize { Header, Tile }

internal enum class ClockStep { Large, Medium, Small, Compact }

internal enum class ClockWeight { Heavy, Semibold, Regular }

@Composable
@ReadOnlyComposable
internal fun clockTextStyle(size: ClockSize, step: ClockStep, weight: ClockWeight): TextStyle {
    val fontSize = sizeReference(size, step).fontSize
    return when (weight) {
        ClockWeight.Heavy -> glanceBoldClockTextStyle().copy(fontSize = fontSize)
        ClockWeight.Semibold -> MaterialTheme.typography.displayLargeEmphasized.tabular(fontSize)
        ClockWeight.Regular -> MaterialTheme.typography.bodyLarge.tabular(fontSize)
    }
}

@Composable
@ReadOnlyComposable
internal fun clockAutoSize(style: TextStyle): TextAutoSize {
    val smallest = MaterialTheme.typography.labelLarge.fontSize
    val largest = style.fontSize
    return TextAutoSize.StepBased(minFontSize = if (smallest < largest) smallest else largest, maxFontSize = largest)
}

@Composable
@ReadOnlyComposable
private fun sizeReference(size: ClockSize, step: ClockStep): TextStyle = with(MaterialTheme.typography) {
    when (size) {
        ClockSize.Header -> when (step) {
            ClockStep.Large -> displayMediumEmphasized
            ClockStep.Medium -> displaySmallEmphasized
            ClockStep.Small -> headlineLargeEmphasized
            ClockStep.Compact -> headlineMediumEmphasized
        }

        ClockSize.Tile -> when (step) {
            ClockStep.Large -> headlineMediumEmphasized
            ClockStep.Medium -> headlineSmallEmphasized
            ClockStep.Small -> titleLargeEmphasized
            ClockStep.Compact -> titleMediumEmphasized
        }
    }
}

private fun TextStyle.tabular(fontSize: TextUnit): TextStyle = copy(
    fontSize = fontSize,
    fontFeatureSettings = "tnum",
    lineHeight = CLOCK_LINE_HEIGHT,
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.Both,
    ),
)

private val CLOCK_LINE_HEIGHT = 0.9.em
