package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.ui.unit.dp

/** Corner-radius tokens for grouped controls that pair outer radii with tighter inner seams. */
object CornerRadius {
    /** Outer corners of a segmented card group and of a connected button group (Material 3 `LargeIncreased`). */
    val SegmentedOuter = 20.dp

    /** The plate a row on the wallpaper wears while pressed, dragged or chosen (Material 3 `LargeIncreased`). */
    val RowPlate = 20.dp

    /** Inner corners between rows of a segmented card group or tiles of a connected button group (`ExtraSmall`). */
    val SegmentedInner = 4.dp

    /**
     * Outer corners of a connected button tile while it is selected or pressed: more than half the
     * tile's height, so the group's ends round to a stadium. Inner seams use
     * [ConnectedButtonActiveInner] instead, so a selected tile never tears the group's silhouette
     * open at the seams.
     */
    val ConnectedButtonActive = 32.dp

    /**
     * Inner seams of a connected button tile while selected or pressed: rounder than
     * [SegmentedInner], still a seam.
     */
    val ConnectedButtonActiveInner = 12.dp
}
