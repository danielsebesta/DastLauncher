package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.em

/**
 * The glance clock's type: Material 3's emphasised display style, which nothing else in the app uses
 * (`docs/design/type-shape-motion.md`).
 *
 * Pair it with [glanceClockAutoSize] and `maxLines = 1`, so the clock is the one editorial moment on home.
 */
@Composable
@ReadOnlyComposable
fun glanceClockTextStyle(): TextStyle = MaterialTheme.typography.displayMediumEmphasized

/**
 * Large, heavy bundled type with tabular digits for the two-line glance clock. The line height is relative to the font
 * size and trimmed, because auto-size changes the size and a fixed display line height leaves a wide gap between
 * the hours and the minutes.
 */
@Composable
@ReadOnlyComposable
fun glanceBoldClockTextStyle(): TextStyle = MaterialTheme.typography.displayLargeEmphasized.copy(
    fontFamily = CustomFontState.file?.let { FontFamily(Font(it)) } ?: glanceBoldClockFamily,
    fontWeight = FontWeight.Black,
    fontFeatureSettings = "tnum",
    lineHeight = BoldClockLineHeight,
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.Both,
    ),
)

/** Auto-size for the two-line clock: it may grow to the large display step, since each line holds only two digits. */
@Composable
@ReadOnlyComposable
fun glanceBoldClockAutoSize(): TextAutoSize = TextAutoSize.StepBased(
    minFontSize = MaterialTheme.typography.headlineSmallEmphasized.fontSize,
    maxFontSize = MaterialTheme.typography.displayLargeEmphasized.fontSize,
)

private val BoldClockLineHeight = 0.86.em

/**
 * The clock's step-down: the largest emphasised size between the headline and the display steps that keeps the time
 * on one line. At 200 % font scale the digits shrink within that range instead of wrapping
 * (`docs/specs/glance-header.md`, section 5).
 */
@Composable
@ReadOnlyComposable
fun glanceClockAutoSize(): TextAutoSize = TextAutoSize.StepBased(
    minFontSize = MaterialTheme.typography.headlineSmallEmphasized.fontSize,
    maxFontSize = MaterialTheme.typography.displayMediumEmphasized.fontSize,
)
