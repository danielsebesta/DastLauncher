package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.layout.PaddingValues
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/**
 * The search screen's two horizontal axes, so that nothing drifts to a third (polish audit S2, 2026-12-15).
 *
 * Every container (the field, the first chip, the best-match pill, a permission card) starts at [Margin], the same
 * 16 dp the field keeps from the screen edge. What sits inside a row (icon, heading text, message lines) starts at
 * [Margin] + [RowInset] = 24 dp, the content axis of home, so the 40 dp icon sits concentric with the pill's round end.
 */
internal object SearchLayout {
    val Margin = Spacing.Large
    val RowInset = Spacing.Small
    val ContentStart = Spacing.ExtraLarge

    /** From this font scale on, the permission card stacks its actions under its text. */
    const val LARGE_FONT_SCALE = 1.5f

    /** Inside a result row, which the list has already inset by [Margin]. */
    val RowContentPadding = PaddingValues(horizontal = RowInset, vertical = Spacing.Small)

    /**
     * Inside a calculator, converter or time-zone answer. Its two lines of large numbers sit in a pill whose round
     * ends would crowd them at [RowContentPadding], so the answer keeps a full [Margin] from the pill's edge.
     */
    val ToolContentPadding = PaddingValues(horizontal = Margin, vertical = Spacing.Medium)

    /** A block heading's text, on the rows' content axis. */
    val HeadingPadding = PaddingValues(start = ContentStart, end = ContentStart, top = Spacing.Small)
}
