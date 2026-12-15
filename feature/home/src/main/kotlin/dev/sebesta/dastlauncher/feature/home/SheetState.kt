package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.apps.AppShortcut
import dev.sebesta.dastlauncher.feature.apppopup.ScreenTimeInfo

/** What the view model remembers about the open app sheet; [entry] is null while it is closed. */
internal data class SheetState(
    val entry: AppEntryId? = null,
    val shortcuts: List<AppShortcut> = emptyList(),
    val notice: OptionsNotice? = null,
    /** The Screen time row's data, read off the main thread when the sheet opened; null hides the row. */
    val screenTime: ScreenTimeInfo? = null,
    /** Notification keys whose typed reply is in flight; the card shows its sending state for them. */
    val sendingReplyKeys: Set<String> = emptySet(),
)
