package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.isModeHidden
import dev.sebesta.dastlauncher.core.model.modeHiddenExtra

internal fun AppIndex.offeredApps(mode: LauncherMode?): List<AppEntry> {
    val extra = modeHiddenExtra(entries, mode)
    return entries.filter { app ->
        app.profileKind != ProfileKind.Private &&
            app.hiddenLevel == HiddenLevel.Shown &&
            !app.isSuspended &&
            !app.isProfilePaused &&
            !app.isModeHidden(extra)
    }
}
