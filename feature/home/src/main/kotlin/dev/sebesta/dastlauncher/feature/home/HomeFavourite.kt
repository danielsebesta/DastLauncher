package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntry

/**
 * One row of the favourites block as the column shows it: a plain favourite app, a pinned shortcut (a PWA
 * another app asked to pin, or one pinned from an App sheet), or a folder with its members resolved.
 * Every variant is one slot of the block, so reorder positions count shortcut rows too.
 */
sealed interface HomeFavourite {
    @Immutable
    data class App(val entry: AppEntry) : HomeFavourite

    @Immutable
    data class Shortcut(val shortcut: HomeShortcut) : HomeFavourite

    /**
     * A folder row. [members] holds the apps and shortcuts the index and the system still have, in the
     * user's order, and is never empty: a folder with no member to show is not a row (folders spec rule 5).
     * A folder holding only a shortcut is a row like any other.
     */
    @Immutable
    data class Folder(
        val id: Long,
        val name: String,
        val members: List<HomeFolderMember>,
    ) : HomeFavourite
}
