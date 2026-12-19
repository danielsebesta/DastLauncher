package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.layout.PaddingValues
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

internal object SearchLayout {
    val Margin = Spacing.Large
    val RowInset = Spacing.Small
    val ContentStart = Spacing.ExtraLarge

    const val LARGE_FONT_SCALE = 1.5f

    val RowContentPadding = PaddingValues(horizontal = RowInset, vertical = Spacing.Small)

    val ToolContentPadding = PaddingValues(horizontal = Margin, vertical = Spacing.Medium)

    val HeadingPadding = PaddingValues(start = ContentStart, end = ContentStart, top = Spacing.Small)
}
