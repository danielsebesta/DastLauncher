package dev.sebesta.dastlauncher.feature.apppopup.logic

import androidx.compose.ui.unit.dp

/** Sizes the app-popup spec fixes. Feature code reads them from here instead of repeating literals. */
internal object PopupMetrics {
    val WideWindow = 600.dp
    val MaxSheetWidth = 640.dp
    const val MAX_HEIGHT_FRACTION = 0.85f
    const val MAX_SHORTCUTS = 5
    const val MAX_NAME_LENGTH = 50
    const val MAX_FOLDER_NAME_LENGTH = 30
    const val COMPACT_ACTION_COLUMNS = 4
    const val WIDE_ACTION_COLUMNS = 6
    const val LARGE_FONT_SCALE = 2f
    val ActionMinWidth = 64.dp
}
