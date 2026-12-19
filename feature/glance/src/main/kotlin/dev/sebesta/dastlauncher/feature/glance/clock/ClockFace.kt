package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.feature.glance.DotMatrixClockOptions
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle

@Composable
internal fun ClockFace(
    style: GlanceClockStyle,
    clock: String,
    ink: ClockInk,
    size: ClockSize,
    modifier: Modifier = Modifier,
    dotMatrix: DotMatrixClockOptions = DotMatrixClockOptions(),
    dateDots: String = "",
    dotMatrixSecondOverride: Int? = null,
) {
    val parts = remember(clock) { ClockParts.of(clock) }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(modifier.clearAndSetSemantics {}) {
            if (parts.minutes == null) {
                DefaultFace(parts, ink, size)
            } else {
                StyledFace(style, parts, ink, size, dotMatrix, dateDots, dotMatrixSecondOverride)
            }
        }
    }
}

@Composable
private fun StyledFace(
    style: GlanceClockStyle,
    parts: ClockParts,
    ink: ClockInk,
    size: ClockSize,
    dotMatrix: DotMatrixClockOptions,
    dateDots: String,
    dotMatrixSecondOverride: Int?,
) {
    when (style) {
        GlanceClockStyle.Default -> DefaultFace(parts, ink, size)

        GlanceClockStyle.Compact -> CompactFace(parts, ink, size)

        GlanceClockStyle.BoldTwoLine -> BoldTwoLineFace(parts, ink, size)

        GlanceClockStyle.TonalTwoLine -> TonalTwoLineFace(parts, ink, size)

        GlanceClockStyle.WeightContrast -> WeightContrastFace(parts, ink, size)

        GlanceClockStyle.SpacedThin -> SpacedThinFace(parts, ink, size)

        GlanceClockStyle.SpelledOut -> SpelledOutFace(parts, ink, size)

        GlanceClockStyle.Divider -> DividerFace(parts, ink, size)

        GlanceClockStyle.DotMatrix -> DotMatrixFace(
            parts,
            ink,
            size,
            dotMatrix,
            dateDots,
            secondOverride = dotMatrixSecondOverride,
        )
    }
}
