package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.ui.unit.dp

/** Corner-radius tokens for grouped controls that pair outer radii with tighter inner seams. */
object CornerRadius {
    /** Outer corners of a segmented card group (Material 3 `LargeIncreased`). */
    val SegmentedOuter = 20.dp

    /** The plate a row on the wallpaper wears while pressed, dragged or chosen (Material 3 `LargeIncreased`). */
    val RowPlate = 20.dp

    /** Inner corners between adjacent rows in a segmented card group (Material 3 `ExtraSmall`). */
    val SegmentedInner = 4.dp

    /** Outer corners of a connected button group (Material 3 `LargeIncreased`). */
    val ConnectedButtonOuter = 20.dp

    /** Inner corners between adjacent tiles in a connected button group. */
    val ConnectedButtonInner = 6.dp
}
