package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

/** Which sheet is open. */
@Immutable
sealed interface PopupPage {
    data class App(val content: AppSheetContent) : PopupPage

    data class Shortcut(val content: ShortcutSheetContent) : PopupPage

    data class Folder(val content: FolderSheetContent) : PopupPage
}
