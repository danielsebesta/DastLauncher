package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.ProfileKind

/**
 * Everything the app sheet draws for one entry.
 *
 * The host fills this from memory. This module does not read installed apps, shortcuts or notifications.
 *
 * @property profileLabel the system's name for a work, clone or private profile, when it has one.
 * @property suspendedReason the system's explanation, shown as "Paused by …". Blank uses the generic line.
 * @property capabilities what the host offers for this entry; see [SheetCapabilities].
 * @property hasWidget true when the user has added the one widget this sheet can hold.
 * @property packageName the entry's package, so the sheet can leave out the actions DastLauncher's own entry
 *   never offers. Blank when the host does not know it.
 */
@Immutable
data class AppSheetContent(
    val entryId: String,
    val shownName: String,
    val systemLabel: String,
    val profile: ProfileKind,
    val profileLabel: String? = null,
    val workPaused: Boolean = false,
    val suspended: Boolean = false,
    val suspendedReason: String? = null,
    val archived: Boolean = false,
    val hidden: Boolean = false,
    val isNew: Boolean = false,
    val isFavourite: Boolean = false,
    val canUninstall: Boolean = true,
    val publishesWidgets: Boolean = false,
    val hasCustomIcon: Boolean = false,
    val hasWidget: Boolean = false,
    val isHome: Boolean = true,
    val visibility: Visibility = Visibility.Shown,
    val shortcuts: List<PopupShortcut> = emptyList(),
    val creations: List<ShortcutCreation> = emptyList(),
    val folders: List<FolderSummary> = emptyList(),
    val packageName: String = "",
    val capabilities: SheetCapabilities = SheetCapabilities(),
    /** Installed packs and the current icon choice. Empty packs still offer system, symbols and a monogram. */
    val iconPicker: IconPickerModel = IconPickerModel(),
    /** Active notifications for this entry. Empty leaves the block out; the row popup keeps its own list. */
    val activeNotifications: List<RowNotification> = emptyList(),
    /** True while notification access is off and the sheet should offer the compact access prompt. */
    val notificationAccessOff: Boolean = false,
    /**
     * Keys of the notifications whose inline reply is being sent right now; the host fills this while the reply
     * intent is in flight and clears it when the send resolves. Keys are notification content (spec §2.8), so
     * [toString] prints only the count.
     */
    val sendingReplyKeys: Set<String> = emptySet(),
    /** The Screen time row's data; null when the system has no per-app screen-time screen for this package. */
    val screenTime: ScreenTimeInfo? = null,
    /** The "Music app" switch state: the host marked this entry's package as a music app (parity M3). */
    val isMusicApp: Boolean = false,
    /** The "Pause before opening" switch state: launches of this entry show the usage-breaker pause (parity T5). */
    val pauseBeforeOpening: Boolean = false,
    /** True while this entry is one of Home's suggested rows, so the sheet offers "Don't suggest this app" (H5). */
    val isSuggestion: Boolean = false,
    /** Which blocks this entry's Row popup shows; the App sheet itself is unaffected (parity P9). */
    val popupContent: PopupContentChoice = PopupContentChoice(),
) {
    /** Notification keys and content never reach a log, so only counts are printed (spec §2.8 rule 36). */
    override fun toString(): String =
        "AppSheetContent(notifications=${activeNotifications.size}, sendingReplies=${sendingReplyKeys.size}, " +
            "hasScreenTime=${screenTime != null})"
}
