package dev.sebesta.dastlauncher.core.ui.modes

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.isModeHidden
import dev.sebesta.dastlauncher.core.model.overlayFavourites
import dev.sebesta.dastlauncher.core.model.resolveModeEntries

class ModePreviewSource(
    entries: List<AppEntry>,
    favourites: List<ModeEntry>,
    val showLabels: Boolean,
    val dimPercent: Int,
) {
    private val visible = entries.filter {
        it.profileKind != ProfileKind.Private && it.hiddenLevel == HiddenLevel.Shown &&
            !it.isArchived && !it.isProfilePaused
    }
    private val saved = favourites.filterNot { it.profileKind == ProfileKind.Private }

    internal fun rows(mode: LauncherMode): ModePreviewRows {
        val apps = visible.filterNot { it.isModeHidden(mode.hidden) }
        val wanted = overlayFavourites(saved, mode)
        val favourites = resolveModeEntries(visible, wanted).filterNot { it.isModeHidden(mode.hidden) }
        return ModePreviewRows(favourites, apps)
    }

    override fun toString() = "ModePreviewSource(count=${visible.size})"
}

internal class ModePreviewRows(val favourites: List<AppEntry>, val apps: List<AppEntry>)
