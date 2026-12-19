package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.core.model.UndoAnnouncementKind
import dev.sebesta.dastlauncher.data.media.MusicAppSuggestion
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.data.usagebreaker.UsageBreakerPauseSettings
import dev.sebesta.dastlauncher.feature.apppopup.FolderSheetContent
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastButtonState
import dev.sebesta.dastlauncher.feature.home.data.DastLauncherSection
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import kotlin.time.Duration

sealed interface HomeUiState {
    /** The app index has not finished its first snapshot. */
    data object Loading : HomeUiState

    /** The app index could not be read; it keeps retrying in the background. */
    data object Unavailable : HomeUiState

    @Immutable
    data class Ready(
        /** The favourites block in order: plain favourites and folders (folders spec rule 1). */
        val favouriteItems: List<HomeFavourite>,
        /** The alphabetical list: apps and listed shortcuts under one set of letters, rail included. */
        val sections: List<HomeSection>,
        val workApps: WorkApps? = null,
        /** Null when there is no private space, or while it is locked and the system hides it. */
        val privateSpace: PrivateSpace? = null,
        val privateSection: PrivateSectionState = PrivateSectionState(),
        val preferences: HomePreferences = HomePreferences(),
        /** The user's configured gesture bindings (gestures spec section 2.1, parity X4, S1). */
        val gestures: GestureBindings = GestureBindings.Defaults,
        /** Eligible count and newest preview per app; empty while notification access is off. */
        val notifications: Map<NotificationAppKey, AppNotifications> = emptyMap(),
        /** Whether the system lets DastLauncher read notifications; while false rows show no indicator. */
        val notificationAccessGranted: Boolean = true,
        /** True while DastLauncher is not the home app and the user has not dismissed the card this start. */
        val showNotHomeCard: Boolean = false,
        /** The apps installed inside the recently installed window, newest first; empty hides the card. */
        val recentlyInstalled: List<AppEntry> = emptyList(),
        /**
         * The synthetic "DastLauncher" section at the very end of the app list: a compact second entry point to
         * the recently installed apps plus a "DastLauncher settings" row. Always present while the list is open.
         */
        val dastLauncherSection: DastLauncherSection = DastLauncherSection(emptyList()),
        /**
         * The suggested most-used apps filling the end of the favourites block (parity H5), most-used first and
         * excluding the favourites themselves; empty when suggestions are off or nothing qualifies.
         */
        val suggestedApps: List<AppEntry> = emptyList(),
        val optionsFor: AppOptions? = null,
        /** The Shortcut sheet while it is open, or null. It sits under an App sheet opened from it. */
        val shortcutSheet: ShortcutSheetState? = null,
        /** Empty-space long-press home menu (gestures r17–20); distinct from the glance header menu. */
        val homeMenuOpen: Boolean = false,
        /** The quick-action sheet (parity X5), opened by the Dast Button's Quick actions action. */
        val cornerActionsOpen: Boolean = false,
        /** The Dast Button in the bottom corner (parity L7, X5); null while the user turned it off. */
        val dastButton: DastButtonState? = DastButtonState(),
        /** The Dast Button's long-press chooser of what a tap does, open over home. */
        val dastChooserOpen: Boolean = false,
        /** The clock and favourites are being moved: a handle shows and the rest of home takes no touches. */
        val movingBlock: Boolean = false,
        /** The Edit favourites sheet is open: the block is reordered with arrows (parity H4). */
        val editingFavourites: Boolean = false,
        /** The Folder sheet's content while it is open, or null. It sits under an App sheet opened from a member. */
        val folderSheet: FolderSheetContent? = null,
        val rowPopup: HomeRowPopup? = null,
        /** The paused work app the user tapped, waiting for "Turn on" or "Cancel". */
        val pausedPrompt: AppEntry? = null,
        /** The flagged app whose launch is waiting for its pause screen to finish. */
        val breakerPause: BreakerPause? = null,
        val message: HomeMessage? = null,
        /** Rises each time the column must return to rest: Home pressed, or Home stopped (spec rules 9 and 10). */
        val restRequests: Int = 0,
        /** Rises each time Home pressed on a settled home runs its Open search binding; the host shows search. */
        val searchRequests: Int = 0,
        /** Rises each time a row swipe found nothing for the Row popup and opened the App sheet; home ticks once. */
        val popupFallbacks: Int = 0,
        /** Rises each time Home pressed on a settled home runs its Lock screen binding; the route locks. */
        val lockRequests: Int = 0,
        /** The media card at the head of the home column; null when no session qualifies (spec 2.6). */
        val mediaCard: HomeMediaCard? = null,
        /** The headphone music-app suggestion under the header; null while nothing qualifies (parity M3). */
        val musicSuggestion: MusicAppSuggestion? = null,
        /** The pause length the usage-breaker screen counts down for a flagged app (parity T5). */
        val breakerPauseLength: Duration = UsageBreakerPauseSettings.DEFAULT_PAUSE_LENGTH,
        /**
         * The rail teach hint may show (parity O4): the rail is on, its stored showings are below the maximum
         * and it was not dismissed yet this start. The surface still gates it on home being at rest.
         */
        val railTeach: Boolean = false,
    ) : HomeUiState {
        /** The plain favourite apps, in order. A folder's apps are not plain favourites. */
        val favourites: List<AppEntry>
            get() = favouriteItems.filterIsInstance<HomeFavourite.App>().map { it.entry }

        /** True while a sheet or popup is open over the column; the rail then stays away and touches stay on it. */
        val sheetOpen: Boolean
            get() = optionsFor != null ||
                shortcutSheet != null ||
                folderSheet != null ||
                rowPopup != null ||
                homeMenuOpen ||
                cornerActionsOpen ||
                dastChooserOpen
    }
}

