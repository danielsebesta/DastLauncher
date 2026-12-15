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
 * (`docs/design/type-shape-motion.md`). The small display step: the clock is the one editorial moment on home, but a
 * calm one, and it shares the screen with the favourites rather than towering over them (polish audit, 2026-12-15).
 *
 * Pair it with [glanceClockAutoSize] and `maxLines = 1`.
 */
@Composable
@ReadOnlyComposable
fun glanceClockTextStyle(): TextStyle = MaterialTheme.typography.displaySmallEmphasized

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

// Tight enough to read as one block, loose enough that the lines of Black digits do not touch.
private val BoldClockLineHeight = 0.9.em

/**
 * How much of the main ink the muted part of a clock keeps: the minutes of the tonal styles and the divider rule. Low
 * enough to read as a second tone beside the main digits, high enough that large digits keep 3:1 over the scrim.
 */
const val GLANCE_CLOCK_MUTED_ALPHA: Float = 0.7f

/**
 * The clock's step-down: the largest emphasised size between the headline and the display steps that keeps the time
 * on one line. At 200 % font scale the digits shrink within that range instead of wrapping
 * (`docs/specs/glance-header.md`, section 5).
 */
@Composable
@ReadOnlyComposable
fun glanceClockAutoSize(): TextAutoSize = TextAutoSize.StepBased(
    minFontSize = MaterialTheme.typography.headlineSmallEmphasized.fontSize,
    maxFontSize = MaterialTheme.typography.displaySmallEmphasized.fontSize,
)
