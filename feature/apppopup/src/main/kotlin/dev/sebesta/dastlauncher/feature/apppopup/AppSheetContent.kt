package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.ProfileKind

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
    val iconPicker: IconPickerModel = IconPickerModel(),
    val activeNotifications: List<RowNotification> = emptyList(),
    val notificationAccessOff: Boolean = false,
    val replies: Map<String, ReplyStatus> = emptyMap(),
    val performed: Map<String, String> = emptyMap(),
    val screenTime: ScreenTimeInfo? = null,
    val isMusicApp: Boolean = false,
    val pauseBeforeOpening: Boolean = false,
    val isSuggestion: Boolean = false,
    val popupContent: PopupContentChoice = PopupContentChoice(),
) {
    override fun toString(): String =
        "AppSheetContent(notifications=${activeNotifications.size}, replies=${replies.size}, " +
            "hasScreenTime=${screenTime != null})"
}
