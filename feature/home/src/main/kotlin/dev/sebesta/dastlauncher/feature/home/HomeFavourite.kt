package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntry

sealed interface HomeFavourite {
    @Immutable
    data class App(val entry: AppEntry) : HomeFavourite

    @Immutable
    data class Shortcut(val shortcut: HomeShortcut) : HomeFavourite

    @Immutable
    data class Folder(
        val id: Long,
        val name: String,
        val members: List<HomeFolderMember>,
    ) : HomeFavourite
}
