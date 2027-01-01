package dev.sebesta.dastlauncher.feature.settings.modes

import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

internal object ModesNavigation {
    private val editorRows: Set<SearchableSetting> = setOf(
        SearchableSetting.ModeName,
        SearchableSetting.ModeFavourites,
        SearchableSetting.ModeHidden,
        SearchableSetting.ModeWallpaper,
        SearchableSetting.ModeMonochrome,
        SearchableSetting.ModeSchedule,
        SearchableSetting.ModeDoNotDisturb,
        SearchableSetting.ModeNfc,
        SearchableSetting.ModeDelete,
    )

    fun highlightFor(
        entry: SearchableSetting?,
        hasModes: Boolean,
        editing: Boolean,
    ): SearchableSetting? = when {
        entry == null -> null
        entry !in editorRows -> entry
        editing -> entry
        !hasModes -> SearchableSetting.ModeAdd
        else -> null
    }

    fun modeToOpenFor(entry: SearchableSetting?, state: ModesUiState, editing: Boolean): LauncherMode? {
        if (entry !in editorRows || editing || !state.isLoaded) return null
        return state.modes.firstOrNull { it.id == state.active.mode?.id } ?: state.modes.firstOrNull()
    }

    fun sanitiseDraft(draft: LauncherMode): LauncherMode = draft.copy(
        favourites = draft.favourites.cleanEntries(),
        hidden = draft.hidden.cleanEntries(),
        wallpaperRef = draft.wallpaperRef?.takeIf { it.isNotBlank() },
        nfcTagId = draft.nfcTagId?.takeIf { it.isNotBlank() },
    )

    private fun List<ModeEntry>.cleanEntries() =
        filter { it.profileKind != ProfileKind.Private }
            .filter { it.packageName.isNotBlank() && it.activityName.isNotBlank() }
            .distinct()
}
