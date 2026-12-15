package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.ui.unit.dp

/**
 * Spacing steps on a 4 dp grid, plus the 2 dp gap for segmented control groups. Feature code uses these
 * instead of raw `dp` values.
 */
object Spacing {
    /** Gap between adjacent items inside a segmented card group or connected button group. */
    val SegmentedGap = 2.dp

    val ExtraSmall = 4.dp
    val Small = 8.dp
    val Medium = 12.dp
    val Large = 16.dp
    val ExtraLarge = 24.dp
    val ExtraExtraLarge = 32.dp
}
