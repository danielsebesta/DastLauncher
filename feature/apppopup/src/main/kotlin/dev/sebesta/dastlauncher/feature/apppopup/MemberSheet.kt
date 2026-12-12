package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

/** An app or shortcut sheet opened on top of a folder. Back returns to the folder. */
@Immutable
sealed interface MemberSheet {
    data class App(val content: AppSheetContent) : MemberSheet

    data class Shortcut(val content: ShortcutSheetContent) : MemberSheet
}
