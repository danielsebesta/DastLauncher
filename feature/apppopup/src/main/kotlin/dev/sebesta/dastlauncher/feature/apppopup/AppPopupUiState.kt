package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

/**
 * The subject of the sheet.
 *
 * Pages inside a sheet, such as rename or the folder picker, are the screen's own navigation.
 */
@Immutable
data class AppPopupUiState(
    val page: PopupPage,
    val thumbSide: ThumbSide = ThumbSide.Right,
    val fold: FoldSpan? = null,
    val notice: PopupNotice? = null,
)
