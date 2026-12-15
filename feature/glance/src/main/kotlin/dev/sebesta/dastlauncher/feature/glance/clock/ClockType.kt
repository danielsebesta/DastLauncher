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

/** Where a clock style is drawn: large on the wallpaper, or small in a tile of the style grid. */
internal enum class ClockSize { Header, Tile }

/** How big a part of a clock is drawn, inside a [ClockSize]. */
internal enum class ClockStep { Large, Medium, Small, Compact }

/**
 * How heavy a part of a clock is drawn. The weights are the ones the theme's own type roles carry, so the user's
 * custom font and the system-font choice reach every style.
 */
internal enum class ClockWeight { Heavy, Semibold, Regular }

/**
 * The theme's type for one part of a clock. Digits are tabular, so the time does not change width as it ticks, and the
 * line height is relative to the size, because auto-size changes the size.
 */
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

/** Auto-size that shrinks a one-line part to fit its width and never grows past [style]. */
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
        // The display steps sit one role below the scale's largest: a two-line clock at the large display size was a
        // 126 dp block, and the spelled-out words filled half the width (polish audit, 2026-12-15). Compact keeps its
        // own step, clearly below the 36 sp Default and still a clock rather than a caption.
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
