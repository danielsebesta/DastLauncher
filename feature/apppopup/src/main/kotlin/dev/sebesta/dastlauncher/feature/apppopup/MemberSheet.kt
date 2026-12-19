package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

@Immutable
sealed interface MemberSheet {
    data class App(val content: AppSheetContent) : MemberSheet

    data class Shortcut(val content: ShortcutSheetContent) : MemberSheet
}
