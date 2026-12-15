package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/**
 * Sizes the app sheet fixes. Home draws the real icon at [HeaderIcon]; feature code reads these instead of raw dp.
 */
object AppSheetTokens {
    /** App icon in the sheet header, cut to the active app-icon shape. */
    val HeaderIcon = 44.dp

    /** Tonal icon button beside the name (App info, Uninstall); never below the minimum touch target. */
    val HeaderAction = Sizes.MinTouchTarget

    /** Gap between the round buttons beside the name. */
    val HeaderActionGap = Spacing.Small

    /** How much of `errorContainer` the Uninstall button keeps, so it stays a soft tonal cue, not a red disc. */
    const val UNINSTALL_CONTAINER_ALPHA = 0.5f
}
