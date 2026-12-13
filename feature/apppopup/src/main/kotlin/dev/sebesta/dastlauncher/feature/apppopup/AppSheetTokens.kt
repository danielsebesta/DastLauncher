package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.ui.unit.dp

/**
 * Sizes the app sheet fixes. Home draws the real icon at [HeaderIcon]; feature code reads these instead of raw dp.
 */
object AppSheetTokens {
    /** App icon in the sheet header, cut to the active app-icon shape. */
    val HeaderIcon = 44.dp

    /** Compact tonal icon button beside the name (App info, Uninstall). */
    val HeaderAction = 40.dp
}
