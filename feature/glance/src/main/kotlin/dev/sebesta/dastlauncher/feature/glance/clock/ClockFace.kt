package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle

/**
 * The time of day drawn in [style]: the one place that maps a style to its composable. It draws only; whoever holds
 * it adds the tap and the accessibility description, so the same face serves the header and its preview tile.
 *
 * Digits keep their left-to-right order in a right-to-left layout, as a time does everywhere else; the face as a whole
 * still takes the layout's start edge from its parent.
 *
 * @param clock the device's own clock text; a text without hours and minutes is drawn whole.
 */
@Composable
internal fun ClockFace(
    style: GlanceClockStyle,
    clock: String,
    ink: ClockInk,
    size: ClockSize,
    modifier: Modifier = Modifier,
) {
    val parts = remember(clock) { ClockParts.of(clock) }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(modifier.clearAndSetSemantics {}) {
            if (parts.minutes == null) {
                DefaultFace(parts, ink, size)
            } else {
                StyledFace(style, parts, ink, size)
            }
        }
    }
}

@Composable
private fun StyledFace(style: GlanceClockStyle, parts: ClockParts, ink: ClockInk, size: ClockSize) {
    when (style) {
        GlanceClockStyle.Default -> DefaultFace(parts, ink, size)
        GlanceClockStyle.BoldTwoLine -> BoldTwoLineFace(parts, ink, size)
        GlanceClockStyle.OutlineTwoLine -> OutlineTwoLineFace(parts, ink, size)
        GlanceClockStyle.TonalTwoLine -> TonalTwoLineFace(parts, ink, size)
        GlanceClockStyle.WeightContrast -> WeightContrastFace(parts, ink, size)
        GlanceClockStyle.SpacedThin -> SpacedThinFace(parts, ink, size)
        GlanceClockStyle.DigitGrid -> DigitGridFace(parts, ink, size)
        GlanceClockStyle.VerticalColumn -> VerticalColumnFace(parts, ink, size)
        GlanceClockStyle.SpelledOut -> SpelledOutFace(parts, ink, size)
        GlanceClockStyle.Pill -> PillFace(parts, ink, size)
        GlanceClockStyle.SideMinutes -> SideMinutesFace(parts, ink, size)
        GlanceClockStyle.Divider -> DividerFace(parts, ink, size)
    }
}
