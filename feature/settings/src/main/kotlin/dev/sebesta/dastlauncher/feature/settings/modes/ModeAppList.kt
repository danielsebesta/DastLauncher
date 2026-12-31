package dev.sebesta.dastlauncher.feature.settings.modes

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.feature.settings.R

internal enum class ModeAppList(
    @param:StringRes val title: Int,
    val of: (LauncherMode) -> List<ModeEntry>,
    private val replace: (LauncherMode, List<ModeEntry>) -> LauncherMode,
) {
    Favourites(R.string.settings_mode_favourites, { it.favourites }, { mode, apps -> mode.copy(favourites = apps) }),
    Hidden(R.string.settings_mode_hidden, { it.hidden }, { mode, apps -> mode.copy(hidden = apps) }),
    ;

    fun suggestedFrom(apps: List<ModeAppOption>): List<ModeAppOption> =
        if (this == Hidden) DistractingApps.suggestedFrom(apps) else emptyList()

    fun toggled(mode: LauncherMode, app: ModeEntry, chosen: Boolean): LauncherMode {
        val others = of(mode).filter { it != app }
        return replace(mode, if (chosen) others + app else others)
    }
}
