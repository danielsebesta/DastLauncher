package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntry

/** One row of the favourites block as the column shows it: a plain favourite, or a folder with its apps resolved. */
sealed interface HomeFavourite {
    @Immutable
    data class App(val entry: AppEntry) : HomeFavourite

    /**
     * A folder row. [members] holds the apps the index still has, in the user's order, and is never empty: a folder
     * with no member to show is not a row (folders spec rule 5).
     */
    @Immutable
    data class Folder(
        val id: Long,
        val name: String,
        val members: List<AppEntry>,
    ) : HomeFavourite
}
