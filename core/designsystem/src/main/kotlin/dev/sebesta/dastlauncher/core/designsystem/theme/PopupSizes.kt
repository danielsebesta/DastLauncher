package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.ui.unit.dp

/**
 * Where a centred popup card (the Row popup and the Folder popup) sits in the window. The card takes
 * `MaterialTheme.shapes.extraLarge` (28 dp corners), so its shape has no token of its own.
 */
object PopupSizes {
    /** The card's widest extent; on a narrower window it is the window less [EdgeMargin] on each side. */
    val MaxWidth = 360.dp

    /** The gap to the window's left and right edges, equal on both sides so no neighbouring content peeks out. */
    val EdgeMargin = 24.dp

    /**
     * The height a card may always use, even where its share of the window is less (a landscape phone), so that
     * its header, one block and its footer fit before it scrolls.
     */
    val ComfortableHeight = 280.dp

    /** The gap kept above and below the card inside the safe area, so it clears the status and navigation bars. */
    val VerticalMargin = 16.dp
}
