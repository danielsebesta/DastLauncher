package dev.sebesta.dastlauncher.feature.apppopup.logic

import androidx.compose.ui.unit.dp

internal object PopupMetrics {
    val WideWindow = 600.dp
    val MaxSheetWidth = 640.dp
    const val MAX_HEIGHT_FRACTION = 0.85f
    const val ROW_POPUP_HEIGHT_FRACTION = 0.6f
    const val ROW_POPUP_WIDGET_FRACTION = 0.3f
    const val ROW_POPUP_BACK_SHRINK = 0.6f
    const val MAX_NOTIFICATION_CARDS = 5
    const val MAX_NOTIFICATION_ACTIONS = 4
    const val NOTIFICATION_BODY_LINES = 4
    const val REPLY_FIELD_LINES = 4
    const val ACTION_CONFIRM_MILLIS = 2_000L
    const val MAX_SHORTCUTS = 5
    const val MAX_NAME_LENGTH = 50
    const val MAX_FOLDER_NAME_LENGTH = 30
    const val COMPACT_ACTION_COLUMNS = 4
    const val WIDE_ACTION_COLUMNS = 6
    const val LARGE_FONT_SCALE = 2f
    val ActionMinWidth = 64.dp

    const val DISMISS_UNDO_MILLIS = 1_000L
}
