package dev.sebesta.dastlauncher.feature.home.ui

import dev.sebesta.dastlauncher.core.ui.input.LauncherKeyAction

internal sealed interface HomeKeyIntent {
    data object OpenMenu : HomeKeyIntent

    data object OpenSearch : HomeKeyIntent

    data class JumpTo(val entry: Int) : HomeKeyIntent
}

internal fun homeKeyIntent(action: LauncherKeyAction, shownEntry: Int, lastEntry: Int): HomeKeyIntent? {
    val last = lastEntry.coerceAtLeast(0)
    return when (action) {
        LauncherKeyAction.ContextMenu, LauncherKeyAction.HomeMenu -> HomeKeyIntent.OpenMenu
        LauncherKeyAction.Search -> HomeKeyIntent.OpenSearch
        LauncherKeyAction.PreviousSection -> HomeKeyIntent.JumpTo((shownEntry - 1).coerceIn(0, last))
        LauncherKeyAction.NextSection -> HomeKeyIntent.JumpTo((shownEntry + 1).coerceIn(0, last))
        LauncherKeyAction.FirstSection -> HomeKeyIntent.JumpTo(0)
        LauncherKeyAction.LastSection -> HomeKeyIntent.JumpTo(last)
        LauncherKeyAction.Dismiss -> null
    }
}
