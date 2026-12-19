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

@Composable
@ReadOnlyComposable
fun glanceClockTextStyle(): TextStyle = MaterialTheme.typography.displaySmallEmphasized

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

private val BoldClockLineHeight = 0.9.em

const val GLANCE_CLOCK_MUTED_ALPHA: Float = 0.7f

@Composable
@ReadOnlyComposable
fun glanceClockAutoSize(): TextAutoSize = TextAutoSize.StepBased(
    minFontSize = MaterialTheme.typography.headlineSmallEmphasized.fontSize,
    maxFontSize = MaterialTheme.typography.displaySmallEmphasized.fontSize,
)
