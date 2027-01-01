package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeActivation
import dev.sebesta.dastlauncher.core.model.ModeAutomation
import dev.sebesta.dastlauncher.core.model.ModeBackground
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.core.model.UndoAnnouncementKind
import dev.sebesta.dastlauncher.core.ui.modes.ModePreviewSource
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.media.MusicAppSuggestion
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.data.usagebreaker.UsageBreakerPauseSettings
import dev.sebesta.dastlauncher.feature.apppopup.FolderSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.IconPickerModel
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastButtonState
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import kotlin.time.Duration

sealed interface HomeUiState {
    data object Loading : HomeUiState

    data object Unavailable : HomeUiState

    @Immutable
    data class Ready(
        val favouriteItems: List<HomeFavourite>,
        val sections: List<HomeSection>,
        val workApps: WorkApps? = null,
        val privateSpace: PrivateSpace? = null,
        val privateSection: PrivateSectionState = PrivateSectionState(),
        val preferences: HomePreferences = HomePreferences(),
        val gestures: GestureBindings = GestureBindings.Defaults,
        val notifications: Map<NotificationAppKey, AppNotifications> = emptyMap(),
        val notificationAccessGranted: Boolean = true,
        val showNotHomeCard: Boolean = false,
        val suggestedApps: List<AppEntry> = emptyList(),
        val optionsFor: AppOptions? = null,
        val shortcutSheet: ShortcutSheetState? = null,
        val homeMenuOpen: Boolean = false,
        val cornerActionsOpen: Boolean = false,
        val dastButton: DastButtonState? = DastButtonState(),
        val dastChooserOpen: Boolean = false,
        val movingBlock: Boolean = false,
        val editingFavourites: Boolean = false,
        val folderSheet: FolderSheetContent? = null,
        val folderApps: List<AppSection> = emptyList(),
        val rowPopup: HomeRowPopup? = null,
        val pausedPrompt: AppEntry? = null,
        val breakerPause: BreakerPause? = null,
        val message: HomeMessage? = null,
        val restRequests: Int = 0,
        val homePressRequest: HomePressRequest = HomePressRequest(),
        val lockRequests: Int = 0,
        val mediaCard: HomeMediaCard? = null,
        val musicSuggestion: MusicAppSuggestion? = null,
        val breakerPauseLength: Duration = UsageBreakerPauseSettings.DEFAULT_PAUSE_LENGTH,
        val underlyingFavouriteItems: List<HomeFavourite> = favouriteItems,
        val favouriteRows: Map<String, FavouriteItem> = emptyMap(),
        val modeSwitcher: ModeSwitcherState = ModeSwitcherState(),
        val modeAnnouncement: ModeAnnouncement? = null,
    ) : HomeUiState {
        val favourites: List<AppEntry>
            get() = favouriteItems.filterIsInstance<HomeFavourite.App>().map { it.entry }

        val sheetOpen: Boolean
            get() = optionsFor != null ||
                shortcutSheet != null ||
                folderSheet != null ||
                rowPopup != null ||
                homeMenuOpen ||
                cornerActionsOpen ||
                dastChooserOpen ||
                modeSwitcher.open

        val backLeavesOverlay: Boolean
            get() = sheetOpen ||
                editingFavourites ||
                movingBlock ||
                pausedPrompt != null ||
                breakerPause != null
    }
}

sealed interface HomeMessage {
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

    data class Announcement(val kind: UndoAnnouncementKind, val label: String) : HomeMessage {
        override fun toString(): String = "HomeMessage.Announcement(kind=$kind)"
    }

    data class UndoRestored(val kind: UndoAnnouncementKind, val label: String) : HomeMessage {
        override fun toString(): String = "HomeMessage.UndoRestored(kind=$kind)"
    }

    data object UndoFailed : HomeMessage

    data class ModeNotice(val kind: Kind, val modeName: String? = null) : HomeMessage {
        enum class Kind { UnknownTag, KeptManualPin }

        override fun toString(): String = "HomeMessage.ModeNotice(kind=$kind)"
    }

    data class AppUnavailable(val label: String) : HomeMessage

    data class ShortcutDisabled(val message: String?) : HomeMessage

    data class ShortcutUnavailable(val label: String) : HomeMessage

    data object ShortcutRefused : HomeMessage

    data class ShortcutRemovedFromFavourites(val label: String, val listed: Boolean) : HomeMessage

    data class ShortcutRemovedFromList(val label: String) : HomeMessage

    data class ShortcutAddedToFavourites(val label: String) : HomeMessage

    data class ShortcutRemovedFromFolder(val label: String) : HomeMessage

    data class ShortcutPaused(val label: String) : HomeMessage

    data object NotificationShadeUnavailable : HomeMessage

    data object QuickSettingsUnavailable : HomeMessage

    data object ScreenLockUnavailable : HomeMessage

    data object CameraUnavailable : HomeMessage

    data object FlashlightUnavailable : HomeMessage

    data object SystemAppUnavailable : HomeMessage
}

@Immutable
data class ShortcutSheetState(
    val shortcut: HomeShortcut,
    val isFavourite: Boolean,
    val origin: ShortcutSheetOriginState = ShortcutSheetOriginState.Home,
    val folders: List<ShortcutFolderOption> = emptyList(),
    val iconPicker: IconPickerModel = IconPickerModel(),
)

@Immutable
data class ShortcutFolderOption(
    val id: Long,
    val name: String,
    val isMember: Boolean,
)

sealed interface ShortcutSheetOriginState {
    data object Home : ShortcutSheetOriginState

    data class Folder(val folderId: Long) : ShortcutSheetOriginState
}

@Immutable
data class ModeOption(
    val id: String,
    val name: String,
    val previewMode: LauncherMode? = null,
) {
    override fun toString(): String = "ModeOption(count=1)"
}

@Immutable
data class ModeSwitcherState(
    val modes: List<ModeOption> = emptyList(),
    val automation: ModeAutomation = ModeAutomation.None,
    val manualModeId: String? = null,
    val activeModeId: String? = null,
    val activeModeName: String? = null,
    val activeActivation: ModeActivation = ModeActivation.None,
    val activeEndsAt: Long? = null,
    val background: ModeBackground = ModeBackground.Wallpaper,
    val open: Boolean = false,
    val previewSource: ModePreviewSource? = null,
) {
    override fun toString(): String =
        "ModeSwitcherState(modes=${modes.size}, pinned=${manualModeId != null}, " +
            "active=${activeModeId != null}, activation=$activeActivation, open=$open)"
}

@Immutable
data class ModeAnnouncement(
    val sequence: Int,
    val modeName: String?,
) {
    override fun toString(): String = "ModeAnnouncement(sequence=$sequence, automatic=${modeName == null})"
}
