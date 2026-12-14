package dev.sebesta.dastlauncher.feature.home.popup

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.shortcuts.AppShortcut
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification

/**
 * True when the Row popup of [app] would hold only its header: no shortcut it lists, no notification, and no state
 * line or home-role line that explains the empty card. The swipe then opens the App sheet instead (decided by the
 * maintainer, 2026-12-14), so it always answers with something to do.
 */
internal fun rowPopupHasNothingToShow(
    app: AppEntry,
    isHost: Boolean,
    shortcuts: List<AppShortcut>,
    notifications: List<RowNotification>,
): Boolean = isHost &&
    notifications.isEmpty() &&
    !app.isProfilePaused &&
    !app.isSuspended &&
    !app.isArchived &&
    shortcuts.none { it.isEnabled && (it.isManifest || it.isDynamic) }