sealed interface HomeMessage {
    /**
     * An action that can still be taken back: the snackbar announces [kind] for [label] as a live
     * region and offers Undo until [deadlineElapsedMs] on the monotonic clock, dismissing as [plan]
     * says. The deadline, not a remaining count, travels in state, so a snackbar rebuilt after
     * rotation shows exactly the window left and never a fresh one. [shortcutRemoval] carries the
     * shortcut wording (which list it left); it is null for the model actions. The label is never
     * a Private Space entry's — such an offer is refused before it can be shown — and still never
     * prints: [toString] is the kind and the plan only.
     */
    data class Undoable(
        val kind: UndoAnnouncementKind,
        val label: String,
        val plan: UndoSnackbarPlan,
        val deadlineElapsedMs: Long,
        val shortcutRemoval: ShortcutRemovalKind? = null,
    ) : HomeMessage {
        override fun toString(): String =
            "HomeMessage.Undoable(kind=$kind, extended=${plan.extendedForAccessibility})"
    }

    /** The same announcement with no Undo: the offer was refused, so the action simply stands. */
    data class Announcement(val kind: UndoAnnouncementKind, val label: String) : HomeMessage {
        override fun toString(): String = "HomeMessage.Announcement(kind=$kind)"
    }

    /** Undo landed; announced briefly so the outcome is spoken, not only seen. */
    data class UndoRestored(val kind: UndoAnnouncementKind, val label: String) : HomeMessage {
        override fun toString(): String = "HomeMessage.UndoRestored(kind=$kind)"
    }

    /** Undo was tapped but the inverse write failed; the action stands. */
    data object UndoFailed : HomeMessage

    data class AppUnavailable(val label: String) : HomeMessage

    /** A disabled shortcut was tapped; [message] is the owning app's own words when it gave any (rule 16). */
    data class ShortcutDisabled(val message: String?) : HomeMessage

    /** A shortcut whose id its owner no longer publishes was tapped. */
    data class ShortcutUnavailable(val label: String) : HomeMessage

    /** The system refused to start a shortcut: no home role, or a locked profile (rule 50). */
    data object ShortcutRefused : HomeMessage

    /** A shortcut left favourites with no Undo to offer (no snapshot, or the offer was refused). */
    data class ShortcutRemovedFromFavourites(val label: String, val listed: Boolean) : HomeMessage

    /** A listed shortcut was removed completely, with no Undo to offer. */
    data class ShortcutRemovedFromList(val label: String) : HomeMessage

    /** A shortcut joined favourites. */
    data class ShortcutAddedToFavourites(val label: String) : HomeMessage

    /** A shortcut left a folder, with no Undo to offer. */
    data class ShortcutRemovedFromFolder(val label: String) : HomeMessage

    /** A shortcut in a paused profile was tapped; nothing was started. */
    data class ShortcutPaused(val label: String) : HomeMessage

    /** The platform refused the notification shade (gestures spec rule 41). */
    data object NotificationShadeUnavailable : HomeMessage

    /** The platform refused quick settings (gestures spec rule 41). */
    data object QuickSettingsUnavailable : HomeMessage

    /** The lock service is off, so a Lock screen binding cannot run (gestures spec rules 41-42). */
    data object ScreenLockUnavailable : HomeMessage

    /** No app took the still-image camera intent of the Dast Button. */
    data object CameraUnavailable : HomeMessage

    /** The system refused the torch, usually because another app holds the camera. */
    data object FlashlightUnavailable : HomeMessage

    /** No app took the calculator, alarms or calendar intent of the Dast Button. */
    data object SystemAppUnavailable : HomeMessage
}

/**
 * What the view model remembers about the open Shortcut sheet.
 *
 * @property isFavourite the shortcut currently has a favourite row, so the sheet offers removing it
 *   rather than adding it.
 * @property origin where the sheet was opened from; a folder origin offers leaving that folder.
 */
@Immutable
data class ShortcutSheetState(
    val shortcut: HomeShortcut,
    val isFavourite: Boolean,
    val origin: ShortcutSheetOriginState = ShortcutSheetOriginState.Home,
    /** Every folder, for the sheet's Folder page; [ShortcutFolderOption.isMember] is read live. */
    val folders: List<ShortcutFolderOption> = emptyList(),
)

/** One folder on the Shortcut sheet's Folder page. */
@Immutable
data class ShortcutFolderOption(
    val id: Long,
    val name: String,
    val isMember: Boolean,
)

/** Where a Shortcut sheet was opened from, as the UI state carries it. */
sealed interface ShortcutSheetOriginState {
    data object Home : ShortcutSheetOriginState

    data class Folder(val folderId: Long) : ShortcutSheetOriginState
}
