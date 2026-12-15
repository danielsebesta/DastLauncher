package dev.sebesta.dastlauncher.feature.apppopup.logic

import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.Visibility

internal fun SheetAction.isDestructive(): Boolean =
    this == SheetAction.Uninstall || this == SheetAction.DeleteFolder

/** True for DastLauncher's own entry, which the host recognises by comparing packages with its own. */
internal fun AppSheetContent.isOwnEntry(ownPackageName: String): Boolean =
    packageName.isNotBlank() && packageName == ownPackageName

internal fun AppSheetContent.actions(ownPackageName: String): List<SheetAction> {
    if (profile == ProfileKind.Private) return privateActions()
    val isOwn = isOwnEntry(ownPackageName)
    return buildList {
        add(if (isFavourite) SheetAction.RemoveFavourite else SheetAction.Favourite)
        if (capabilities.folders) add(SheetAction.Folder)
        // The own entry is never renamed (Edit holds the name field), hidden or uninstalled: settings must
        // stay reachable from the app list.
        if (!isOwn) {
            add(SheetAction.Edit)
            // Own and private entries never reach this: private returned above, and the own entry is not renamed.
            if (capabilities.changeIcon) add(SheetAction.ChangeIcon)
            add(SheetAction.Hide)
        }
        if (publishesWidgets && !workPaused) add(SheetAction.AddWidget)
        // Hidden when the system has no per-app screen-time screen for the package (parity P8).
        if (screenTime != null) add(SheetAction.ScreenTime)
        add(SheetAction.AppInfo)
        if (canUninstall && !isOwn) add(SheetAction.Uninstall)
    }
}

/** Favourite, Folder, Edit and Hide: the connected group. App info and Uninstall live in the header. */
internal fun AppSheetContent.managementActions(ownPackageName: String): List<SheetAction> =
    actions(ownPackageName).filter { it.isManagement() }

private fun SheetAction.isManagement(): Boolean = when (this) {
    SheetAction.Favourite,
    SheetAction.RemoveFavourite,
    SheetAction.Folder,
    SheetAction.Edit,
    SheetAction.Hide,
    -> true

    else -> false
}

private fun AppSheetContent.privateActions(): List<SheetAction> = buildList {
    add(SheetAction.AppInfo)
    if (canUninstall) add(SheetAction.Uninstall)
}

/**
 * The per-app switches (parity M3 and T5): never for the launcher's own entry, which the host recognises by
 * comparing packages with its own, and never for a Private Space entry, which stores nothing.
 */
internal fun AppSheetContent.showsAppSwitches(ownPackageName: String): Boolean =
    profile != ProfileKind.Private && !isOwnEntry(ownPackageName)

/** The two visibility levels the entry is not already at, in the spec's order. */
internal fun hideChoices(current: Visibility): List<Visibility> = listOf(
    Visibility.SearchOnly,
    Visibility.Never,
    Visibility.Shown,
).filter { it != current }

internal fun actionsPerRow(windowWidth: Dp): Int = if (windowWidth >= PopupMetrics.WideWindow) {
    PopupMetrics.WIDE_ACTION_COLUMNS
} else {
    PopupMetrics.COMPACT_ACTION_COLUMNS
}

/** At 200% font scale the action grid becomes a vertical list so labels are not cut. */
internal fun useActionList(fontScale: Float): Boolean = fontScale >= PopupMetrics.LARGE_FONT_SCALE
