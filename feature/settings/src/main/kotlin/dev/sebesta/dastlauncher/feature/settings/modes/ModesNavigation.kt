package dev.sebesta.dastlauncher.feature.settings.modes

import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

internal object ModesNavigation {
    private val editorRows: Set<SearchableSetting> = setOf(
        SearchableSetting.ModeName,
        SearchableSetting.ModeFavourites,
        SearchableSetting.ModeHidden,
        SearchableSetting.ModeWallpaper,
        SearchableSetting.ModeSchedule,
        SearchableSetting.ModeNfc,
        SearchableSetting.ModeDelete,
    )

    fun isEditorRow(entry: SearchableSetting?): Boolean = entry in editorRows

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

    fun rootSummary(state: ModesUiState): ModesRootSummary {
        val pinned = state.modes.firstOrNull { it.id == state.manualModeId }
        if (pinned != null) return ModesRootSummary.Pinned(pinned.name)
        val active = state.active.mode
        return if (active != null) ModesRootSummary.Active(active.name) else ModesRootSummary.Automatic
    }

    fun sanitiseDraft(draft: LauncherMode): LauncherMode = draft.copy(
        favourites = draft.favourites.cleanEntries(),
        hidden = draft.hidden.cleanEntries(),
        wallpaperRef = draft.wallpaperRef?.takeIf { it.isNotBlank() },
        nfcTagId = draft.nfcTagId?.takeIf { it.isNotBlank() },
    )

    private fun List<dev.sebesta.dastlauncher.core.model.ModeEntry>.cleanEntries() =
        filter { it.profileKind != ProfileKind.Private }
            .filter { it.packageName.isNotBlank() && it.activityName.isNotBlank() }
            .distinct()
}

internal sealed interface ModesRootSummary {
    data object Automatic : ModesRootSummary

    data class Pinned(val modeName: String) : ModesRootSummary

    data class Active(val modeName: String) : ModesRootSummary
}
