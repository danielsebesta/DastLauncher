package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.text.TextStyle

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
