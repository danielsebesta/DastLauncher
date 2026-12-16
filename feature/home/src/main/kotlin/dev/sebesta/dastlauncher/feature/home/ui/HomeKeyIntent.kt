package dev.sebesta.dastlauncher.feature.home.ui

import dev.sebesta.dastlauncher.core.ui.input.LauncherKeyAction

/** What a launcher key does on home (accessibility-input spec, rule 5). */
internal sealed interface HomeKeyIntent {
    data object OpenMenu : HomeKeyIntent

    data object OpenSearch : HomeKeyIntent

    /** Show rail entry [entry]: 0 is the favourites, so a jump to it closes the app list. */
    data class JumpTo(val entry: Int) : HomeKeyIntent
}

/**
 * The intent of [action] on a home whose column shows rail entry [shownEntry] of 0 to [lastEntry], or null when the
 * key means nothing here. A step past either end stays on it, and from the favourites the next section opens the list.
 */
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
