package dev.sebesta.dastlauncher.feature.settings.modes

import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

/**
 * Pure navigation decisions for the Modes page, kept out of Compose so they are unit-testable:
 * where a settings-search result points, what the root row summarises, and what a picker may
 * hand back into the editor draft.
 */
internal object ModesNavigation {
    /** Editor rows: they exist only once a mode is being edited. */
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

    /**
     * The row a search result plates on the Modes page. A list row plates itself; an editor row
     * plates itself while editing, plates Add mode when there is no mode to edit yet (adding is
     * the way to that row), and otherwise opens no editor by itself — the page plates Add mode
     * only in the empty case and leaves the mode rows to choose from, returning null here so no
     * row is falsely marked. The page still opens on Modes either way.
     */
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

    /**
     * What the settings-root Modes row says under its title: the pinned mode's name, the active
     * mode's name, or automatic. Names come from the user's own modes on this phone; nothing
     * here is logged or backed up.
     */
    fun rootSummary(state: ModesUiState): ModesRootSummary {
        val pinned = state.modes.firstOrNull { it.id == state.manualModeId }
        if (pinned != null) return ModesRootSummary.Pinned(pinned.name)
        val active = state.active.mode
        return if (active != null) ModesRootSummary.Active(active.name) else ModesRootSummary.Automatic
    }

    /**
     * A draft as the editor may hold it, whatever a picker returned: Private Space entries are
     * dropped fail-closed (the picker must not offer them, and this is the second gate), blank
     * and duplicate entries go, and the name is left exactly as typed — trimming is Save's job,
     * so a trailing space while typing is not eaten.
     */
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

/** The root row's summary, localised by the root from the existing modes strings. */
internal sealed interface ModesRootSummary {
    data object Automatic : ModesRootSummary

    data class Pinned(val modeName: String) : ModesRootSummary

    data class Active(val modeName: String) : ModesRootSummary
}
