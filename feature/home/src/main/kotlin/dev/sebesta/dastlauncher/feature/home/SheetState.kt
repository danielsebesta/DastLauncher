package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.apps.AppShortcut

/** What the view model remembers about the open app sheet; [entry] is null while it is closed. */
internal data class SheetState(
    val entry: AppEntryId? = null,
    val shortcuts: List<AppShortcut> = emptyList(),
    val notice: OptionsNotice? = null,
)
